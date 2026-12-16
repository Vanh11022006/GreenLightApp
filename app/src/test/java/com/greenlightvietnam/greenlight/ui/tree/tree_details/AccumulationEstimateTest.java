package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AccumulationEstimateTest {
    @Test
    public void proratesAndRoundsMonthlyProfit() {
        assertEquals(667, AccumulationEstimate.profit(100_000, 1));
        assertEquals(19_000, AccumulationEstimate.profit(475_000, 6));
    }

    @Test
    public void usesSimpleInterestForAnnualTerms() {
        assertEquals(38_000, AccumulationEstimate.profit(475_000, 12));
        assertEquals(190_000, AccumulationEstimate.profit(475_000, 60));
    }
}
