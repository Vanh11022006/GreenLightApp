package com.greenlightvietnam.greenlight.data.model.bank;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.List;

public final class UserBankModel extends ResponseBase {
    public final List<Data> data;

    public UserBankModel(List<Data> data) {
        this.data = data;
    }

    public static final class Data {
        public String bank_account = "";
        public String bank_branch = "";
        public String bank_name = "";
        public String bank_owner = "";
        public String log = "";
        public String id = "";
        public boolean is_default = false;

        public String formatBankAccount() {
            return "•••• " + bank_account.substring(Math.max(0, bank_account.length() - 4));
        }
    }
}
