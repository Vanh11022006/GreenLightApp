package vn.greenlight.backend;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class RegistrationAudit {
    enum Event { CREATED, PAID, APPROVED, REJECTED, REFUNDED, COMPLETED, COMPLETION_DATE_ADDED, SEED_REDEEMED, SEED_REFUNDED }

    record Entry(Event event, String actorName, Orders.Status status, String reason,
                 String walletEntryId, Long amount, String createdAt, LocalDate completedOn, String completionSource) {}

    private final JdbcClient db;

    RegistrationAudit(JdbcClient db) {
        this.db = db;
    }

    void record(String orderId, Event event, String actorName, Orders.Status status,
                String reason, String walletEntryId) {
        db.sql("""
                INSERT INTO registration_audit(registration_id,event,actor_name,status,reason,wallet_entry_id)
                VALUES (?,?,?,?,?,?)
                """).param(orderId).param(event.name()).param(actorName)
                .param(status == null ? null : status.name()).param(reason).param(walletEntryId).update();
    }

    void recordCompletionDate(String orderId, String actorName, LocalDate completedOn, String source) {
        db.sql("""
                INSERT INTO registration_audit(registration_id,event,actor_name,status,completed_on,completion_source)
                VALUES (?,'COMPLETION_DATE_ADDED',?,'COMPLETED',?,?)
                """).param(orderId).param(actorName).param(completedOn).param(source).update();
    }

    List<Entry> list(String orderId) {
        return db.sql("""
                SELECT a.event,a.actor_name,a.status,a.reason,a.wallet_entry_id,
                       CASE WHEN a.event IN ('SEED_REDEEMED','SEED_REFUNDED') THEN r.seed_cost
                            ELSE abs(w.amount) END AS amount,a.created_at,a.completed_on,a.completion_source
                FROM registration_audit a JOIN registration r ON r.id=a.registration_id
                LEFT JOIN wallet_entry w ON w.id=a.wallet_entry_id
                WHERE a.registration_id=? ORDER BY a.sequence_id DESC
                """).param(orderId).query((rs, row) -> {
                    String status = rs.getString("status");
                    return new Entry(Event.valueOf(rs.getString("event")), rs.getString("actor_name"),
                            status == null ? null : Orders.Status.valueOf(status), rs.getString("reason"),
                            rs.getString("wallet_entry_id"), rs.getObject("amount", Long.class),
                            Orders.time(rs.getObject("created_at", OffsetDateTime.class)),
                            rs.getObject("completed_on", LocalDate.class), rs.getString("completion_source"));
                }).list();
    }
}
