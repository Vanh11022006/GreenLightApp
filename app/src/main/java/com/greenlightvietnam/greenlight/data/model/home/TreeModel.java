package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class TreeModel extends ResponseBase {
    public final List<Data> data;

    public TreeModel(List<Data> data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof TreeModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String _id;
        public final String description;
        public final String id;
        public final String image;
        public final String name;
        public final String content;
        public final long price;
        public final int count_planted;

        public Data(String _id, String description, String id, String image, String name, String content, long price, int count_planted) {
            this._id = _id;
            this.description = description;
            this.id = id;
            this.image = image;
            this.name = name;
            this.content = content;
            this.price = price;
            this.count_planted = count_planted;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(_id, other._id)
                    && Objects.equals(description, other.description)
                    && Objects.equals(id, other.id)
                    && Objects.equals(image, other.image)
                    && Objects.equals(name, other.name)
                    && Objects.equals(content, other.content)
                    && price == other.price
                    && count_planted == other.count_planted;
        }

        @Override
        public int hashCode() {
            return Objects.hash(_id, description, id, image, name, content, price, count_planted);
        }
    }
}
