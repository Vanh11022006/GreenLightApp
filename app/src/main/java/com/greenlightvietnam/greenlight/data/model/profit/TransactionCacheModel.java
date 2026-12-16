package com.greenlightvietnam.greenlight.data.model.profit;

import com.greenlightvietnam.greenlight.data.model.home.TransactionTreeModel;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;

public final class TransactionCacheModel {
    public final SelectProjectTypeEnum selectProjectType;
    public final String projectName;
    public final long totalMoneyPayment;
    public final TransactionTreeModel.Transaction transactionTree;
    public final long timerCreate;

    public TransactionCacheModel(SelectProjectTypeEnum selectProjectType, String projectName, long totalMoneyPayment, TransactionTreeModel.Transaction transactionTree, long timerCreate) {
        this.selectProjectType = selectProjectType;
        this.projectName = projectName;
        this.totalMoneyPayment = totalMoneyPayment;
        this.transactionTree = transactionTree;
        this.timerCreate = timerCreate;
    }
}
