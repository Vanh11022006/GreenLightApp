package com.greenlightvietnam.greenlight.data.model.profile;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.ArrayList;
import java.util.List;

public final class ForestModel extends ResponseBase {
    public final Data data;
    public final List<History> list_history;

    public ForestModel(Data data, List<History> list_history) {
        this.data = data;
        this.list_history = list_history;
    }

    public static final class Data {
        public final ArrayList<Stati> statis;
        public final ProfitSummary profit;

        public Data(ArrayList<Stati> statis, ProfitSummary profit) {
            this.statis = statis;
            this.profit = profit;
        }

        public static final class Stati {
            public final String title;
            public final String type;
            public final double value;

            public Stati(String title, String type, double value) {
                this.title = title;
                this.type = type;
                this.value = value;
            }
        }
    }

    public static final class History {
        public final int count_tree;
        public final String id;
        public final String project;
        public final String packs;
        public final String certification;
        public final ProfitDetail profit;
        public final boolean received_gift;
        public final String project_id;
        public final int seed_cost;

        public History(
                int count_tree, String id, String project, String packs, String certification,
                ProfitDetail profit, boolean received_gift, String project_id, int seed_cost
        ) {
            this.count_tree = count_tree;
            this.id = id;
            this.project = project;
            this.packs = packs;
            this.certification = certification;
            this.profit = profit;
            this.received_gift = received_gift;
            this.project_id = project_id;
            this.seed_cost = seed_cost;
        }
    }

    public static final class ProfitSummary {
        public final String asOf;
        public final long total;
        public final int countedOrders;
        public final int missingCompletionOrders;
        public final int missingPaymentOrders;

        public ProfitSummary(
                String asOf, long total, int countedOrders, int missingCompletionOrders,
                int missingPaymentOrders
        ) {
            this.asOf = asOf;
            this.total = total;
            this.countedOrders = countedOrders;
            this.missingCompletionOrders = missingCompletionOrders;
            this.missingPaymentOrders = missingPaymentOrders;
        }
    }

    public static final class ProfitDetail {
        public final Long paidAmount;
        public final String completedOn;
        public final Long days;
        public final Long amount;

        public ProfitDetail(Long paidAmount, String completedOn, Long days, Long amount) {
            this.paidAmount = paidAmount;
            this.completedOn = completedOn;
            this.days = days;
            this.amount = amount;
        }
    }
}
