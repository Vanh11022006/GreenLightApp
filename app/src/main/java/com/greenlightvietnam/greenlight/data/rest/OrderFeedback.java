package com.greenlightvietnam.greenlight.data.rest;

import androidx.annotation.Nullable;
import com.google.gson.annotations.SerializedName;

public final class OrderFeedback {
    public final String id;
    public final String content;
    @SerializedName("status_label")
    public final String statusLabel;
    @Nullable public final String reply;

    public OrderFeedback(String id, String content, String statusLabel) {
        this(id, content, statusLabel, null);
    }

    public OrderFeedback(String id, String content, String statusLabel, @Nullable String reply) {
        this.id = id;
        this.content = content;
        this.statusLabel = statusLabel;
        this.reply = reply;
    }
}
