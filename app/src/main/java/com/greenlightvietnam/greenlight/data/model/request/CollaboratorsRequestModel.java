package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class CollaboratorsRequestModel {
    public final String content;
    public final String email;
    public final String name;
    public final String phone;

    public CollaboratorsRequestModel(String content, String email, String name, String phone) {
        this.content = content;
        this.email = email;
        this.name = name;
        this.phone = phone;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof CollaboratorsRequestModel other)) return false;
        return Objects.equals(content, other.content)
                && Objects.equals(email, other.email)
                && Objects.equals(name, other.name)
                && Objects.equals(phone, other.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, email, name, phone);
    }
}
