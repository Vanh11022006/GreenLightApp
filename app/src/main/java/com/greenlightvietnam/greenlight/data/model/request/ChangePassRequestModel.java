package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class ChangePassRequestModel {
    public final String password;
    public final String password_new;

    public ChangePassRequestModel(String password, String password_new) {
        this.password = password;
        this.password_new = password_new;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ChangePassRequestModel other)) return false;
        return Objects.equals(password, other.password)
                && Objects.equals(password_new, other.password_new);
    }

    @Override
    public int hashCode() {
        return Objects.hash(password, password_new);
    }
}
