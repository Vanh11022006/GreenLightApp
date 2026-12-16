package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class NewsDetailModel extends ResponseBase {
    public final Data data;
    public final List<Data> list;

    public NewsDetailModel(Data data, List<Data> list) {
        this.data = data;
        this.list = list;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof NewsDetailModel other)) return false;
        return Objects.equals(data, other.data)
                && Objects.equals(list, other.list);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, list);
    }

    public static final class Data {
        public final int __v;
        public final String _id;
        public final String content;
        public final String created_at;
        public final String description;
        public final String image;
        public final String title;
        public final String updated_at;

        public Data(int __v, String _id, String content, String created_at, String description, String image, String title, String updated_at) {
            this.__v = __v;
            this._id = _id;
            this.content = content;
            this.created_at = created_at;
            this.description = description;
            this.image = image;
            this.title = title;
            this.updated_at = updated_at;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return __v == other.__v
                    && Objects.equals(_id, other._id)
                    && Objects.equals(content, other.content)
                    && Objects.equals(created_at, other.created_at)
                    && Objects.equals(description, other.description)
                    && Objects.equals(image, other.image)
                    && Objects.equals(title, other.title)
                    && Objects.equals(updated_at, other.updated_at);
        }

        @Override
        public int hashCode() {
            return Objects.hash(__v, _id, content, created_at, description, image, title, updated_at);
        }
    }
}
