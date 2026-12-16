package com.greenlightvietnam.greenlight.data.model.home;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.ArrayList;
import java.util.List;

public final class PackageInvestModel extends ResponseBase {
    public final ArrayList<Data> data;

    public PackageInvestModel(ArrayList<Data> data) {
        this.data = data;
    }

    public static final class Data {
        public String _id = "";
        public String benefit = "";
        public String content = "";
        public String description = "";
        public String image_mobile = "";
        public String image_mobile_invest = "";
        public String image_web = "";
        public double profit = 0.0;
        public boolean profit_status = false;
        public boolean isHide = false;
        public int sort = 0;
        public int type_flow = 0;
        public String title = "";
        public String icon = "";
        public List<String> type = new ArrayList<>();

        public Data() {
        }

        public Data(String id, String title) {
            this._id = id;
            this.title = title;
        }
    }
}
