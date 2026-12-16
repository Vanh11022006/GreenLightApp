package com.greenlightvietnam.greenlight.data.model.spread;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class ReferralProgressModel extends ResponseBase {
    public final Progress data;

    public ReferralProgressModel(Progress data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ReferralProgressModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Progress {
        public final String name;
        public final int kyc_status;
        public final boolean paid;
        public final boolean rewarded;

        public Progress(String name, int kyc_status, boolean paid, boolean rewarded) {
            this.name = name;
            this.kyc_status = kyc_status;
            this.paid = paid;
            this.rewarded = rewarded;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Progress other)) return false;
            return Objects.equals(name, other.name)
                    && kyc_status == other.kyc_status
                    && paid == other.paid
                    && rewarded == other.rewarded;
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, kyc_status, paid, rewarded);
        }
    }
}
