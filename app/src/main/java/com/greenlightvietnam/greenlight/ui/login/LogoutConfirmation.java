package com.greenlightvietnam.greenlight.ui.login;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;

public final class LogoutConfirmation {
    private LogoutConfirmation() {
    }

    public static void show(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có muốn đăng xuất không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, button) ->
                        LoginActivity.openAfterEndingSession(activity, ""))
                .show();
    }
}
