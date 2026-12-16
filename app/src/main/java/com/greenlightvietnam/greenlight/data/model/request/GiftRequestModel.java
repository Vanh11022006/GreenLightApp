package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class GiftRequestModel {
    public final String id;

    public GiftRequestModel(String id) {
        this.id = id;
    }

    public GiftRequestModel() {
        this("");
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof GiftRequestModel other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
