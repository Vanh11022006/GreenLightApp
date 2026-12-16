package vn.greenlight.backend;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class BankAccounts {
    record Bank(String code, String name) {}
    record Saved(UUID id, String bankCode, String bankName, String bankOwner, String lastFour, boolean isDefault) {}

    private final JdbcClient db;

    BankAccounts(JdbcClient db) { this.db = db; }

    List<Bank> catalog() {
        return db.sql("SELECT * FROM bank_catalog ORDER BY name,code").query(Bank.class).list();
    }

    List<Saved> list(String owner) {
        return db.sql("""
                SELECT a.id,a.bank_code,b.name AS bank_name,a.account_holder AS bank_owner,
                       right(a.account_number,4) AS last_four,a.is_default
                FROM user_bank_account a JOIN bank_catalog b ON b.code=a.bank_code
                WHERE a.owner=? ORDER BY a.is_default DESC,a.created_at,a.id
                """).param(owner).query(Saved.class).list();
    }

    @Transactional
    void add(String owner, String code, String holder, String number) {
        ApiFailure.require(number.matches("[0-9]{6,20}"), "Số tài khoản phải có từ 6 đến 20 chữ số.");
        ApiFailure.require(holder.length() >= 2 && holder.length() <= 100, "Tên chủ tài khoản phải có từ 2 đến 100 ký tự.");
        lockOwner(owner);
        ApiFailure.require(db.sql("SELECT EXISTS(SELECT 1 FROM bank_catalog WHERE code=?)")
                .param(code).query(Boolean.class).single(), "Ngân hàng không có trong danh mục.");
        int inserted = db.sql("""
                INSERT INTO user_bank_account(id,owner,bank_code,account_holder,account_number,is_default)
                VALUES (?,?,?,?,?,NOT EXISTS(SELECT 1 FROM user_bank_account WHERE owner=?))
                ON CONFLICT (owner,bank_code,account_number) DO NOTHING
                """).param(UUID.randomUUID()).param(owner).param(code).param(holder).param(number).param(owner).update();
        if (inserted == 0) throw new ApiFailure(HttpStatus.CONFLICT, "Tài khoản ngân hàng này đã được lưu.");
    }

    @Transactional
    void setDefault(String owner, UUID id) {
        lockOwner(owner);
        boolean current = db.sql("SELECT is_default FROM user_bank_account WHERE owner=? AND id=?")
                .param(owner).param(id).query(Boolean.class).optional().orElseThrow(BankAccounts::missing);
        if (current) return;
        db.sql("UPDATE user_bank_account SET is_default=false WHERE owner=? AND is_default").param(owner).update();
        db.sql("UPDATE user_bank_account SET is_default=true WHERE owner=? AND id=?").param(owner).param(id).update();
    }

    @Transactional
    void remove(String owner, UUID id) {
        lockOwner(owner);
        boolean wasDefault = db.sql("DELETE FROM user_bank_account WHERE owner=? AND id=? RETURNING is_default")
                .param(owner).param(id).query(Boolean.class).optional().orElseThrow(BankAccounts::missing);
        if (wasDefault) {
            db.sql("""
                    UPDATE user_bank_account SET is_default=true WHERE id=(
                        SELECT id FROM user_bank_account WHERE owner=? ORDER BY created_at,id LIMIT 1)
                    """).param(owner).update();
        }
    }

    private void lockOwner(String owner) {
        db.sql("SELECT phone FROM account WHERE phone=? FOR UPDATE").param(owner).query(String.class).single();
    }

    private static ApiFailure missing() { return ApiFailure.missing("Không tìm thấy tài khoản ngân hàng."); }
}
