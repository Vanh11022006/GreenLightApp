package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Collections;
import java.util.Map;

public final class TransactionTreeRequestModel {
    public int count_package;
    public int count_tree;
    public int green;
    public String package_invest;
    public String project_id;
    public long saleoff;
    public long total;
    public String tree_id;
    public String treeName;
    public boolean give;
    public String holiday_id = "";
    public InfoSend info_send;
    public String timer = "";
    public Map<String, Integer> package_quantities = Collections.emptyMap();

    public TransactionTreeRequestModel(
            int count_package, int count_tree, int green, String package_invest, String project_id,
            long saleoff, long total, String tree_id, String treeName
    ) {
        this.count_package = count_package;
        this.count_tree = count_tree;
        this.green = green;
        this.package_invest = package_invest;
        this.project_id = project_id;
        this.saleoff = saleoff;
        this.total = total;
        this.tree_id = tree_id;
        this.treeName = treeName;
    }

    public static final class InfoSend {
        public String name;
        public String phone;
        public String email;
        public String message;
        public String timer;

        public InfoSend(String name, String phone, String email, String message, String timer) {
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.message = message;
            this.timer = timer;
        }
    }
}
