package com.greenlightvietnam.greenlight.data.model.gift;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class GiftInboxModel extends ResponseBase {
    public final List<CheckGiftModel.User> data;

    public GiftInboxModel(List<CheckGiftModel.User> data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof GiftInboxModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }
}
