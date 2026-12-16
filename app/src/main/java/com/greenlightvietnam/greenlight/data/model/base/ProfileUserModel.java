package com.greenlightvietnam.greenlight.data.model.base;

public final class ProfileUserModel extends ResponseBase {
    public User user = new User();
    public String access_token = "";
    public String refresh_token = "";

    public static class User {
        public String job_title = "";
        public String avatar = "";
        public String token = "";
        public String id = "";
        public String name = "";
        public String phone_number = "";
        public String email = "";
        public String address = "";
        public String phone = "";
        public String account_role = "";
        public int isVerify = 0;
        public String birthday = "";
        public String citizen_id = "";
        public String cccd = "";
        public String citizenCard_back_url_origina = "";
        public String citizenCard_front_url_original = "";
        public String citizenCard_front_url_preview = "";
        public String citizenCard_back_url_preview = "";
        public int sex = -1;
        public boolean has_kyc_application;
        public int status = -1;
        public String user_id = "";
        public String issueBy = "";
    }
}
