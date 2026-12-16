package vn.greenlight.backend;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import static vn.greenlight.backend.ApiFailure.require;

@Service
class OrderFeedback {
    record Feedback(UUID id, String registrationId, String content, OffsetDateTime createdAt,
                    String reply, String repliedBy, OffsetDateTime repliedAt) {}

    private final JdbcClient db;

    OrderFeedback(JdbcClient db) {
        this.db = db;
    }

    List<Feedback> list(String registrationId) {
        return db.sql("SELECT * FROM registration_feedback WHERE registration_id=? ORDER BY created_at DESC,id")
                .param(registrationId).query(Feedback.class).list();
    }

    Feedback add(String registrationId, String content) {
        return db.sql("INSERT INTO registration_feedback(id,registration_id,content) VALUES (?,?,?) RETURNING *")
                .param(UUID.randomUUID()).param(registrationId).param(message(content)).query(Feedback.class).single();
    }

    Feedback reply(String registrationId, UUID id, String admin, String content) {
        String reply = message(content);
        var updated = db.sql("""
                UPDATE registration_feedback SET reply=?,replied_by=?,replied_at=clock_timestamp()
                WHERE registration_id=? AND id=? AND reply IS NULL RETURNING *
                """).param(reply).param(admin).param(registrationId).param(id).query(Feedback.class).optional();
        if (updated.isPresent()) return updated.get();

        var existing = db.sql("SELECT * FROM registration_feedback WHERE registration_id=? AND id=?")
                .param(registrationId).param(id).query(Feedback.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Không tìm thấy phản hồi trong đăng ký này."));
        if (reply.equals(existing.reply()) && admin.equals(existing.repliedBy())) return existing;
        throw new ApiFailure(HttpStatus.CONFLICT, "Phản hồi này đã được trả lời.");
    }

    private static String message(String content) {
        require(content != null && !content.strip().isEmpty()
                        && content.strip().codePointCount(0, content.strip().length()) <= 2000,
                "Nội dung phải có từ 1 đến 2.000 ký tự.");
        return content.strip();
    }
}
