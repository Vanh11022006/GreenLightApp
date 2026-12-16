package com.greenlightvietnam.greenlight.data.model.wallet;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;

public final class SeedRedemptionModel extends ResponseBase {
    public Receipt data;

    public static final class Receipt {
        public String registrationId;
    }
}
