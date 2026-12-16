package com.greenlightvietnam.greenlight.data.model.profile;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class ContactModel extends ResponseBase {
    public final Data data;

    public ContactModel(Data data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ContactModel other)) return false;
        return Objects.equals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    public static final class Data {
        public final String address;
        public final String email;
        public final String phone;
        public final String time;
        public final String title;
        public final String website;

        public Data(String address, String email, String phone, String time, String title, String website) {
            this.address = address;
            this.email = email;
            this.phone = phone;
            this.time = time;
            this.title = title;
            this.website = website;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(address, other.address)
                    && Objects.equals(email, other.email)
                    && Objects.equals(phone, other.phone)
                    && Objects.equals(time, other.time)
                    && Objects.equals(title, other.title)
                    && Objects.equals(website, other.website);
        }

        @Override
        public int hashCode() {
            return Objects.hash(address, email, phone, time, title, website);
        }
    }
}
