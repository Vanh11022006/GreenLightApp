package com.greenlightvietnam.greenlight.data.model.request;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.ArrayList;
import java.util.Objects;

public final class CertificationRequestModel extends ResponseBase {
    public final ArrayList<Data> list;
    public final int page;

    public CertificationRequestModel(ArrayList<Data> list, int page) {
        this.list = list;
        this.page = page;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof CertificationRequestModel other)) return false;
        return Objects.equals(list, other.list)
                && page == other.page;
    }

    @Override
    public int hashCode() {
        return Objects.hash(list, page);
    }

    public static final class Data {
        public final String id;
        public final String image;
        public String nameFile;

        public Data(String id, String image, String nameFile) {
            this.id = id;
            this.image = image;
            this.nameFile = nameFile;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(id, other.id)
                    && Objects.equals(image, other.image)
                    && Objects.equals(nameFile, other.nameFile);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, image, nameFile);
        }
    }
}
