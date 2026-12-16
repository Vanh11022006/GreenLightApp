package com.greenlightvietnam.greenlight.data.rest;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;

public final class EngagementResponse<T> extends ResponseBase {
    public final T data;

    public EngagementResponse(T data) {
        this.data = data;
    }
}
