package vn.greenlight.backend;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static vn.greenlight.backend.ApiFailure.require;

@Service
class WalletMovements {
    enum Kind { DEPOSIT, WITHDRAWAL }
    record Receipt(String kind, long amount, UUID withdrawalBankId, long balance) {}

    private final JdbcClient db;
    private final boolean shared;

    WalletMovements(JdbcClient db, @Value("${greenlight.shared.enabled}") boolean shared) {
        this.db = db;
        this.shared = shared;
    }

    @Transactional
    long move(String phone, Kind kind, long amount, UUID bankId, UUID requestId) {
        require(requestId != null, "Thiếu mã yêu cầu giao dịch.");
        require(amount > 0 && amount <= Integer.MAX_VALUE, "Số tiền không hợp lệ.");
        boolean withdrawal = kind == Kind.WITHDRAWAL;
        require((withdrawal && !shared) == (bankId != null), "Thông tin tài khoản ngân hàng không hợp lệ.");
        long signed = withdrawal ? -amount : amount;
        String id = "wallet-" + phone + "-" + requestId;
        long balance = db.sql("SELECT balance FROM account WHERE phone=? FOR UPDATE").param(phone).query(Long.class).single();
        var saved = db.sql("SELECT kind,amount,withdrawal_bank_id,balance FROM wallet_entry WHERE id=? AND owner=?")
                .param(id).param(phone).query(Receipt.class).optional();
        if (saved.isPresent()) {
            var receipt = saved.get();
            if (!kind.name().equals(receipt.kind()) || signed != receipt.amount()
                    || !java.util.Objects.equals(bankId, receipt.withdrawalBankId())) {
                throw new ApiFailure(HttpStatus.CONFLICT, "Mã yêu cầu đã được dùng cho giao dịch khác.");
            }
            return receipt.balance();
        }
        if (bankId != null) {
            require(db.sql("SELECT EXISTS(SELECT 1 FROM user_bank_account WHERE id=? AND owner=?)")
                    .param(bankId).param(phone).query(Boolean.class).single(), "Tài khoản ngân hàng không thuộc về bạn.");
        }
        long updated = Math.addExact(balance, signed);
        require(updated >= 0, "Số dư ví mô phỏng không đủ.");
        db.sql("""
                INSERT INTO wallet_entry(id,owner,kind,amount,balance,withdrawal_bank_id)
                VALUES (?,?,?,?,?,?)
                """).param(id).param(phone).param(kind.name()).param(signed).param(updated).param(bankId).update();
        db.sql("UPDATE account SET balance=? WHERE phone=?").param(updated).param(phone).update();
        return updated;
    }
}
