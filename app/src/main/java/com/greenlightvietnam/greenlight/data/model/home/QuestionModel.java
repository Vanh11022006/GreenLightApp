package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;

public final class QuestionModel extends ResponseBase {
    public final List<Data> data;

    public QuestionModel(List<Data> data) {
        this.data = data;
    }

    public static final class Data {
        public final String content;
        public final String id;
        public final String title;

        public Data(String content, String id, String title) {
            this.content = content;
            this.id = id;
            this.title = title;
        }
    }
}
