package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;

public final class ApprovedKyc {
    private ApprovedKyc() {
    }

    public static void require(AppCompatActivity activity, Repository repository, Runnable onApproved) {
        LifecycleRequests.subscribeUntilDestroy(repository.onGetKYC(), activity, LoadingType.SHOW_SHADOW,
                observer -> {
                    observer.onNext(response -> {
                        int status = response.info.status;
                        if (status == 1) {
                            onApproved.run();
                        } else {
                            showVerificationPrompt(activity, status);
                        }
                    });
                });
    }

    private static void showVerificationPrompt(AppCompatActivity activity, int status) {
        String message = status == 0
                ? "Yêu cầu KYC đang chờ Admin duyệt. Bạn có thể dùng chức năng này sau khi được duyệt."
                : "Bạn cần xác minh tài khoản và được Admin duyệt trước khi dùng chức năng này.";
        new AlertDialog.Builder(activity)
                .setTitle("Cần xác minh tài khoản")
                .setMessage(message)
                .setNegativeButton("Đóng", null)
                .setPositiveButton("Mở xác minh tài khoản", (dialog, button) ->
                        activity.startActivity(new Intent(activity, KycStatusActivity.class)))
                .show();
    }
}
