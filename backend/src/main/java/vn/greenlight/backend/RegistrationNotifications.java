package vn.greenlight.backend;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class RegistrationNotifications {
    record Notice(UUID id, String registrationId, Orders.Status status, String rejectionReason,
                  OffsetDateTime createdAt, OffsetDateTime readAt) {}

    private final JdbcClient db;

    RegistrationNotifications(JdbcClient db) {
        this.db = db;
    }

    void record(String registrationId, Orders.Status status, String rejectionReason) {
        db.sql("""
                INSERT INTO registration_notification(id, registration_id, status, rejection_reason)
                VALUES (?,?,?,?) ON CONFLICT (registration_id,status) DO NOTHING
                """).param(UUID.randomUUID()).param(registrationId).param(status.name()).param(rejectionReason).update();
    }

    List<Notice> list(String owner, long offset, int limit) {
        return db.sql("""
                SELECT n.* FROM registration_notification n JOIN registration r ON r.id=n.registration_id
                WHERE r.owner=? ORDER BY n.created_at DESC,n.id LIMIT ? OFFSET ?
                """).param(owner).param(limit).param(offset).query(Notice.class).list();
    }

    Notice markRead(String owner, UUID id) {
        return db.sql("""
                UPDATE registration_notification n SET read_at=COALESCE(n.read_at,clock_timestamp())
                FROM registration r WHERE r.id=n.registration_id AND r.owner=? AND n.id=?
                RETURNING n.*
                """).param(owner).param(id).query(Notice.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Không tìm thấy thông báo."));
    }
}
