package com.greenlightvietnam.greenlight.data.model.request;

public final class WithdrawRequestModel {
    public final String id;
    public final String bank_account;
    public final String bank_name;
    public final String bank_owner;
    public final int total;
    public final String request_id;

    public WithdrawRequestModel(
            String id, String bank_account, String bank_name, String bank_owner, int total,
            String request_id
    ) {
        this.id = id;
        this.bank_account = bank_account;
        this.bank_name = bank_name;
        this.bank_owner = bank_owner;
        this.total = total;
        this.request_id = request_id;
    }
}
