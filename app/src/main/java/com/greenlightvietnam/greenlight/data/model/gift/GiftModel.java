package com.greenlightvietnam.greenlight.data.model.gift;

import java.util.Objects;

public final class GiftModel {
    public int id;
    public int image;
    public String title;
    public boolean isSelect;

    public GiftModel(int id, int image, String title, boolean isSelect) {
        this.id = id;
        this.image = image;
        this.title = title;
        this.isSelect = isSelect;
    }

    public GiftModel(int id, int image, String title) {
        this(id, image, title, false);
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof GiftModel other)) return false;
        return id == other.id
                && image == other.image
                && Objects.equals(title, other.title)
                && isSelect == other.isSelect;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, image, title, isSelect);
    }
}
