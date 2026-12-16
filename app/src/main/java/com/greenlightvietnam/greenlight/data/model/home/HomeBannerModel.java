package com.greenlightvietnam.greenlight.data.model.home;

import java.util.Objects;

public final class HomeBannerModel {
    public final int image;
    public final int background;
    public final int textBtn;
    public final int contentBanner;

    public HomeBannerModel(int image, int background, int textBtn, int contentBanner) {
        this.image = image;
        this.background = background;
        this.textBtn = textBtn;
        this.contentBanner = contentBanner;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof HomeBannerModel other)) return false;
        return image == other.image
                && background == other.background
                && textBtn == other.textBtn
                && contentBanner == other.contentBanner;
    }

    @Override
    public int hashCode() {
        return Objects.hash(image, background, textBtn, contentBanner);
    }
}
