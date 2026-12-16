package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class DefaultIDRequestModel {
    public final String id;

    public DefaultIDRequestModel(String id) {
        this.id = id;
    }

    public DefaultIDRequestModel() {
        this("");
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof DefaultIDRequestModel other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
