package com.greenlightvietnam.greenlight.data.model.home;

import java.util.Objects;

public final class ChartProfitModel {
    public final String day;
    public final int total;

    public ChartProfitModel(String day, int total) {
        this.day = day;
        this.total = total;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ChartProfitModel other)) return false;
        return Objects.equals(day, other.day)
                && total == other.total;
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, total);
    }
}
