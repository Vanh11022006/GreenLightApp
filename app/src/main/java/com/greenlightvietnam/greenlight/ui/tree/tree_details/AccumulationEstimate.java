package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class AccumulationEstimate {
    static final int ANNUAL_RATE_PERCENT = 8;

    private AccumulationEstimate() {}

    static long profit(long principal, int months) {
        return BigDecimal.valueOf(principal)
                .multiply(BigDecimal.valueOf((long) ANNUAL_RATE_PERCENT * months))
                .divide(BigDecimal.valueOf(12 * 100), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
