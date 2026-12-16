package com.greenlightvietnam.greenlight.data.model.bank;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class ConfigBackModel extends ResponseBase {
    public final List<com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel.Data> list;

    public ConfigBackModel(List<com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel.Data> list) {
        this.list = list;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ConfigBackModel other)) return false;
        return Objects.equals(list, other.list);
    }

    @Override
    public int hashCode() {
        return Objects.hash(list);
    }

    public static final class Data {
        public final int __v;
        public final String _id;
        public final String code;
        public final String created_at;
        public final String logo;
        public final String name;
        public final String short_name;
        public final String updated_at;

        public Data(int __v, String _id, String code, String created_at, String logo, String name, String short_name, String updated_at) {
            this.__v = __v;
            this._id = _id;
            this.code = code;
            this.created_at = created_at;
            this.logo = logo;
            this.name = name;
            this.short_name = short_name;
            this.updated_at = updated_at;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return __v == other.__v
                    && Objects.equals(_id, other._id)
                    && Objects.equals(code, other.code)
                    && Objects.equals(created_at, other.created_at)
                    && Objects.equals(logo, other.logo)
                    && Objects.equals(name, other.name)
                    && Objects.equals(short_name, other.short_name)
                    && Objects.equals(updated_at, other.updated_at);
        }

        @Override
        public int hashCode() {
            return Objects.hash(__v, _id, code, created_at, logo, name, short_name, updated_at);
        }
    }
}
