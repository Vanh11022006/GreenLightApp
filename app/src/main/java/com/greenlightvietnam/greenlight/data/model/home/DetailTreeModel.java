package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class DetailTreeModel extends ResponseBase {
    public final Data data;

    public DetailTreeModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof DetailTreeModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String description;
        public final String id;
        public final String image;
        public final String name;
        public final String content;
        public final int price;

        public Data(String description, String id, String image, String name, String content, int price) {
            this.description = description;
            this.id = id;
            this.image = image;
            this.name = name;
            this.content = content;
            this.price = price;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(description, other.description)
                    && Objects.equals(id, other.id)
                    && Objects.equals(image, other.image)
                    && Objects.equals(name, other.name)
                    && Objects.equals(content, other.content)
                    && price == other.price;
        }

        @Override
        public int hashCode() {
            return Objects.hash(description, id, image, name, content, price);
        }
    }
}
