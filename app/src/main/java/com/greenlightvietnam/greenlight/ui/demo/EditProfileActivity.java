package com.greenlightvietnam.greenlight.ui.demo;

import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;

public final class EditProfileActivity extends DemoFormActivity {
    @Override
    public void onCreate() {
        ProfileUserModel.User profile = AppLayerManager.getInstance().profileUser.user;
        if (profile.id.trim().isEmpty()) {
            finish();
            return;
        }
        render("Thông tin tài khoản");
        EditText name = input("Họ và tên", profile.name, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        label("Số điện thoại " + profile.phone);
        label("Vai trò " + ("admin".equals(profile.account_role) ? "Quản trị viên" : "Người dùng"));
        DemoStore.Account local = RestAPI.serverMode ? null : DemoStore.account(getToken());
        if (local != null && local.businessName != null) label("Doanh nghiệp " + local.businessName);
        if (local != null && local.taxCode != null) label("Mã số thuế " + local.taxCode);
        EditText email = input("Email", profile.email, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText address = input("Địa chỉ", profile.address, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS);
        action("Lưu thông tin", () -> update(profile, field(name), field(email), field(address)));
    }

    private static String field(EditText view) {
        return view.getText().toString().trim();
    }

    private void update(ProfileUserModel.User profile, String name, String email, String address) {
        Runnable saved = () -> {
            profile.name = name;
            profile.email = email;
            profile.address = address;
            Toast.makeText(this, "Đã cập nhật thông tin.", Toast.LENGTH_SHORT).show();
            finish();
        };
        if (RestAPI.serverMode) {
            var request = new KYCRequsetModel(address, "", "", "", "", email, "", name, profile.phone, 0);
            LifecycleRequests.subscribeUntilDestroy(repository.onUpdateKyc(request), this, LoadingType.SHOW_SHADOW, observer -> {
                observer.onNext(response -> {
                    saved.run();
                });
            });
        } else {
            perform(() -> {
                DemoStore.updateProfile(getToken(), name, email, address);
                saved.run();
            });
        }
    }
}
