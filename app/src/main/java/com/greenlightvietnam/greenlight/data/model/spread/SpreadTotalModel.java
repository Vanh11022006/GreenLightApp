package com.greenlightvietnam.greenlight.data.model.spread;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class SpreadTotalModel extends ResponseBase {
    public final Data data;

    public SpreadTotalModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof SpreadTotalModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final int balance_seed;
        public final int count_people;
        public final int count_tree;
        public final long total;

        public Data(int balance_seed, int count_people, int count_tree, long total) {
            this.balance_seed = balance_seed;
            this.count_people = count_people;
            this.count_tree = count_tree;
            this.total = total;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return balance_seed == other.balance_seed
                    && count_people == other.count_people
                    && count_tree == other.count_tree
                    && total == other.total;
        }

        @Override
        public int hashCode() {
            return Objects.hash(balance_seed, count_people, count_tree, total);
        }
    }
}
