package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class TreePackageModel extends ResponseBase {
    public final List<Data> data;

    public TreePackageModel(List<Data> data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof TreePackageModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String _id;
        public final String description;
        public final int green;
        public int count;
        public final String image;
        public final int price;
        public final int max;
        public final int sale;
        public final int sort;
        public final String title;
        public final int tree;
        public final List<String> type;
        public final String updated_at;

        public Data(String _id, String description, int green, int count, String image, int price, int max, int sale, int sort, String title, int tree, List<String> type, String updated_at) {
            this._id = _id;
            this.description = description;
            this.green = green;
            this.count = count;
            this.image = image;
            this.price = price;
            this.max = max;
            this.sale = sale;
            this.sort = sort;
            this.title = title;
            this.tree = tree;
            this.type = type;
            this.updated_at = updated_at;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(_id, other._id)
                    && Objects.equals(description, other.description)
                    && green == other.green
                    && count == other.count
                    && Objects.equals(image, other.image)
                    && price == other.price
                    && max == other.max
                    && sale == other.sale
                    && sort == other.sort
                    && Objects.equals(title, other.title)
                    && tree == other.tree
                    && Objects.equals(type, other.type)
                    && Objects.equals(updated_at, other.updated_at);
        }

        @Override
        public int hashCode() {
            return Objects.hash(_id, description, green, count, image, price, max, sale, sort, title, tree, type, updated_at);
        }
    }
}
