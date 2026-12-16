package com.greenlightvietnam.greenlight.data.model.base;

import java.util.Objects;

public final class TermsOfServiceModel extends ResponseBase {
    public final Data data;

    public TermsOfServiceModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof TermsOfServiceModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String content;

        public Data(String content) {
            this.content = content;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(content, other.content);
        }

        @Override
        public int hashCode() {
            return Objects.hash(content);
        }
    }
}
