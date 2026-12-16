package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class ComplainModel extends ResponseBase {
    public final String hotline;
    public final Transaction transaction;

    public ComplainModel(String hotline, Transaction transaction) {
        this.hotline = hotline;
        this.transaction = transaction;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ComplainModel other)) return false;
        return Objects.equals(hotline, other.hotline)
                && Objects.equals(transaction, other.transaction);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hotline, transaction);
    }

    public static final class Transaction {
        public final int __v;
        public final String _id;
        public final String content;
        public final String created_at;
        public final String image;
        public final String transaction_id;
        public final String updated_at;
        public final String user_id;

        public Transaction(int __v, String _id, String content, String created_at, String image, String transaction_id, String updated_at, String user_id) {
            this.__v = __v;
            this._id = _id;
            this.content = content;
            this.created_at = created_at;
            this.image = image;
            this.transaction_id = transaction_id;
            this.updated_at = updated_at;
            this.user_id = user_id;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Transaction other)) return false;
            return __v == other.__v
                    && Objects.equals(_id, other._id)
                    && Objects.equals(content, other.content)
                    && Objects.equals(created_at, other.created_at)
                    && Objects.equals(image, other.image)
                    && Objects.equals(transaction_id, other.transaction_id)
                    && Objects.equals(updated_at, other.updated_at)
                    && Objects.equals(user_id, other.user_id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(__v, _id, content, created_at, image, transaction_id, updated_at, user_id);
        }
    }
}
