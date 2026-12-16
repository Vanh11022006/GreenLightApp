package com.greenlightvietnam.greenlight.data.model.contract;

import androidx.annotation.Nullable;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;
import java.util.Objects;

public final class ContractModel extends ResponseBase {
    public final List<Data> list;
    public final int total_unsigned;
    public final int total;
    public final int page;

    public ContractModel(List<Data> list, int total_unsigned, int total, int page) {
        this.list = list;
        this.total_unsigned = total_unsigned;
        this.total = total;
        this.page = page;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ContractModel other)) return false;
        return Objects.equals(list, other.list)
                && total_unsigned == other.total_unsigned
                && total == other.total
                && page == other.page;
    }

    @Override
    public int hashCode() {
        return Objects.hash(list, total_unsigned, total, page);
    }

    public static final class Detail extends ResponseBase {
        public final Data data;

        public Detail(Data data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Detail other)) return false;
            return Objects.equals(data, other.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(data);
        }
    }

    public static final class Data {
        public final String _id;
        public final String certification_url;
        public final int count_package;
        public final int count_tree;
        public final String created_at;
        public final String package_title;
        public final String project_title;
        public int sign;
        public final int total;
        public final String tree_title;
        public final String image;
        public final String registration_status;
        public final @Nullable String rejection_reason;
        public final @Nullable String registration_status_code;
        public final boolean received_gift;
        public final int seed_cost;

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image, String registration_status, @Nullable String rejection_reason, @Nullable String registration_status_code, boolean received_gift, int seed_cost) {
            this._id = _id;
            this.certification_url = certification_url;
            this.count_package = count_package;
            this.count_tree = count_tree;
            this.created_at = created_at;
            this.package_title = package_title;
            this.project_title = project_title;
            this.sign = sign;
            this.total = total;
            this.tree_title = tree_title;
            this.image = image;
            this.registration_status = registration_status;
            this.rejection_reason = rejection_reason;
            this.registration_status_code = registration_status_code;
            this.received_gift = received_gift;
            this.seed_cost = seed_cost;
        }

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image, String registration_status, @Nullable String rejection_reason, @Nullable String registration_status_code, boolean received_gift) {
            this(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, registration_status, rejection_reason, registration_status_code, received_gift, 0);
        }

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image, String registration_status, @Nullable String rejection_reason, @Nullable String registration_status_code) {
            this(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, registration_status, rejection_reason, registration_status_code, false, 0);
        }

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image, String registration_status, @Nullable String rejection_reason) {
            this(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, registration_status, rejection_reason, null, false, 0);
        }

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image, String registration_status) {
            this(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, registration_status, null, null, false, 0);
        }

        public Data(String _id, String certification_url, int count_package, int count_tree, String created_at, String package_title, String project_title, int sign, int total, String tree_title, String image) {
            this(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, "", null, null, false, 0);
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof Data other)) return false;
            return Objects.equals(_id, other._id)
                    && Objects.equals(certification_url, other.certification_url)
                    && count_package == other.count_package
                    && count_tree == other.count_tree
                    && Objects.equals(created_at, other.created_at)
                    && Objects.equals(package_title, other.package_title)
                    && Objects.equals(project_title, other.project_title)
                    && sign == other.sign
                    && total == other.total
                    && Objects.equals(tree_title, other.tree_title)
                    && Objects.equals(image, other.image)
                    && Objects.equals(registration_status, other.registration_status)
                    && Objects.equals(rejection_reason, other.rejection_reason)
                    && Objects.equals(registration_status_code, other.registration_status_code)
                    && received_gift == other.received_gift
                    && seed_cost == other.seed_cost;
        }

        @Override
        public int hashCode() {
            return Objects.hash(_id, certification_url, count_package, count_tree, created_at, package_title, project_title, sign, total, tree_title, image, registration_status, rejection_reason, registration_status_code, received_gift, seed_cost);
        }
    }
}
