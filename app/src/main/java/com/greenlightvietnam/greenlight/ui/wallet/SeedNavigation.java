package com.greenlightvietnam.greenlight.ui.wallet;

import android.app.Activity;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;

public final class SeedNavigation {
    private SeedNavigation() {}

    public static void open(Fragment fragment, Class<? extends Activity> screen) {
        if (RestAPI.serverMode) {
            fragment.startActivity(new Intent(fragment.requireContext(), screen));
        } else {
            new AlertDialog.Builder(fragment.requireContext())
                    .setTitle("Cần kết nối máy chủ")
                    .setMessage("Điểm danh và đổi quà sử dụng điểm Seed trên máy chủ GreenLight.")
                    .setPositiveButton("Đóng", null)
                    .show();
        }
    }
}
