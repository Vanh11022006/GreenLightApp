package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class AddBankRequestModel {
    public final String bank_code;
    public final String bank_owner;
    public final String bank_account;

    public AddBankRequestModel(String bank_code, String bank_owner, String bank_account) {
        this.bank_code = bank_code;
        this.bank_owner = bank_owner;
        this.bank_account = bank_account;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof AddBankRequestModel other)) return false;
        return Objects.equals(bank_code, other.bank_code)
                && Objects.equals(bank_owner, other.bank_owner)
                && Objects.equals(bank_account, other.bank_account);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bank_code, bank_owner, bank_account);
    }
}
