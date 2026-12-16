package com.greenlightvietnam.greenlight.data.model.wallet;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class WalletBalanceModel extends ResponseBase {
    public final Data data;

    public WalletBalanceModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof WalletBalanceModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final int green;
        public final long seed;
        public final long vnd;

        public Data(int green, long seed, long vnd) {
            this.green = green;
            this.seed = seed;
            this.vnd = vnd;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return green == other.green
                    && seed == other.seed
                    && vnd == other.vnd;
        }

        @Override
        public int hashCode() {
            return Objects.hash(green, seed, vnd);
        }
    }
}
