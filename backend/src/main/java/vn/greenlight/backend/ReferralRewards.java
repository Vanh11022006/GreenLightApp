package vn.greenlight.backend;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ReferralRewards {
    static final String SELF_FUNDED_PAYMENTS = """
            FROM wallet_entry w JOIN registration r ON r.id=w.registration_id
            WHERE w.owner=a.phone AND r.owner=a.phone AND w.kind='PAYMENT'
                AND r.status IN ('PENDING','APPROVED','COMPLETED')
                AND NOT EXISTS (SELECT 1 FROM registration_gift g WHERE g.registration_id=r.id)
            """;

    private final JdbcClient db;

    ReferralRewards(JdbcClient db) {
        this.db = db;
    }

    // The caller holds the referred account's row lock until the transaction commits.
    void creditEligible(String phone) {
        var referrer = db.sql("SELECT referred_by FROM account WHERE phone=? AND kyc_status=1 AND referred_by IS NOT NULL")
                .param(phone).query(String.class).optional();
        if (referrer.isEmpty()) return;

        credit(phone, phone, "REFERRAL_SIGNUP", 50_000, null);
        db.sql("SELECT w.registration_id FROM account a JOIN LATERAL (SELECT w.registration_id "
                        + SELF_FUNDED_PAYMENTS + " ORDER BY w.created_at,w.id LIMIT 1) w ON true WHERE a.phone=?")
                .param(phone).query(String.class).optional()
                .ifPresent(order -> credit(referrer.get(), phone, "REFERRAL_SUCCESS", 100_000, order));
    }

    private void credit(String recipient, String referred, String kind, long amount, String order) {
        long balance = db.sql("SELECT balance FROM account WHERE phone=? FOR UPDATE")
                .param(recipient).query(Long.class).single();
        long updated = Math.addExact(balance, amount);
        int added = db.sql("""
                INSERT INTO wallet_entry(id,registration_id,owner,kind,amount,balance,referred_phone)
                VALUES (?,?,?,?,?,?,?) ON CONFLICT (referred_phone,kind) DO NOTHING
                """).param(UUID.randomUUID().toString()).param(order).param(recipient).param(kind)
                .param(amount).param(updated).param(referred).update();
        if (added == 1) {
            db.sql("UPDATE account SET balance=? WHERE phone=?").param(updated).param(recipient).update();
        }
    }
}
