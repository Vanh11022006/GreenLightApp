package com.greenlightvietnam.greenlight.ui.login;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.text.HtmlCompat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityLoginBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.ui.main.MainActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;

public final class LoginActivity extends BaseActivity<ActivityLoginBinding> {
    private static final String POLICY_ID = "64dc8d20e2d69d8201af4c3a";
    private static final String PREFILLED_ACCOUNT = "prefilled_account";

    public LoginActivity() {
        super(ActivityLoginBinding::inflate);
    }

    public static void afterPasswordChange(Activity activity) {
        var user = AppLayerManager.getInstance().profileUser.user;
        String account = user == null ? "" : value(user.phone_number).trim();
        if (account.isEmpty() && user != null) {
            String id = value(user.id).trim();
            if (id.matches("[0-9]{10}")) account = id;
        }
        if (account.isEmpty()) {
            account = SharePreferencesManager.getInstance().getValue(SPKeyEnum.ACCOUNT, "");
        }
        Toast.makeText(activity, "Đã đổi mật khẩu. Vui lòng đăng nhập lại bằng mật khẩu mới.",
                Toast.LENGTH_LONG).show();
        openAfterEndingSession(activity, account);
    }

    static void openAfterEndingSession(Activity activity, String account) {
        SharePreferencesManager.getInstance().clearLoginSession();
        AppLayerManager.getInstance().profileUser = new ProfileUserModel();
        Intent login = new Intent(activity, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra(PREFILLED_ACCOUNT, account);
        activity.startActivity(login);
    }

    @Override
    public void onCreate() {
        isAutoCheckHiderKeyboard = false;
        ActivityActions.setTransparentActivity(this);
        binding.tvPolicy.setText(HtmlCompat.fromHtml(
                "<font color=#1E293B> Bằng việc chọn tiếp tục, bạn đã đồng ý với </font>"
                        + "<font color=#3DAB25><u><i>Điều khoản & Chính sách</i></u></font>"
                        + "<font color=#1E293B> của Greenlight Việt Nam</font>", HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.tvRegister.setText(HtmlCompat.fromHtml(
                "<font color=#64748B>Bạn chưa có tài khoản? </font><font color=#3DAB25><b>Đăng ký</b></font>",
                HtmlCompat.FROM_HTML_MODE_LEGACY));
        String account = getIntent().getStringExtra(PREFILLED_ACCOUNT);
        binding.edtAccount.setTextEdt(account == null
                ? SharePreferencesManager.getInstance().getValue(SPKeyEnum.ACCOUNT, "") : account);
        watchInput(binding.edtAccount.getEditText(), binding.viewInputPhone);
        watchInput(binding.edtPass.getEditText(), binding.viewInputPass);

        binding.tvErrorAccount.setVisibility(View.GONE);
        binding.tvErrorPass.setVisibility(View.GONE);
        binding.btnLogin.setEnabled(false);
        binding.btnLogin.setOnClickListener(view -> logIn());
        binding.btnForgotPass.setOnClickListener(view -> open(ForgotPassActivity.class));
        binding.tvRegister.setOnClickListener(view -> open(PersonRegisteredActivity.class));
        binding.tvPolicy.setOnClickListener(view -> startActivity(new Intent(this, PolicyTermsActivity.class)
                .putExtra("id", POLICY_ID)));
        binding.parent.setOnClickListener(view -> Keyboard.hideSoftKeyboard(this));
        binding.tvVersionName.setText("Version: " + versionName());
    }

    private void watchInput(EditText field, View background) {
        if (field == null) return;
        field.setOnFocusChangeListener((view, focused) -> background.setBackgroundResource(
                focused ? R.drawable.shape_edt_focus : R.drawable.shape_edt));
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void afterTextChanged(Editable text) { }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                binding.tvErrorAccount.setVisibility(View.GONE);
                binding.tvErrorPass.setVisibility(View.GONE);
                boolean ready = !value(binding.edtAccount.getText()).isEmpty() && !value(binding.edtPass.getText()).isEmpty();
                binding.btnLogin.setEnabled(ready);
                binding.btnLogin.setBackgroundResource(ready ? R.color.colorPrimary : R.color.backgroundBtnDisable);
            }
        });
    }

    private void logIn() {
        String account = value(binding.edtAccount.getText());
        String password = value(binding.edtPass.getText());
        AppLayerManager.getInstance().getTokenFirebase(firebaseToken ->
                LifecycleRequests.subscribeUntilDestroyNotCheckError(
                        repository.onLoginAccount(firebaseToken, account, password), this,
                        LoadingType.SHOW_SHADOW, observer -> {
                            observer.onNext(profile -> {
                                openHome(profile, account);
                            });
                            observer.onError((message, code, type) -> {
                                showLoginError(code, message);
                            });
                        }));
    }

    private void openHome(ProfileUserModel profile, String account) {
        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
        preferences.setValue(SPKeyEnum.TOKEN, profile.access_token);
        preferences.setValue(SPKeyEnum.REFRESH_TOKEN, profile.refresh_token);
        preferences.setValue(SPKeyEnum.ACCOUNT, account);
        AppLayerManager.getInstance().profileUser = profile;
        open(MainActivity.class);
        Keyboard.hideSoftKeyboard(this);
        finish();
    }

    private void showLoginError(String code, String message) {
        if (Defaults.VALIDATE_INPUT_PHONE.equals(code) || Defaults.VALIDATE_INPUT_EMAIL.equals(code)) {
            showFieldError(binding.edtAccount.getEditText(), binding.tvErrorAccount, binding.viewInputPhone,
                    "Số điện thoại chưa được đăng ký");
        } else if (Defaults.VALIDATE_INPUT_PASSWORD.equals(code)) {
            showFieldError(binding.edtPass.getEditText(), binding.tvErrorPass, binding.viewInputPass, message);
        } else {
            AppDialogs.onDialogNotification(this, message, DialogNotificationType.ERROR, null);
        }
    }

    private void showFieldError(EditText field, TextView label, View background, String message) {
        if (field != null) Keyboard.showSoftKeyboard(this, field);
        label.setText(message);
        label.setVisibility(View.VISIBLE);
        background.setBackgroundResource(R.drawable.shape_edt_error);
    }

    private void open(Class<? extends Activity> activity) {
        startActivity(new Intent(this, activity));
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) {
            return "";
        }
    }

    private static String value(CharSequence text) {
        return text == null ? "" : text.toString();
    }
}
