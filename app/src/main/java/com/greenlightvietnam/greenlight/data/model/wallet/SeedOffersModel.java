package com.greenlightvietnam.greenlight.data.model.wallet;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;

public final class SeedOffersModel extends ResponseBase {
    public List<Offer> data;

    public static final class Offer {
        public String projectId;
        public String project;
        public String packId;
        public String pack;
        public String treeId;
        public String tree;
        public int count;
        public long vnd;
        public int points;
    }
}
