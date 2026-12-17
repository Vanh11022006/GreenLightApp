package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.demo.DemoFormActivity;

public final class KycStatusActivity extends DemoFormActivity {
    private static final String TITLE = "Xác minh tài khoản";

    @Override
    public void onCreate() {}

    @Override
    protected void onResume() {
        super.onResume();
        loadStatus();
    }

    private void loadStatus() {
        render(TITLE);
        label("Đang tải trạng thái KYC…");
        LifecycleRequests.subscribeUntilDestroy(repository.onGetKYC(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                showStatus(result.info.status);
            });
            observer.onError((message, code, type) -> {
                showFailure(message);
            });
        });
    }

    private void showStatus(int status) {
        render(TITLE);
        switch (status) {
            case 1 -> {
                section("Đã xác minh");
                action("Xem thông tin KYC", false, () -> openForm(false));
            }
            case 0 -> {
                section("Đang chờ duyệt", "Hồ sơ KYC đã được gửi đến Admin.");
                action(BuildConfig.SHARED_SERVER ? "Xem hồ sơ" : "Điền thông tin KYC",
                        () -> openForm(!BuildConfig.SHARED_SERVER));
                action("Cập nhật trạng thái", false, this::loadStatus);
            }
            default -> {
                section("Chưa xác minh");
                action("Điền thông tin KYC", () -> openForm(true));
                if (!BuildConfig.SHARED_SERVER) action("Gửi yêu cầu mô phỏng", false, this::requestVerification);
            }
        }
    }

    private void openForm(boolean editable) {
        if (!BuildConfig.SHARED_SERVER || !editable) {
            startActivity(new Intent(this, AccountInformationActivity.class).putExtra("isEditInfo", editable));
            return;
        }
        LifecycleRequests.subscribeUntilDestroy(repository.verifiedEmail(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                if (result.verified_email != null && !result.verified_email.isEmpty()) {
                    startActivity(new Intent(this, AccountInformationActivity.class).putExtra("isEditInfo", true));
                } else {
                    startActivity(new Intent(this, EmailVerificationActivity.class));
                }
            });
        });
    }

    private void requestVerification() {
        render(TITLE);
        label("Đang gửi yêu cầu…");
        LifecycleRequests.subscribeUntilDestroy(repository.onRequestKyc(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                loadStatus();
            });
            observer.onError((message, code, type) -> {
                showFailure(message);
            });
        });
    }

    private void showFailure(String message) {
        render(TITLE);
        label(message);
        action("Thử lại", this::loadStatus);
    }
}
