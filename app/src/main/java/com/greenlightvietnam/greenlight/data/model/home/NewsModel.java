package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;

public final class NewsModel extends ResponseBase {
    public final List<Data> data;

    public NewsModel(List<Data> data) {
        this.data = data;
    }

    public static final class Data {
        public final String _id;
        public final String created_at;
        public final String description;
        public final String id;
        public final String image;
        public final String title;

        public Data(String _id, String created_at, String description, String id, String image, String title) {
            this._id = _id;
            this.created_at = created_at;
            this.description = description;
            this.id = id;
            this.image = image;
            this.title = title;
        }
    }
}
