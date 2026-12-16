package com.greenlightvietnam.greenlight.data.model.profit;

import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class InfoKYCModel extends ResponseBase {
    public final ProfileUserModel.User info;

    public InfoKYCModel(ProfileUserModel.User info) {
        this.info = info;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof InfoKYCModel other)) return false;
        return Objects.equals(info, other.info);
    }

    @Override
    public int hashCode() {
        return Objects.hash(info);
    }
}
