package com.greenlightvietnam.greenlight.data.rest;

import java.util.List;

public final class AdminKycRequests {
    public final List<Request> data;

    public AdminKycRequests(List<Request> data) {
        this.data = data;
    }

    public static final class Request {
        public final String phone;
        public final String name;

        public Request(String phone, String name) {
            this.phone = phone;
            this.name = name;
        }
    }
}
