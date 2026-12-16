package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class TransactionTreeModel extends ResponseBase {
    public final Transaction transaction;

    public TransactionTreeModel(Transaction transaction) {
        this.transaction = transaction;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof TransactionTreeModel other)) return false;
        return Objects.equals(transaction, other.transaction);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transaction);
    }

    public static final class Transaction {
        public final String account_number;
        public final String bank;
        public final String content_pay;
        public final String id;
        public final String owner_account;
        public final String qr;
        public final boolean gift_recorded;

        public Transaction(String account_number, String bank, String content_pay, String id, String owner_account, String qr, boolean gift_recorded) {
            this.account_number = account_number;
            this.bank = bank;
            this.content_pay = content_pay;
            this.id = id;
            this.owner_account = owner_account;
            this.qr = qr;
            this.gift_recorded = gift_recorded;
        }

        public Transaction(String account_number, String bank, String content_pay, String id, String owner_account, String qr) {
            this(account_number, bank, content_pay, id, owner_account, qr, false);
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Transaction other)) return false;
            return Objects.equals(account_number, other.account_number)
                    && Objects.equals(bank, other.bank)
                    && Objects.equals(content_pay, other.content_pay)
                    && Objects.equals(id, other.id)
                    && Objects.equals(owner_account, other.owner_account)
                    && Objects.equals(qr, other.qr)
                    && gift_recorded == other.gift_recorded;
        }

        @Override
        public int hashCode() {
            return Objects.hash(account_number, bank, content_pay, id, owner_account, qr, gift_recorded);
        }
    }
}
