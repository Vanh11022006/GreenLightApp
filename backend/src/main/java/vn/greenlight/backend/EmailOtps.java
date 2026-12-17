package vn.greenlight.backend;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static vn.greenlight.backend.ApiFailure.require;

@Service
class EmailOtps {
    enum Purpose {
        REGISTER("Mã xác minh đăng ký GreenLight"),
        RESET("Mã đặt lại mật khẩu GreenLight"),
        VERIFY_EMAIL("Mã xác minh email GreenLight");

        final String subject;
        Purpose(String subject) { this.subject = subject; }
        String key() { return name().toLowerCase(Locale.ROOT); }
    }

    private record Challenge(String email, String otpHash, int attempts) {}

    private final JdbcClient db;
    private final BrevoMailer mail;
    private final String secret;
    private final SecureRandom random = new SecureRandom();

    EmailOtps(JdbcClient db, BrevoMailer mail, @Value("${greenlight.email.otp-secret}") String secret) {
        this.db = db;
        this.mail = mail;
        this.secret = secret;
    }

    @Transactional
    public void send(String phone, Purpose purpose, String email) {
        if (secret.length() < 32 || !mail.configured()) throw BrevoMailer.unavailable();
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        int saved = db.sql("""
                INSERT INTO email_otp(phone,purpose,email,otp_hash,expires_at)
                VALUES (?,?,?,?,clock_timestamp()+interval '5 minutes')
                ON CONFLICT (phone,purpose) DO UPDATE SET email=excluded.email,otp_hash=excluded.otp_hash,
                    expires_at=excluded.expires_at,sent_at=excluded.sent_at,attempts=0,reset_hash=NULL
                WHERE email_otp.sent_at<=clock_timestamp()-interval '60 seconds'
                """).param(phone).param(purpose.key()).param(email).param(hash(phone, purpose, code)).update();
        if (saved == 0) throw limited("Vui lòng đợi 60 giây trước khi gửi lại mã.");
        db.sql("SELECT pg_advisory_xact_lock(hashtextextended(?,0))").param(email).query((rs, row) -> 1).single();
        long sent = db.sql("SELECT count(*) FROM email_otp_delivery WHERE email=? AND sent_at>now()-interval '1 hour'")
                .param(email).query(Long.class).single();
        if (sent >= 5) throw limited("Email đã đạt giới hạn gửi mã. Hãy thử lại sau.");
        db.sql("DELETE FROM email_otp_delivery WHERE sent_at<now()-interval '1 day'").update();
        db.sql("INSERT INTO email_otp_delivery(email) VALUES (?)").param(email).update();
        mail.send(email, purpose.subject, code);
    }

    String verify(String phone, Purpose purpose, String code) {
        if (secret.length() < 32) throw BrevoMailer.unavailable();
        var challenge = db.sql("""
                SELECT email,otp_hash,attempts FROM email_otp
                WHERE phone=? AND purpose=? AND expires_at>clock_timestamp() AND otp_hash IS NOT NULL FOR UPDATE
                """).param(phone).param(purpose.key()).query(Challenge.class).optional()
                .orElseThrow(() -> new ApiFailure(HttpStatus.BAD_REQUEST, "Mã đã hết hạn hoặc đã dùng. Vui lòng gửi lại mã."));
        if (challenge.attempts() >= 5) throw limited("Đã nhập sai quá nhiều lần. Vui lòng gửi lại mã.");
        if (!code.matches("[0-9]{6}") || !MessageDigest.isEqual(
                challenge.otpHash().getBytes(StandardCharsets.US_ASCII), hash(phone, purpose, code).getBytes(StandardCharsets.US_ASCII))) {
            db.sql("UPDATE email_otp SET attempts=attempts+1 WHERE phone=? AND purpose=?")
                    .param(phone).param(purpose.key()).update();
            throw new ApiFailure(HttpStatus.BAD_REQUEST, "Mã OTP chưa đúng.");
        }
        return challenge.email();
    }

    String grantReset(String phone, String code) {
        verify(phone, Purpose.RESET, code);
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        db.sql("""
                UPDATE email_otp SET otp_hash=NULL,reset_hash=?,expires_at=now()+interval '5 minutes'
                WHERE phone=? AND purpose='reset'
                """).param(hash(phone, Purpose.RESET, token)).param(phone).update();
        return token;
    }

    void checkReset(String phone, String token, String email) {
        if (secret.length() < 32) throw BrevoMailer.unavailable();
        require(token.matches("[0-9a-f]{64}") && db.sql("""
                SELECT 1 FROM email_otp WHERE phone=? AND purpose='reset' AND email=?
                    AND reset_hash=? AND expires_at>clock_timestamp() FOR UPDATE
                """).param(phone).param(email).param(hash(phone, Purpose.RESET, token))
                .query(Integer.class).optional().isPresent(), "Phiên đặt lại mật khẩu đã hết hạn. Vui lòng gửi lại mã.");
    }

    void consume(String phone, Purpose purpose) {
        db.sql("DELETE FROM email_otp WHERE phone=? AND purpose=?").param(phone).param(purpose.key()).update();
    }

    private String hash(String phone, Purpose purpose, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal((phone + ":" + purpose.key() + ":" + code)
                    .getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Cannot hash an email verification code", error);
        }
    }

    private static ApiFailure limited(String message) {
        return new ApiFailure(HttpStatus.TOO_MANY_REQUESTS, message);
    }
}
