package com.greenlightvietnam.greenlight.ui.demo;

import android.content.Intent;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.profile.AccountInformationActivity;

public final class EditProfileActivity extends DemoFormActivity {
    @Override
    public void onCreate() {
        render("Thông tin tài khoản");
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.getKycDetails(false), this, LoadingType.SHOW_SHADOW,
                observer -> {
                    observer.onNext(result -> showProfile(result.info));
                    observer.onError((message, code, type) -> {
                        render("Thông tin tài khoản");
                        label("Không tải được thông tin tài khoản.");
                        action("Thử lại", this::onCreate);
                    });
                });
    }

    private void showProfile(ProfileUserModel.User profile) {
        render("Thông tin tài khoản");
        boolean verified = profile.status == 1 && profile.has_kyc_application;
        EditText name = input("Họ và tên", profile.name, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        readOnly(input("Số điện thoại", profile.phone, InputType.TYPE_CLASS_PHONE));
        DemoStore.Account local = RestAPI.serverMode ? null : DemoStore.account(getToken());
        if (local != null && local.businessName != null) label("Doanh nghiệp " + local.businessName);
        if (local != null && local.taxCode != null) label("Mã số thuế " + local.taxCode);
        EditText email = input("Email", profile.email, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText address = input("Địa chỉ", profile.address, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS);
        if (verified) {
            readOnly(name);
            readOnly(email);
            readOnly(address);
            label("Thông tin đã xác minh", true);
            readOnly(input("Ngày sinh", profile.birthday));
            readOnly(input("Giới tính", profile.sex == 0 ? "Nam" : "Nữ"));
            readOnly(input("Số CCCD/CMND", profile.cccd));
            readOnly(input("Nơi cấp", profile.issueBy));
            action("Xem hồ sơ KYC", false, () -> startActivity(new Intent(this, AccountInformationActivity.class)));
            return;
        }
        action("Lưu thông tin", () -> update(field(name), field(email), field(address)));
    }

    private static void readOnly(EditText field) {
        field.setKeyListener(null);
        field.setFocusable(false);
        field.setCursorVisible(false);
    }

    private static String field(EditText view) {
        return view.getText().toString().trim();
    }

    private void update(String name, String email, String address) {
        Runnable saved = () -> {
            var current = AppLayerManager.getInstance().profileUser.user;
            current.name = name;
            current.email = email;
            current.address = address;
            Toast.makeText(this, "Đã cập nhật thông tin.", Toast.LENGTH_SHORT).show();
            finish();
        };
        if (RestAPI.serverMode) {
            LifecycleRequests.subscribeUntilDestroy(repository.updateProfile(name, email, address), this, LoadingType.SHOW_SHADOW, observer -> {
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
