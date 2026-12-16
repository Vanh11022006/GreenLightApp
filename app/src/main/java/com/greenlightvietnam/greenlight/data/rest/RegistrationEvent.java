package com.greenlightvietnam.greenlight.data.rest;

public enum RegistrationEvent {
    CREATED("Tạo đơn"),
    PAID("Thanh toán mô phỏng"),
    APPROVED("Duyệt đơn"),
    REJECTED("Từ chối đơn"),
    REFUNDED("Hoàn tiền mô phỏng"),
    COMPLETED("Đánh dấu hoàn tất"),
    COMPLETION_DATE_ADDED("Bổ sung ngày hoàn tất"),
    SEED_REDEEMED("Đổi gói bằng Seed"),
    SEED_REFUNDED("Hoàn điểm Seed");

    public final String title;

    RegistrationEvent(String title) {
        this.title = title;
    }
}
