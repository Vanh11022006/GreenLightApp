package com.greenlightvietnam.greenlight.ui.login;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityCreatePasswrodBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.login.login_enum.VerifyTypeEnum;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;

public final class CreatePasswordActivity extends BaseActivity<ActivityCreatePasswrodBinding> {
    public CreatePasswordActivity() {
        super(ActivityCreatePasswrodBinding::inflate);
    }

    @Override
    public void onCreate() {
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.include.tvCategory.setText(R.string.create_new_pass);
        resetErrors();
        watch(binding.edtPass);
        watch(binding.edtVerifyPass);
        binding.btnVerify.setOnClickListener(view -> save());
    }

    private void watch(FormField field) {
        if (field.getEditText() != null) field.getEditText().setOnFocusChangeListener((view, focused) -> {
            if (focused) resetErrors();
        });
        field.setOnClickListener(view -> resetErrors());
        TextInputListeners.afterTextChanged(field, text -> updateButton());
    }

    private void updateButton() {
        resetErrors();
        boolean active = !value(binding.edtPass).isEmpty() && !value(binding.edtVerifyPass).isEmpty();
        binding.btnVerify.setEnabled(active);
        binding.btnVerify.setBackgroundResource(active ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private void resetErrors() {
        reset(binding.viewInputPass, binding.tvErrorPass);
        reset(binding.viewInputVerifyPass, binding.tvErrorVerifyPass);
        }

    private void reset(View background, TextView error) {
        background.setBackgroundResource(R.drawable.shape_edt);
        error.setVisibility(View.GONE);
    }

    private void showError(FormField field, View background, TextView error, String message) {
        if (field.getEditText() != null) Keyboard.showSoftKeyboard(this, field.getEditText());
        error.setText(message);
        error.setVisibility(View.VISIBLE);
        background.setBackgroundResource(R.drawable.shape_edt_error);
    }

    private void save() {
        String password = value(binding.edtPass);
        String confirmation = value(binding.edtVerifyPass);
        if (password.isEmpty()) {
            showError(binding.edtPass, binding.viewInputPass, binding.tvErrorPass, getString(R.string.error_password_empty));
            return;
        }
        if (!password.equals(confirmation)) {
            int error = confirmation.isEmpty() ? R.string.error_verify_password_empty : R.string.error_verify_password;
            showError(binding.edtVerifyPass, binding.viewInputVerifyPass, binding.tvErrorVerifyPass, getString(error));
            return;
        }
        var request = repository.onChangePasswordForgot(getIntent().getStringExtra("account"),
                getIntent().getStringExtra("otp"), getIntent().getStringExtra("reset_token"), password);
        LifecycleRequests.subscribeUntilDestroy(request, this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                new UpdateInfoSuccessDialog(VerifyTypeEnum.FORGOT_PASS, () -> {
                    setResult(RESULT_OK, new Intent().putExtra("code", Defaults.FINISH_ACTIVITY));
                    finish();
                }).show(getSupportFragmentManager(), "UpdateInfoSuccessDialog");
            });
        });
    }

    private String value(FormField field) {
        String text = field.getText();
        return text == null ? "" : text;
    }
}
