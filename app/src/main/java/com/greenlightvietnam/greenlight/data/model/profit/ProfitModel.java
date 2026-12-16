package com.greenlightvietnam.greenlight.data.model.profit;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class ProfitModel extends ResponseBase {
    public final Data data;

    public ProfitModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ProfitModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final List<Estimate> estimate;
        public final double total;

        public Data(List<Estimate> estimate, double total) {
            this.estimate = estimate;
            this.total = total;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(estimate, other.estimate)
                    && Double.compare(total, other.total) == 0;
        }

        @Override
        public int hashCode() {
            return Objects.hash(estimate, total);
        }

        public static final class Estimate {
            public final String label;
            public final double total;

            public Estimate(String label, double total) {
                this.label = label;
                this.total = total;
            }

            @Override
            public boolean equals(Object value) {
                if (this == value) return true;
                if (!(value instanceof Estimate other)) return false;
                return Objects.equals(label, other.label)
                        && Double.compare(total, other.total) == 0;
            }

            @Override
            public int hashCode() {
                return Objects.hash(label, total);
            }
        }
    }
}
