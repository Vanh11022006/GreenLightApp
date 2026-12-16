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
    private final SeedRewards seeds;
    private final boolean demo;
    private final SecureRandom random = new SecureRandom();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    Accounts(JdbcClient db, ReferralRewards rewards, SeedRewards seeds, @Value("${greenlight.demo.enabled}") boolean demo) {
        this.db = db;
        this.rewards = rewards;
        this.seeds = seeds;
        this.demo = demo;
    }

    @Transactional
    Map<String, Object> login(String phone, String password) {
        var stored = db.sql("SELECT password_hash FROM account WHERE phone = ? FOR UPDATE")
                .param(phone).query(String.class).optional();
        if (stored.isEmpty() || !encoder.matches(password, stored.get())) {
            throw new ApiFailure(HttpStatus.UNAUTHORIZED, "Số điện thoại hoặc mật khẩu không đúng.");
        }
        var user = find(phone);
        if (user.role().equals("user")) seeds.checkIn(user);
        return issue(user);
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

    @Transactional
    void register(String phone, String name, String password, String company, String taxCode, String referralCode) {
        checkDemo();
        require(phone.matches("0[0-9]{9}"), "Số điện thoại không hợp lệ.");
        require(!name.isBlank() && name.length() <= 120, "Tên người dùng không hợp lệ.");
        validatePassword(password);
        require(!exists(phone), "Số điện thoại đã được đăng ký.");
        String referrer = referralCode.isEmpty() ? null : db.sql("SELECT phone FROM account WHERE referral_code=?")
                .param(referralCode.toUpperCase(java.util.Locale.ROOT)).query(String.class).optional()
                .orElseThrow(() -> new ApiFailure(HttpStatus.BAD_REQUEST, "Mã giới thiệu không hợp lệ."));
        db.sql("""
                INSERT INTO otp_challenge(phone,purpose,expires_at,name,password_hash,company,tax_code,referred_by)
                VALUES (?, 'register', now()+interval '5 minutes', ?, ?, ?, ?, ?)
                ON CONFLICT (phone,purpose) DO UPDATE SET expires_at=excluded.expires_at,
                    name=excluded.name,password_hash=excluded.password_hash,company=excluded.company,tax_code=excluded.tax_code,
                    referred_by=excluded.referred_by
                """).param(phone).param(name).param(encoder.encode(password)).param(company).param(taxCode).param(referrer).update();
    }

    @Transactional
    Map<String, Object> confirm(String phone, String otp) {
        checkCode(phone, "register", otp);
        int added = db.sql("""
                INSERT INTO account(phone,name,password_hash,role,company,tax_code,referred_by)
                SELECT phone,name,password_hash,'user',company,tax_code,referred_by
                FROM otp_challenge WHERE phone=? AND purpose='register'
                ON CONFLICT (phone) DO NOTHING
                """).param(phone).update();
        require(added == 1, "Số điện thoại đã được đăng ký.");
        consume(phone, "register");
        var user = find(phone);
        seeds.checkIn(user);
        return issue(user);
    }

    @Transactional
    void forgot(String phone) {
        checkDemo();
        if (!exists(phone)) return;
        db.sql("""
                INSERT INTO otp_challenge(phone,purpose,expires_at)
                VALUES (?, 'reset', now()+interval '5 minutes')
                ON CONFLICT (phone,purpose) DO UPDATE SET expires_at=excluded.expires_at
                """).param(phone).update();
    }

    void checkCode(String phone, String purpose, String otp) {
        checkDemo();
        require(db.sql("""
                SELECT 1 FROM otp_challenge WHERE phone=? AND purpose=? AND expires_at>now() FOR UPDATE
                """).param(phone).param(purpose).query(Integer.class).optional().isPresent(),
                "Mã OTP đã hết hạn. Vui lòng gửi lại mã.");
        require("123456".equals(otp), "Mã OTP chưa đúng. Vui lòng kiểm tra và nhập lại.");
    }

    @Transactional
    void reset(String phone, String otp, String password) {
        checkCode(phone, "reset", otp);
        replacePassword(phone, password);
        consume(phone, "reset");
    }

    @Transactional
    void changePassword(String token, String oldPassword, String newPassword) {
        String phone = user(token).phone;
        String current = db.sql("SELECT password_hash FROM account WHERE phone=? FOR UPDATE")
                .param(phone).query(String.class).single();
        require(encoder.matches(oldPassword, current), "Mật khẩu hiện tại không đúng.");
        replacePassword(phone, newPassword);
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
        checkDemo();
        User owner = user(token);
        require(lockKycUser(owner.phone()) != 1, "Hồ sơ KYC đã được xác minh.");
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
        checkDemo();
        int state = lockKycUser(phone);
        if (state == 1) return;
        require(state == 0, "Tài khoản chưa gửi yêu cầu xác minh KYC.");
        db.sql("""
                UPDATE account a SET name=k.name,email=k.email,address=k.address
                FROM kyc_application k WHERE a.phone=k.phone AND a.phone=?
                """).param(phone).update();
        db.sql("UPDATE account SET kyc_status=1 WHERE phone=?").param(phone).update();
        rewards.creditEligible(phone);
    }

    private int lockKycUser(String phone) {
        return db.sql("SELECT kyc_status FROM account WHERE phone=? AND role='user' FOR UPDATE")
                .param(phone).query(Integer.class).optional().orElseThrow(() -> ApiFailure.missing("Không tìm thấy tài khoản."));
    }

    void seed(String phone, String name, String email, String role) {
        if (demo && !exists(phone)) {
            db.sql("INSERT INTO account(phone,name,email,role,password_hash) VALUES (?,?,?,?,?) ON CONFLICT DO NOTHING")
                    .param(phone).param(name).param(email).param(role).param(encoder.encode("123456")).update();
        }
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
