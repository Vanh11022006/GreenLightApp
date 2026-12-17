package vn.greenlight.backend;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static vn.greenlight.backend.ApiFailure.require;
import static vn.greenlight.backend.EmailOtps.Purpose.*;

@Service
class Accounts {
    private static final String JPEG_PREFIX = "data:image/jpeg;base64,";
    private static final DateTimeFormatter KYC_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    record User(String phone, String name, String email, String address, String role, int kycStatus) {
        Map<String, Object> mobile() {
            return Map.of("id", phone, "phone", phone, "phone_number", phone, "name", name,
                    "email", email, "address", address, "account_role", role, "isVerify", kycStatus, "status", kycStatus);
        }
    }

    private final JdbcClient db;
    private final ReferralRewards rewards;
    private final EmailOtps emailOtps;
    private final boolean demo;
    private final boolean shared;
    private final String demoAdminPassword;
    private final SecureRandom random = new SecureRandom();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    Accounts(JdbcClient db, ReferralRewards rewards, EmailOtps emailOtps, @Value("${greenlight.demo.enabled}") boolean demo,
             @Value("${greenlight.demo.admin-password}") String demoAdminPassword,
             @Value("${greenlight.shared.enabled}") boolean shared) {
        this.db = db;
        this.rewards = rewards;
        this.emailOtps = emailOtps;
        this.demo = demo;
        this.demoAdminPassword = demoAdminPassword;
        this.shared = shared;
    }

    @Transactional
    Map<String, Object> login(String phone, String password) {
        var stored = db.sql("SELECT password_hash FROM account WHERE phone = ? FOR UPDATE")
                .param(phone).query(String.class).optional();
        if (stored.isEmpty() || !encoder.matches(password, stored.get())) {
            throw new ApiFailure(HttpStatus.UNAUTHORIZED, "Số điện thoại hoặc mật khẩu không đúng.");
        }
        return issue(find(phone));
    }

    Map<String, Object> session(String token) {
        return profile(user(token), token);
    }

    @Transactional
    void logout(String token) {
        user(token);
        db.sql("DELETE FROM session_token WHERE token_hash = ?").param(digest(token)).update();
    }

    User user(String token) {
        if (token == null || !token.matches("[0-9a-f]{64}")) throw expired();
        return db.sql("""
                SELECT a.phone,a.name,a.email,a.address,a.role,a.kyc_status FROM account a
                JOIN session_token s ON a.phone=s.phone
                WHERE s.token_hash=? AND s.expires_at>now()
                """).param(digest(token)).query(User.class).optional().orElseThrow(Accounts::expired);
    }

    User admin(String token) {
        User account = user(token);
        if (!account.role.equals("admin")) {
            throw new ApiFailure(HttpStatus.FORBIDDEN, "Bạn không có quyền quản trị.");
        }
        return account;
    }

    User verifiedUser(String token) {
        User account = user(token);
        if (account.kycStatus() != 1) {
            throw new ApiFailure(HttpStatus.FORBIDDEN, "Bạn cần được duyệt KYC trước khi sử dụng chức năng này.");
        }
        return account;
    }

    User seedUser(String token) {
        User account = verifiedUser(token);
        require("user".equals(account.role()), "Đổi gói cây dành cho tài khoản người dùng.");
        return account;
    }

    User simulatedWalletUser(String token) {
        if (shared) {
            User account = verifiedUser(token);
            require("user".equals(account.role()), "Ví VNĐ dành cho tài khoản người dùng.");
            return account;
        }
        User account = verifiedUser(token);
        requireSimulatedPayments();
        return account;
    }

    @Transactional
    void register(String phone, String name, String password, String company, String taxCode, String referralCode, String email) {
        require(phone.matches("0[0-9]{9}"), "Số điện thoại không hợp lệ.");
        require(!name.isBlank() && name.length() <= 120, "Tên người dùng không hợp lệ.");
        validatePassword(password);
        require(!exists(phone), "Số điện thoại đã được đăng ký.");
        if (!demo) {
            require(password.length() >= 12, "Mật khẩu phải có ít nhất 12 ký tự.");
            email = verifiedEmailCandidate(email);
        }
        String referrer = referralCode.isEmpty() ? null : db.sql("SELECT phone FROM account WHERE referral_code=?")
                .param(referralCode.toUpperCase(java.util.Locale.ROOT)).query(String.class).optional()
                .orElseThrow(() -> new ApiFailure(HttpStatus.BAD_REQUEST, "Mã giới thiệu không hợp lệ."));
        if (!demo) emailOtps.send(phone, REGISTER, email);
        db.sql("""
                INSERT INTO otp_challenge(phone,purpose,expires_at,name,password_hash,company,tax_code,referred_by)
                VALUES (?, 'register', now()+interval '5 minutes', ?, ?, ?, ?, ?)
                ON CONFLICT (phone,purpose) DO UPDATE SET expires_at=excluded.expires_at,
                    name=excluded.name,password_hash=excluded.password_hash,company=excluded.company,tax_code=excluded.tax_code,
                    referred_by=excluded.referred_by
                """).param(phone).param(name).param(encoder.encode(password)).param(company).param(taxCode).param(referrer).update();
    }

    @Transactional(noRollbackFor = ApiFailure.class)
    Map<String, Object> confirm(String phone, String otp) {
        String email = null;
        if (demo) checkCode(phone, "register", otp);
        else email = emailOtps.verify(phone, REGISTER, otp);
        int added = db.sql("""
                INSERT INTO account(phone,name,password_hash,role,company,tax_code,referred_by,balance,email,verified_email)
                SELECT phone,name,password_hash,'user',company,tax_code,referred_by,?,coalesce(?,''),?
                FROM otp_challenge WHERE phone=? AND purpose='register'
                ON CONFLICT DO NOTHING
                """).param(demo ? 10_000_000 : 0).param(email).param(email).param(phone).update();
        require(added == 1, "Thông tin đã được sử dụng hoặc yêu cầu đã hết hạn.");
        if (!demo) emailOtps.consume(phone, REGISTER);
        consume(phone, "register");
        return issue(find(phone));
    }

    void forgot(String phone) {
        if (!demo) {
            if (!phone.matches("0[0-9]{9}")) return;
            var email = db.sql("SELECT verified_email FROM account WHERE phone=? AND role='user' AND verified_email IS NOT NULL")
                    .param(phone).query(String.class).optional();
            if (email.isPresent()) {
                try {
                    emailOtps.send(phone, RESET, email.get());
                } catch (ApiFailure ignored) {
                    // Keep the response identical for every phone, including on cooldown or delivery failure.
                }
            }
            return;
        }
        db.sql("""
                INSERT INTO otp_challenge(phone,purpose,expires_at)
                SELECT phone, 'reset', now()+interval '5 minutes' FROM account WHERE phone=? AND role='user'
                ON CONFLICT (phone,purpose) DO UPDATE SET expires_at=excluded.expires_at
                """).param(phone).update();
    }

    void checkCode(String phone, String purpose, String otp) {
        checkDemo();
        require(db.sql("""
                SELECT 1 FROM otp_challenge c WHERE phone=? AND purpose=? AND expires_at>now()
                    AND (purpose <> 'reset' OR EXISTS (SELECT 1 FROM account a WHERE a.phone=c.phone AND a.role='user'))
                FOR UPDATE
                """).param(phone).param(purpose).query(Integer.class).optional().isPresent(),
                "Mã OTP đã hết hạn. Vui lòng gửi lại mã.");
        require("123456".equals(otp), "Mã OTP chưa đúng. Vui lòng kiểm tra và nhập lại.");
    }

    @Transactional(noRollbackFor = ApiFailure.class)
    String verifyResetOtp(String phone, String otp) {
        if (!demo) return emailOtps.grantReset(phone, otp);
        checkCode(phone, "reset", otp);
        return null;
    }

    @Transactional
    void reset(String phone, String otp, String resetToken, String password) {
        if (demo) checkCode(phone, "reset", otp);
        else {
            var email = db.sql("""
                    SELECT verified_email FROM account WHERE phone=? AND role='user' AND verified_email IS NOT NULL FOR UPDATE
                    """).param(phone).query(String.class).optional().orElse("");
            emailOtps.checkReset(phone, resetToken, email);
            require(password.length() >= 12, "Mật khẩu phải có ít nhất 12 ký tự.");
        }
        replacePassword(phone, password);
        if (demo) consume(phone, "reset");
        else emailOtps.consume(phone, RESET);
    }

    String verifiedEmail(String token) {
        return verifiedEmailByPhone(user(token).phone());
    }

    private String verifiedEmailByPhone(String phone) {
        return db.sql("SELECT coalesce(verified_email,'') FROM account WHERE phone=?")
                .param(phone).query(String.class).single();
    }

    void sendEmailVerification(String token, String email, String password) {
        var owner = user(token);
        require(!demo, "Xác minh email chỉ dùng trên máy chủ đã cấu hình email.");
        var stored = db.sql("SELECT password_hash FROM account WHERE phone=?").param(owner.phone()).query(String.class).single();
        require(encoder.matches(password, stored), "Mật khẩu hiện tại không đúng.");
        emailOtps.send(owner.phone(), VERIFY_EMAIL, verifiedEmailCandidate(email));
    }

    @Transactional(noRollbackFor = ApiFailure.class)
    void confirmEmail(String token, String code) {
        var owner = user(token);
        require(!demo, "Xác minh email chỉ dùng trên máy chủ đã cấu hình email.");
        db.sql("SELECT phone FROM account WHERE phone=? FOR UPDATE").param(owner.phone()).query(String.class).single();
        String email = emailOtps.verify(owner.phone(), VERIFY_EMAIL, code);
        int updated = db.sql("""
                UPDATE account SET verified_email=?,email=? WHERE phone=?
                    AND NOT EXISTS (SELECT 1 FROM account WHERE verified_email=? AND phone<>?)
                """).param(email).param(email).param(owner.phone()).param(email).param(owner.phone()).update();
        require(updated == 1, "Email đã được sử dụng.");
        emailOtps.consume(owner.phone(), VERIFY_EMAIL);
        emailOtps.consume(owner.phone(), RESET);
    }

    private String verifiedEmailCandidate(String value) {
        String email = value.strip().toLowerCase(java.util.Locale.ROOT);
        require(email.length() <= 254 && email.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+"), "Email không hợp lệ.");
        require(!db.sql("SELECT EXISTS(SELECT 1 FROM account WHERE verified_email=?)")
                .param(email).query(Boolean.class).single(), "Email đã được sử dụng.");
        return email;
    }

    @Transactional
    void changePassword(String token, String oldPassword, String newPassword) {
        String phone = user(token).phone;
        String current = db.sql("SELECT password_hash FROM account WHERE phone=? FOR UPDATE")
                .param(phone).query(String.class).single();
        require(encoder.matches(oldPassword, current), "Mật khẩu hiện tại không đúng.");
        if (!demo) require(newPassword.length() >= 12, "Mật khẩu phải có ít nhất 12 ký tự.");
        replacePassword(phone, newPassword);
        if (!demo) emailOtps.consume(phone, RESET);
    }

    User updateProfile(String token, String name, String email, String address) {
        String phone = user(token).phone;
        require(!name.isBlank() && name.length() <= 120 && email.length() <= 254 && address.length() <= 500,
                "Thông tin hồ sơ không hợp lệ.");
        db.sql("UPDATE account SET name=?,email=?,address=? WHERE phone=?")
                .param(name).param(email).param(address).param(phone).update();
        return find(phone);
    }

    void requestKyc(String phone) {
        checkDemo();
        db.sql("UPDATE account SET kyc_status=0 WHERE phone=? AND role='user' AND kyc_status=-1").param(phone).update();
    }

    record KycApplication(String name, String email, String address, String citizenId, String birthday,
                          String issueBy, int sex, String frontImage, String backImage) {}

    @Transactional
    void submitKyc(String token, KycApplication form) {
        User owner = user(token);
        require(demo || !verifiedEmailByPhone(owner.phone()).isEmpty(), "Hãy xác minh email trước khi gửi hồ sơ KYC.");
        int status = lockKycUser(owner.phone());
        require(status != 1 && (demo || status != 0), "Hồ sơ KYC đã xác minh hoặc đang chờ duyệt.");
        require(!form.name().isBlank() && form.name().length() <= 120
                        && !form.address().isBlank() && form.address().length() <= 500
                        && form.email().length() <= 254 && form.email().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"),
                "Họ tên, email hoặc địa chỉ không hợp lệ.");
        require(form.citizenId().matches("[0-9]{9}|[0-9]{12}") && !form.issueBy().isBlank()
                        && form.issueBy().length() <= 250 && (form.sex() == 0 || form.sex() == 1),
                "Thông tin giấy tờ hoặc giới tính không hợp lệ.");
        try {
            require(!LocalDate.parse(form.birthday(), KYC_DATE).isAfter(LocalDate.now()), "Ngày sinh không hợp lệ.");
        } catch (DateTimeParseException error) {
            throw new ApiFailure(HttpStatus.BAD_REQUEST, "Ngày sinh phải theo định dạng dd/MM/yyyy.");
        }
        require(validJpeg(form.frontImage()) && validJpeg(form.backImage()), "Ảnh giấy tờ không hợp lệ.");
        db.sql("""
                INSERT INTO kyc_application(phone,name,email,address,citizen_id,birthday,issue_by,sex,front_image,back_image)
                VALUES (?,?,?,?,?,?,?,?,?,?)
                ON CONFLICT(phone) DO UPDATE SET name=excluded.name,email=excluded.email,address=excluded.address,
                    citizen_id=excluded.citizen_id,birthday=excluded.birthday,issue_by=excluded.issue_by,sex=excluded.sex,
                    front_image=excluded.front_image,back_image=excluded.back_image
                """).param(owner.phone()).param(form.name()).param(form.email()).param(form.address())
                .param(form.citizenId()).param(form.birthday()).param(form.issueBy()).param(form.sex())
                .param(form.frontImage()).param(form.backImage()).update();
        db.sql("UPDATE account SET kyc_status=0 WHERE phone=?").param(owner.phone()).update();
    }

    Map<String, Object> kycDetails(User owner, boolean includeImages) {
        var result = new LinkedHashMap<>(owner.mobile());
        result.put("sex", -1);
        if (!includeImages && owner.kycStatus() != 1) return result;
        db.sql("""
                SELECT name,email,address,citizen_id,birthday,issue_by,sex,
                    CASE WHEN ? THEN front_image ELSE '' END AS front_image,
                    CASE WHEN ? THEN back_image ELSE '' END AS back_image
                FROM kyc_application WHERE phone=?
                """).param(includeImages).param(includeImages).param(owner.phone()).query(KycApplication.class).optional()
                .ifPresent(form -> {
                    result.put("has_kyc_application", true);
                    result.put("name", form.name());
                    result.put("email", form.email());
                    result.put("address", form.address());
                    result.put("cccd", form.citizenId());
                    result.put("birthday", form.birthday());
                    result.put("issueBy", form.issueBy());
                    result.put("sex", form.sex());
                    result.put("citizenCard_front_url_original", form.frontImage());
                    result.put("citizenCard_back_url_origina", form.backImage());
                });
        return result;
    }

    private static boolean validJpeg(String value) {
        if (!value.startsWith(JPEG_PREFIX) || value.length() > 450_000) return false;
        try {
            byte[] image = Base64.getDecoder().decode(value.substring(JPEG_PREFIX.length()));
            return image.length >= 4 && image[0] == (byte) 0xff && image[1] == (byte) 0xd8
                    && image[image.length - 2] == (byte) 0xff && image[image.length - 1] == (byte) 0xd9;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    record KycRequest(String phone, String name) {}

    List<KycRequest> pendingKyc() {
        return db.sql("""
                SELECT a.phone,coalesce(k.name,a.name) AS name FROM account a
                LEFT JOIN kyc_application k ON a.phone=k.phone
                WHERE a.role='user' AND a.kyc_status=0 ORDER BY a.phone
                """)
                .query(KycRequest.class).list();
    }

    @Transactional
    void approveKyc(String phone) {
        int state = lockKycUser(phone);
        if (state == 1) return;
        require(state == 0, "Tài khoản chưa gửi yêu cầu xác minh KYC.");
        int updated = db.sql("""
                UPDATE account a SET name=k.name,email=k.email,address=k.address
                FROM kyc_application k WHERE a.phone=k.phone AND a.phone=?
                """).param(phone).update();
        require(demo || updated == 1, "Tài khoản chưa có hồ sơ giấy tờ để duyệt.");
        db.sql("UPDATE account SET kyc_status=1 WHERE phone=?").param(phone).update();
        if (demo || shared) rewards.creditEligible(phone);
    }

    Map<String, Object> reviewKyc(String phone) {
        var user = find(phone);
        require(user.kycStatus() == 0 && "user".equals(user.role()), "Hồ sơ không còn chờ duyệt.");
        return kycDetails(user, true);
    }

    private int lockKycUser(String phone) {
        return db.sql("SELECT kyc_status FROM account WHERE phone=? AND role='user' FOR UPDATE")
                .param(phone).query(Integer.class).optional().orElseThrow(() -> ApiFailure.missing("Không tìm thấy tài khoản."));
    }

    void seed(String phone, String name, String email, String role) {
        if (demo && !exists(phone)) {
            String password = "admin".equals(role) ? demoAdminPassword : "123456";
            validatePassword(password);
            db.sql("INSERT INTO account(phone,name,email,role,password_hash,balance) VALUES (?,?,?,?,?,10000000) ON CONFLICT DO NOTHING")
                    .param(phone).param(name).param(email).param(role).param(encoder.encode(password)).update();
        }
    }

    void bootstrapSharedAdmin(String phone, String password) {
        require(!demo, "Máy chủ dùng chung phải tắt chế độ demo.");
        require(phone.matches("0[0-9]{9}") && !phone.equals("0944088601") && !phone.equals("0346578599"),
                "Cần số điện thoại quản trị riêng cho máy chủ dùng chung.");
        boolean hasDemoAccounts = db.sql("""
                SELECT EXISTS (SELECT 1 FROM account
                    WHERE phone IN ('0944088601', '0346578599')
                    AND (role = 'admin' OR verified_email IS NULL))
                """).query(Boolean.class).single();
        require(!hasDemoAccounts, "Database dùng chung vẫn chứa tài khoản mẫu chưa xác minh hoặc Admin mẫu.");
        var existingRole = db.sql("SELECT role FROM account WHERE phone=?").param(phone).query(String.class).optional();
        if (existingRole.isPresent()) {
            require("admin".equals(existingRole.get()), "Số điện thoại cấu hình đã được dùng cho tài khoản khác.");
            return;
        }
        require(password.length() >= 16 && password.getBytes(StandardCharsets.UTF_8).length <= 72,
                "Mật khẩu quản trị ban đầu phải có ít nhất 16 ký tự và tối đa 72 byte.");
        db.sql("""
                INSERT INTO account(phone,name,role,password_hash)
                VALUES (?,'Quản trị viên','admin',?) ON CONFLICT (phone) DO NOTHING
                """).param(phone).param(encoder.encode(password)).update();
        require("admin".equals(find(phone).role()), "Số điện thoại cấu hình đã được dùng cho tài khoản khác.");
    }

    void provisionSharedUser(String token, String phone, String name, String password) {
        sharedAdmin(token);
        require(phone != null && phone.matches("0[0-9]{9}") && !phone.equals("0944088601") && !phone.equals("0346578599"),
                "Số điện thoại không hợp lệ hoặc thuộc tài khoản mẫu.");
        require(name != null && !name.isBlank() && name.strip().length() <= 120, "Tên người dùng không hợp lệ.");
        require(password != null && password.length() >= 16, "Mật khẩu ban đầu phải có ít nhất 16 ký tự.");
        validatePassword(password);
        int created = db.sql("""
                INSERT INTO account(phone,name,role,password_hash)
                VALUES (?,?,'user',?) ON CONFLICT (phone) DO NOTHING
                """).param(phone).param(name.strip()).param(encoder.encode(password)).update();
        require(created == 1, "Số điện thoại đã được sử dụng.");
    }

    void sharedAdmin(String token) {
        admin(token);
        require(shared && !demo, "Chức năng chỉ khả dụng trên máy chủ dùng chung.");
    }

    private Map<String, Object> issue(User account) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        db.sql("INSERT INTO session_token VALUES (?,?,now()+interval '7 days')")
                .param(digest(token)).param(account.phone).update();
        return profile(account, token);
    }

    private Map<String, Object> profile(User user, String token) {
        return Map.of("access_token", token, "refresh_token", token, "user", user.mobile());
    }

    private User find(String phone) {
        return db.sql("SELECT phone,name,email,address,role,kyc_status FROM account WHERE phone=?")
                .param(phone).query(User.class).single();
    }

    private boolean exists(String phone) {
        return db.sql("SELECT EXISTS (SELECT 1 FROM account WHERE phone=?)")
                .param(phone).query(Boolean.class).single();
    }

    private void consume(String phone, String purpose) {
        db.sql("DELETE FROM otp_challenge WHERE phone=? AND purpose=?").param(phone).param(purpose).update();
    }

    private void replacePassword(String phone, String password) {
        validatePassword(password);
        db.sql("UPDATE account SET password_hash=? WHERE phone=?").param(encoder.encode(password)).param(phone).update();
        db.sql("DELETE FROM session_token WHERE phone=?").param(phone).update();
    }

    private static void validatePassword(String password) {
        require(password.length() >= 6 && password.getBytes(StandardCharsets.UTF_8).length <= 72,
                "Mật khẩu phải có ít nhất 6 ký tự và tối đa 72 byte.");
    }

    void checkDemo() {
        if (!demo) throw new ApiFailure(HttpStatus.SERVICE_UNAVAILABLE, "OTP mô phỏng chưa được bật.");
    }

    void requireSimulatedPayments() {
        if (!demo && !shared) throw new ApiFailure(HttpStatus.SERVICE_UNAVAILABLE, "Dịch vụ thanh toán chưa được cấu hình.");
    }

    private static ApiFailure expired() {
        return new ApiFailure(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn.");
    }

    private static String digest(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
