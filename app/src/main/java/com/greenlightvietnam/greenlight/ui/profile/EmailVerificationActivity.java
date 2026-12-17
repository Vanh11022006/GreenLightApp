package com.greenlightvietnam.greenlight.ui.profile;

import android.text.InputType;
import android.util.Patterns;
import android.widget.Toast;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.ui.demo.DemoFormActivity;

public final class EmailVerificationActivity extends DemoFormActivity {
    private static final String TITLE = "Xác minh email";

    @Override
    public void onCreate() {
        render(TITLE);
        LifecycleRequests.subscribeUntilDestroy(repository.verifiedEmail(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> showForm(result.verified_email));
        });
    }

    private void showForm(String verified) {
        render(TITLE);
        label(verified == null || verified.isEmpty()
                ? "Xác minh email để nhận mã đặt lại mật khẩu." : "Email đã xác minh · " + verified);
        var email = input("Email nhận mã", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        var password = input("Mật khẩu hiện tại", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        action("Gửi mã", () -> {
            String recipient = email.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(recipient).matches()) {
                email.setError("Email không hợp lệ.");
                return;
            }
            LifecycleRequests.subscribeUntilDestroy(repository.requestEmailVerification(recipient, password.getText().toString()),
                    this, LoadingType.SHOW_SHADOW, observer -> observer.onNext(result -> showCode(recipient, verified)));
        });
    }

    private void showCode(String recipient, String verified) {
        render(TITLE);
        int at = recipient.indexOf('@');
        label("Mã đã được gửi tới " + recipient.substring(0, 1) + "•••" + recipient.substring(at));
        var code = input("Mã OTP gồm 6 số", "", InputType.TYPE_CLASS_NUMBER);
        code.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        action("Xác minh", () -> {
            String value = code.getText().toString();
            if (value.length() != 6) {
                code.setError("Vui lòng nhập đủ 6 số.");
                return;
            }
            LifecycleRequests.subscribeUntilDestroy(repository.confirmEmailVerification(value), this, LoadingType.SHOW_SHADOW,
                    observer -> observer.onNext(result -> {
                        Toast.makeText(this, "Đã xác minh email.", Toast.LENGTH_SHORT).show();
                        finish();
                    }));
        });
        action("Đổi email hoặc gửi lại mã", false, () -> showForm(verified));
    }
}
