package com.greenlightvietnam.greenlight.data.model.request;

public final class KYCRequsetModel {
    public final String address;
    public final String citizenCard_back_url_origina;
    public final String citizenCard_front_url_original;
    public final String citizen_id;
    public final String dateOfBird;
    public final String email;
    public final String issueBy;
    public final String name;
    public final String phone;
    public final int sex;

    public KYCRequsetModel(
            String address, String citizenCard_back_url_origina,
            String citizenCard_front_url_original, String citizen_id, String dateOfBird,
            String email, String issueBy, String name, String phone, int sex
    ) {
        this.address = address;
        this.citizenCard_back_url_origina = citizenCard_back_url_origina;
        this.citizenCard_front_url_original = citizenCard_front_url_original;
        this.citizen_id = citizen_id;
        this.dateOfBird = dateOfBird;
        this.email = email;
        this.issueBy = issueBy;
        this.name = name;
        this.phone = phone;
        this.sex = sex;
    }
}
