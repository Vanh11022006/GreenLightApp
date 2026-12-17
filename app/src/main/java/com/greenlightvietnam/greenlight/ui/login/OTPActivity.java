package com.greenlightvietnam.greenlight.ui.login;

import android.content.Intent;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.text.HtmlCompat;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityOtpBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import java.util.Locale;

public final class OTPActivity extends BaseActivity<ActivityOtpBinding> {
    private final ActivityResultLauncher<Intent> createPassword = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private String account;
    private CountDownTimer timer;

    public OTPActivity() {
        super(ActivityOtpBinding::inflate);
    }

    @Override
    public void onCreate() {
        account = getIntent().getStringExtra("account");
        if (account == null) account = "";
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.include.tvCategory.setText(R.string.verify_otp);
        if (BuildConfig.SHARED_SERVER) {
            binding.tvNotifyOtpSendInfo.setText("Nếu tài khoản có email đã xác minh, mã sẽ được gửi đến email đó.");
        } else binding.tvNotifyOtpSendInfo.setText(HtmlCompat.fromHtml(
                "Số điện thoại: " + maskedOtpPhone(account) + "<br>Mã thử nghiệm: <b>" + DemoStore.OTP + "</b>",
                HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.tvErrorOtp.setVisibility(View.GONE);
        binding.btnRefreshOtp.setOnClickListener(view -> refreshOtp());
        binding.btnVerify.setOnClickListener(view -> verifyOtp());
        startTimer();
        watchOtp();
        Keyboard.showSoftKeyboard(this, binding.paintView);
        Keyboard.showSoftKeyboard(this, binding.edtOTP);
    }

    private void watchOtp() {
        TextView[] hints = {binding.placeholder1, binding.placeholder2, binding.placeholder3,
                binding.placeholder4, binding.placeholder5, binding.placeholder6};
        binding.edtOTP.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable text) {
                binding.tvErrorOtp.setVisibility(View.GONE);
                for (int i = 0; i < hints.length; i++) {
                    hints[i].setVisibility(i < text.length() ? View.INVISIBLE : View.VISIBLE);
                }
                boolean complete = text.length() == 6;
                binding.btnVerify.setEnabled(complete);
                binding.btnVerify.setBackgroundResource(complete ? R.color.colorPrimary : R.color.backgroundBtnDisable);
            }
        });
    }

    private void refreshOtp() {
        LifecycleRequests.subscribeUntilDestroy(repository.onForgotPassword(account), this, LoadingType.SHOW_SHADOW,
                observer -> {
                    observer.onNext(response -> {
                        startTimer();
                    });
                });
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        binding.btnRefreshOtp.setEnabled(false);
        timer = new CountDownTimer(300_000, 1_000) {
            @Override public void onTick(long remaining) {
                showOtpTimer(binding.btnRefreshOtp, remaining);
            }
            @Override public void onFinish() {
                binding.btnRefreshOtp.setEnabled(true);
                binding.btnRefreshOtp.setText("Gửi lại mã");
            }
        };
        timer.start();
    }

    private void verifyOtp() {
        String code = binding.edtOTP.getText().toString().trim();
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onVerifyOtpForgotPassword(account, code), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        if (BuildConfig.SHARED_SERVER && response.reset_token == null) {
                            binding.tvErrorOtp.setText("Máy chủ chưa hỗ trợ đặt lại mật khẩu qua email.");
                            binding.tvErrorOtp.setVisibility(View.VISIBLE);
                            return;
                        }
                        var intent = new Intent(this, CreatePasswordActivity.class).putExtra("account", account);
                        if (response.reset_token != null) intent.putExtra("reset_token", response.reset_token);
                        else intent.putExtra("otp", code);
                        createPassword.launch(intent);
                    });
                    observer.onError((message, status, type) -> {
                        binding.tvErrorOtp.setText(message);
                        binding.tvErrorOtp.setVisibility(View.VISIBLE);
                    });
                });
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }

    public static String maskedOtpPhone(String phone) {
        return phone.length() > 6
                ? phone.substring(0, 3) + "••••" + phone.substring(phone.length() - 3)
                : "••••" + phone.substring(Math.max(0, phone.length() - 2));
    }

    public static String otpTimeRemaining(long millis) {
        long seconds = (millis + 999) / 1000;
        return String.format(Locale.ROOT, "Mã còn %02d:%02d", seconds / 60, seconds % 60);
    }

    static void showOtpTimer(TextView button, long remaining) {
        boolean resend = BuildConfig.SHARED_SERVER && remaining <= 240_000;
        button.setEnabled(resend);
        button.setText(resend ? "Gửi lại mã · " + otpTimeRemaining(remaining) : otpTimeRemaining(remaining));
    }
}
