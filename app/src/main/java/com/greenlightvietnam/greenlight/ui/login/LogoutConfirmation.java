package com.greenlightvietnam.greenlight.ui.login;

import android.app.Activity;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;

public final class LogoutConfirmation {
    private LogoutConfirmation() {
    }

    public static void show(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có muốn đăng xuất không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, button) -> {
                    SharePreferencesManager.getInstance().clearLoginSession();
                    AppLayerManager.getInstance().profileUser = new ProfileUserModel();
                    Intent login = new Intent(activity, LoginActivity.class);
                    login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(login);
                })
                .show();
    }
}
