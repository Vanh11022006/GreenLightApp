package com.greenlightvietnam.greenlight.data.rest;

import androidx.annotation.Nullable;

public final class AdminDecision {
    public final DemoStore.Status status;
    public final @Nullable String reason;

    public AdminDecision(DemoStore.Status status, String reason) {
        this.status = status;
        this.reason = reason;
    }
}
