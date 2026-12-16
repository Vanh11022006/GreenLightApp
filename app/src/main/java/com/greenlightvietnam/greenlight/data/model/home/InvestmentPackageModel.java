package com.greenlightvietnam.greenlight.data.model.home;

import java.util.Objects;

public final class InvestmentPackageModel {
    public String title;
    public String description;
    public String profitPercentage;
    public int background;
    public int icon;

    public InvestmentPackageModel(String title, String description, String profitPercentage, int background, int icon) {
        this.title = title;
        this.description = description;
        this.profitPercentage = profitPercentage;
        this.background = background;
        this.icon = icon;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof InvestmentPackageModel other)) return false;
        return Objects.equals(title, other.title)
                && Objects.equals(description, other.description)
                && Objects.equals(profitPercentage, other.profitPercentage)
                && background == other.background
                && icon == other.icon;
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, description, profitPercentage, background, icon);
    }
}
