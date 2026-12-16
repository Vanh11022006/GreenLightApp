package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class ProjectDetailModel extends ResponseBase {
    public final Data data;

    public ProjectDetailModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ProjectDetailModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String address;
        public final int area;
        public final String content;
        public final int count_tree;
        public final String description;
        public final String id;
        public final List<String> images;
        public final int occupancy;
        public final String title;
        public final int status;

        public Data(String address, int area, String content, int count_tree, String description, String id, List<String> images, int occupancy, String title, int status) {
            this.address = address;
            this.area = area;
            this.content = content;
            this.count_tree = count_tree;
            this.description = description;
            this.id = id;
            this.images = images;
            this.occupancy = occupancy;
            this.title = title;
            this.status = status;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(address, other.address)
                    && area == other.area
                    && Objects.equals(content, other.content)
                    && count_tree == other.count_tree
                    && Objects.equals(description, other.description)
                    && Objects.equals(id, other.id)
                    && Objects.equals(images, other.images)
                    && occupancy == other.occupancy
                    && Objects.equals(title, other.title)
                    && status == other.status;
        }

        @Override
        public int hashCode() {
            return Objects.hash(address, area, content, count_tree, description, id, images, occupancy, title, status);
        }
    }
}
