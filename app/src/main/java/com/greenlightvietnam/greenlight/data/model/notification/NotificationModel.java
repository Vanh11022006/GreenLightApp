package com.greenlightvietnam.greenlight.data.model.notification;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;

public final class NotificationModel extends ResponseBase {
    public final List<Data> data;

    public NotificationModel(List<Data> data) {
        this.data = data;
    }

    public static final class Data {
        public final String content;
        public final String created_at;
        public final String id;
        public final String title;
        public final boolean isRead;
        public final String type;
        public final String registration_id;

        public Data(
                String content, String created_at, String id, String title, boolean isRead,
                String type, String registration_id
        ) {
            this.content = content;
            this.created_at = created_at;
            this.id = id;
            this.title = title;
            this.isRead = isRead;
            this.type = type;
            this.registration_id = registration_id;
        }

        public Data withRead(boolean read) {
            return new Data(content, created_at, id, title, read, type, registration_id);
        }
    }
}
