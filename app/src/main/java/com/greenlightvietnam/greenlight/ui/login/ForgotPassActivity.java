package com.greenlightvietnam.greenlight.ui.login;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityForgotPassBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.ui.login.login_enum.VerifyTypeEnum;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;

public final class ForgotPassActivity extends BaseActivity<ActivityForgotPassBinding> {
    private final ActivityResultLauncher<Intent> verifyOtp = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public ForgotPassActivity() {
        super(ActivityForgotPassBinding::inflate);
    }

    @Override
    public void onCreate() {
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.include.tvCategory.setText(R.string.forgot_pass);
        if (binding.edtAccount.getEditText() != null) {
            binding.edtAccount.getEditText().addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
                @Override public void afterTextChanged(Editable text) { }
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                    updateButton();
                }
            });
        }
        binding.btnNext.setOnClickListener(view -> requestOtp());
    }

    private void requestOtp() {
        String account = binding.edtAccount.getText();
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onForgotPassword(account), this,
                LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        verifyOtp.launch(new Intent(this, OTPActivity.class)
                                .putExtra("verifyType", VerifyTypeEnum.FORGOT_PASS).putExtra("account", account));
                    });
                    observer.onError((message, code, type) -> {
                        if (Defaults.VALIDATE_INPUT_PHONE.equals(code) || Defaults.VALIDATE_INPUT_EMAIL.equals(code)) {
                            showAccountError();
                        } else {
                            AppDialogs.onDialogNotification(this, message, DialogNotificationType.ERROR, null);
                        }
                    });
                });
    }

    private void showAccountError() {
        if (binding.edtAccount.getEditText() != null) {
            Keyboard.showSoftKeyboard(this, binding.edtAccount.getEditText());
            binding.edtAccount.getEditText().setBackgroundResource(R.drawable.shape_edt_error);
        }
        if (binding.edtAccount.getTvError() != null) {
            binding.edtAccount.getTvError().setText(R.string.error_input_phone_empty);
            binding.edtAccount.getTvError().setVisibility(View.VISIBLE);
        }
    }

    private void updateButton() {
        if (binding.edtAccount.getEditText() != null) {
            binding.edtAccount.getEditText().setBackgroundResource(R.drawable.shape_edt);
        }
        String account = binding.edtAccount.getText();
        boolean enabled = account != null && !account.isEmpty();
        binding.btnNext.setEnabled(enabled);
        binding.btnNext.setBackgroundResource(enabled ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }
}
