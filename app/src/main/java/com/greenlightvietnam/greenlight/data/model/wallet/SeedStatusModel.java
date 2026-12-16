package com.greenlightvietnam.greenlight.data.model.wallet;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;

public final class SeedStatusModel extends ResponseBase {
    public Status data;

    public static final class Status {
        public long balance;
        public boolean checkedIn;
        public int cycleDay;
        public Integer earnedToday;
    }
}
