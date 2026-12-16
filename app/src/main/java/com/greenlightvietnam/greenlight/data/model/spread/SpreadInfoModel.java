package com.greenlightvietnam.greenlight.data.model.spread;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class SpreadInfoModel extends ResponseBase {
    public final Data data;

    public SpreadInfoModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof SpreadInfoModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String code;
        public final String id;
        public final String link;
        public final String url;

        public Data(String code, String id, String link, String url) {
            this.code = code;
            this.id = id;
            this.link = link;
            this.url = url;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(code, other.code)
                    && Objects.equals(id, other.id)
                    && Objects.equals(link, other.link)
                    && Objects.equals(url, other.url);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, id, link, url);
        }
    }
}
