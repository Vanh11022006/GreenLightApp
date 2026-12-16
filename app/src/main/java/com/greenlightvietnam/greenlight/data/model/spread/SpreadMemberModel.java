package com.greenlightvietnam.greenlight.data.model.spread;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class SpreadMemberModel extends ResponseBase {
    public final List<Data> list;
    public final int page_count;

    public SpreadMemberModel(List<Data> list, int page_count) {
        this.list = list;
        this.page_count = page_count;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof SpreadMemberModel other)) return false;
        return Objects.equals(list, other.list)
                && page_count == other.page_count;
    }

    @Override
    public int hashCode() {
        return Objects.hash(list, page_count);
    }

    public static final class Data {
        public final String email;
        public final String id;
        public final String position;
        public final String phone;
        public final String name;
        public final String avatar;
        public final String time_create;
        public final Revenue revenue;
        public final boolean rewarded;

        public Data(String email, String id, String position, String phone, String name, String avatar, String time_create, Revenue revenue, boolean rewarded) {
            this.email = email;
            this.id = id;
            this.position = position;
            this.phone = phone;
            this.name = name;
            this.avatar = avatar;
            this.time_create = time_create;
            this.revenue = revenue;
            this.rewarded = rewarded;
        }

        public Data(String email, String id, String position, String phone, String name, String avatar, String time_create, Revenue revenue) {
            this(email, id, position, phone, name, avatar, time_create, revenue, false);
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(email, other.email)
                    && Objects.equals(id, other.id)
                    && Objects.equals(position, other.position)
                    && Objects.equals(phone, other.phone)
                    && Objects.equals(name, other.name)
                    && Objects.equals(avatar, other.avatar)
                    && Objects.equals(time_create, other.time_create)
                    && Objects.equals(revenue, other.revenue)
                    && rewarded == other.rewarded;
        }

        @Override
        public int hashCode() {
            return Objects.hash(email, id, position, phone, name, avatar, time_create, revenue, rewarded);
        }

        public static final class Revenue {
            public final int count_tree;
            public final long total;

            public Revenue(int count_tree, long total) {
                this.count_tree = count_tree;
                this.total = total;
            }

            @Override
            public boolean equals(Object value) {
                if (this == value) return true;
                if (!(value instanceof Revenue other)) return false;
                return count_tree == other.count_tree
                        && total == other.total;
            }

            @Override
            public int hashCode() {
                return Objects.hash(count_tree, total);
            }
        }
    }
}
