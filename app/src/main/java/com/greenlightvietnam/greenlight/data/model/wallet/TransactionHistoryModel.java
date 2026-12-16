package com.greenlightvietnam.greenlight.data.model.wallet;

import androidx.annotation.Nullable;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class TransactionHistoryModel extends ResponseBase {
    public final List<Data> list;

    public TransactionHistoryModel(List<Data> list) {
        this.list = list;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof TransactionHistoryModel other)) return false;
        return Objects.equals(list, other.list);
    }

    @Override
    public int hashCode() {
        return Objects.hash(list);
    }

    public static final class Data {
        public final long cash_on_time;
        public final String created_at;
        public final String description;
        public final int diff;
        public final String id;
        public final String title;
        public final @Nullable String registration_id;
        public final @Nullable String kind;

        public Data(long cash_on_time, String created_at, String description, int diff, String id, String title, @Nullable String registration_id, @Nullable String kind) {
            this.cash_on_time = cash_on_time;
            this.created_at = created_at;
            this.description = description;
            this.diff = diff;
            this.id = id;
            this.title = title;
            this.registration_id = registration_id;
            this.kind = kind;
        }

        public Data(long cash_on_time, String created_at, String description, int diff, String id, String title, @Nullable String registration_id) {
            this(cash_on_time, created_at, description, diff, id, title, registration_id, null);
        }

        public Data(long cash_on_time, String created_at, String description, int diff, String id, String title) {
            this(cash_on_time, created_at, description, diff, id, title, null, null);
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return cash_on_time == other.cash_on_time
                    && Objects.equals(created_at, other.created_at)
                    && Objects.equals(description, other.description)
                    && diff == other.diff
                    && Objects.equals(id, other.id)
                    && Objects.equals(title, other.title)
                    && Objects.equals(registration_id, other.registration_id)
                    && Objects.equals(kind, other.kind);
        }

        @Override
        public int hashCode() {
            return Objects.hash(cash_on_time, created_at, description, diff, id, title, registration_id, kind);
        }
    }
}
