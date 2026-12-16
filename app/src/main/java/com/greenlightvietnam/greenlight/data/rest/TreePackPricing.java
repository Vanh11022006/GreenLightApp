package com.greenlightvietnam.greenlight.data.rest;

public final class TreePackPricing {
    private TreePackPricing() {
    }

    public static long discountedTreePackPrice(long pricePerTree, int treeCount, int discount) {
        long subtotal = pricePerTree * treeCount;
        return subtotal - subtotal * discount / 100;
    }
}
