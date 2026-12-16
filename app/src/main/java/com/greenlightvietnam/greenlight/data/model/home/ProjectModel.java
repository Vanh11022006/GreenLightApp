package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class ProjectModel extends ResponseBase {
    public final List<Data> data;

    public ProjectModel(List<Data> data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ProjectModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String _id;
        public final String address;
        public final String content;
        public final String description;
        public final String image;
        public final double lat;
        public final double lng;
        public final int status;
        public final String title;
        public final String updated_at;

        public Data(String _id, String address, String content, String description, String image, double lat, double lng, int status, String title, String updated_at) {
            this._id = _id;
            this.address = address;
            this.content = content;
            this.description = description;
            this.image = image;
            this.lat = lat;
            this.lng = lng;
            this.status = status;
            this.title = title;
            this.updated_at = updated_at;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(_id, other._id)
                    && Objects.equals(address, other.address)
                    && Objects.equals(content, other.content)
                    && Objects.equals(description, other.description)
                    && Objects.equals(image, other.image)
                    && Double.compare(lat, other.lat) == 0
                    && Double.compare(lng, other.lng) == 0
                    && status == other.status
                    && Objects.equals(title, other.title)
                    && Objects.equals(updated_at, other.updated_at);
        }

        @Override
        public int hashCode() {
            return Objects.hash(_id, address, content, description, image, lat, lng, status, title, updated_at);
        }
    }
}
