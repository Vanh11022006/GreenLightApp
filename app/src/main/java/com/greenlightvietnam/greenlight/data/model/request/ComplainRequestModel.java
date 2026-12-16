package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class ComplainRequestModel {
    public String content;
    public String image;
    public String transaction_id;

    public ComplainRequestModel(String content, String image, String transaction_id) {
        this.content = content;
        this.image = image;
        this.transaction_id = transaction_id;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ComplainRequestModel other)) return false;
        return Objects.equals(content, other.content)
                && Objects.equals(image, other.image)
                && Objects.equals(transaction_id, other.transaction_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, image, transaction_id);
    }
}
