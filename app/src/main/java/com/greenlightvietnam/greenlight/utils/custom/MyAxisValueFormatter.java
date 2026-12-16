package com.greenlightvietnam.greenlight.utils.custom;

import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;

public final class MyAxisValueFormatter extends ValueFormatter {
    @Override
    public String getAxisLabel(float value, AxisBase axis) {
        if (value < 1_000_000) {
            return DisplayFormats.formatNumber((int) value);
        }
        if (value < 1_000_000_000) {
            return DisplayFormats.formatNumber((int) (value / 1_000_000)) + " Triệu";
        }
        return DisplayFormats.formatNumber((int) (value / 1_000_000_000)) + " Tỷ";
    }
}
