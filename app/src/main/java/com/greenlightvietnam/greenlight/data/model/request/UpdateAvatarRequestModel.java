package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class UpdateAvatarRequestModel {
    public final String id;
    public final String avatar;

    public UpdateAvatarRequestModel(String id, String avatar) {
        this.id = id;
        this.avatar = avatar;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof UpdateAvatarRequestModel other)) return false;
        return Objects.equals(id, other.id)
                && Objects.equals(avatar, other.avatar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, avatar);
    }
}
