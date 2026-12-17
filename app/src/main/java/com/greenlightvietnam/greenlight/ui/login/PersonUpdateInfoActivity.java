package com.greenlightvietnam.greenlight.ui.login;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.CountDownTimer;
import android.text.InputType;
import android.view.View;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.text.HtmlCompat;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityPersonUpdateInfoBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.ui.login.login_enum.PersonTypeEnum;
import com.greenlightvietnam.greenlight.ui.main.MainActivity;
import com.greenlightvietnam.greenlight.ui.qrcode.ScanQrCodeActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.AppPermissions;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.subscribeUntilDestroy;

public final class PersonUpdateInfoActivity extends BaseActivity<ActivityPersonUpdateInfoBinding> {
    private PersonTypeEnum personType;
    private CountDownTimer otpTimer;
    private String businessCertificate = "";
    private final ActivityResultLauncher<Intent> scanReferral = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String code = result.getData().getStringExtra(ScanQrCodeActivity.EXTRA_REFERRAL_CODE);
                    if (code != null) binding.edtCodeUser.setTextEdt(code);
                }
            });
    private final ActivityResultLauncher<String> pickCertificate = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) showCertificate(uri);
            });

    public PersonUpdateInfoActivity() {
        super(ActivityPersonUpdateInfoBinding::inflate);
    }

    @Override
    public void onCreate() {
        isAutoCheckHiderKeyboard = false;
        personType = (PersonTypeEnum) getIntent().getSerializableExtra("personTypeEnum");
        if (personType == null) personType = PersonTypeEnum.EMPTY;
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.include.tvCategory.setText(R.string.register);
        binding.btnSCranQr.setOnClickListener(view ->
                AppPermissions.runWhenGranted(this,
                        () -> scanReferral.launch(new Intent(this, ScanQrCodeActivity.class)),
                        Manifest.permission.CAMERA));
        binding.tvPolicy.setText(HtmlCompat.fromHtml(
                "<font color=#1E293B>Bằng việc đăng ký, Quý khách đã đồng ý với mọi</font><font color=#3DAB25><u><i>Điều khoản & Chính sách</i></u></font><font color=#1E293B> của Greenlight Việt Nam</font>",
                HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.tvPolicy.setOnClickListener(view -> startActivity(new Intent(this, PolicyTermsActivity.class)));
        binding.edtName.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        binding.viewPaint.setOnClickListener(view -> Keyboard.hideSoftKeyboard(this));
        binding.btnFrontIdentityClose.setOnClickListener(view -> showCertificate(null));
        binding.viewCertificationEnterpriseEmpty.setOnClickListener(view -> pickCertificate.launch("image/*"));
        binding.edtEmail.setVisibility(BuildConfig.SHARED_SERVER ? View.VISIBLE : View.GONE);
        if (BuildConfig.SHARED_SERVER) binding.btnRegisterInfo.setText("Gửi mã xác minh");
        if (personType == PersonTypeEnum.PERSONAL) {
            binding.viewTax.setVisibility(View.GONE);
            binding.viewNameCompany.setVisibility(View.GONE);
            binding.viewCertificationEnterprise.setVisibility(View.GONE);
        }
        FormField[] fields = {binding.edtName, binding.edtCompanyName, binding.edtTaxCode, binding.edtEmail,
                binding.edtAccount, binding.edtPass, binding.edtPass2};
        for (FormField input : fields) {
            TextInputListeners.afterTextChanged(input, ignored -> {
                if (input.getEditText() != null) input.getEditText().setBackgroundResource(R.drawable.shape_edt);
                input.reset();
                updateRegisterButton();
            });
        }
        binding.btnRegisterInfo.setOnClickListener(view -> {
            if (validateInfo()) requestOtp();
        });
        updateRegisterButton();
        binding.getRoot().postDelayed(this::readClipboardCode, 100);
    }

    private void readClipboardCode() {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0 || !text(binding.edtCodeUser).isEmpty()) return;
        CharSequence value = clip.getItemAt(0).getText();
        if (value != null && value.length() == 6) binding.edtCodeUser.setTextEdt(value.toString());
    }

    private void showCertificate(Uri uri) {
        businessCertificate = uri == null ? "" : uri.toString();
        binding.viewCertificationEnterpriseEmpty.setVisibility(uri == null ? View.VISIBLE : View.GONE);
        binding.viewImageCertificationEnterprise.setVisibility(uri == null ? View.GONE : View.VISIBLE);
        binding.imvCertificationEnterprise.setImageURI(uri);
        updateRegisterButton();
    }

    private void showOtp() {
        binding.viewInfo.setVisibility(View.GONE);
        binding.viewOtp.setVisibility(View.VISIBLE);
        binding.tvErrorOtp.setVisibility(View.GONE);
        binding.viewStep1.setText("");
        binding.viewStep1.setBackgroundResource(R.drawable.ic_done);
        binding.viewStep2.setElevation(0);
        binding.viewStep2.setBackgroundResource(R.color.backgroundStepRegistered);
        binding.viewStep2.setTextColor(getColor(android.R.color.white));
        binding.btnVerify.setEnabled(false);
        if (BuildConfig.SHARED_SERVER) {
            String email = text(binding.edtEmail);
            int at = email.indexOf('@');
            binding.tvNotifyOtpSendInfo.setText(at > 0
                    ? "Mã xác minh đã được gửi tới " + email.substring(0, 1) + "•••" + email.substring(at)
                    : "Mã xác minh đã được gửi tới email đăng ký.");
        } else binding.tvNotifyOtpSendInfo.setText(HtmlCompat.fromHtml(
                "Số điện thoại: " + OTPActivity.maskedOtpPhone(text(binding.edtAccount))
                        + "<br>Mã OTP mô phỏng <font color=#3DAB25><b>" + DemoStore.OTP + "</b></font>",
                HtmlCompat.FROM_HTML_MODE_LEGACY));
        TextView[] slots = {binding.placeholder1, binding.placeholder2, binding.placeholder3,
                binding.placeholder4, binding.placeholder5, binding.placeholder6};
        binding.edtOTP.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(android.text.Editable value) {
            for (int index = 0; index < slots.length; index++) {
                slots[index].setVisibility(index < value.length() ? View.INVISIBLE : View.VISIBLE);
            }
            boolean ready = value.length() == 6;
            binding.btnVerify.setEnabled(ready);
            binding.btnVerify.setBackgroundResource(ready ? R.color.colorPrimary : R.color.backgroundBtnDisable);
                binding.tvErrorOtp.setVisibility(View.GONE);
            }
        });
        startOtpTimer();
        binding.btnRefreshOtp.setOnClickListener(view -> requestOtp());
        binding.btnVerify.setOnClickListener(view -> verifyOtp());
    }

    private void requestOtp() {
        AppLayerManager.getInstance().getTokenFirebase(firebaseToken -> subscribeUntilDestroy(
                repository.onRegistryAccount(text(binding.edtName), text(binding.edtPass),
                        text(binding.edtAccount), personType == PersonTypeEnum.BUSINESS,
                        text(binding.edtCompanyName), text(binding.edtTaxCode), text(binding.edtCodeUser),
                        firebaseToken, businessCertificate, text(binding.edtEmail)), this, LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        if (binding.viewOtp.getVisibility() == View.VISIBLE) startOtpTimer();
                        else showOtp();
                    });
                    observer.onError((message, code, type) -> {
                        if (Defaults.VALIDATE_INPUT_PHONE.equals(code)) showError(binding.edtAccount, message);
                        else if (Defaults.VALIDATE_INPUT_PASSWORD.equals(code)) showError(binding.edtPass, message);
                        else if (Defaults.VALIDATE_INPUT_EMAIL.equals(code)) showError(binding.edtCodeUser, message);
                        else AppDialogs.onDialogNotification(this, message, DialogNotificationType.ERROR);
                    });
                }));
    }

    private void verifyOtp() {
        subscribeUntilDestroy(repository.onVerifyOtp(text(binding.edtAccount), binding.edtOTP.getText().toString()),
                this, LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
                        preferences.setValue(SPKeyEnum.TOKEN, response.access_token);
                        preferences.setValue(SPKeyEnum.REFRESH_TOKEN, response.refresh_token);
                        preferences.setValue(SPKeyEnum.ACCOUNT, response.user.phone_number);
                        AppLayerManager.getInstance().profileUser = response;
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    });
                });
    }

    private void startOtpTimer() {
        if (otpTimer != null) otpTimer.cancel();
        binding.btnRefreshOtp.setEnabled(false);
        otpTimer = new CountDownTimer(300_000L, 1000L) {
            @Override public void onTick(long remaining) {
                OTPActivity.showOtpTimer(binding.btnRefreshOtp, remaining);
            }
            @Override public void onFinish() {
                binding.btnRefreshOtp.setEnabled(true);
                binding.btnRefreshOtp.setText("Gửi lại mã");
            }
        }.start();
    }

    private void updateRegisterButton() {
        boolean ready = !text(binding.edtName).isEmpty() && !text(binding.edtAccount).isEmpty()
                && !text(binding.edtPass).isEmpty() && !text(binding.edtPass2).isEmpty();
        if (BuildConfig.SHARED_SERVER) ready &= !text(binding.edtEmail).isBlank();
        if (personType == PersonTypeEnum.BUSINESS) {
            ready &= !text(binding.edtCompanyName).isEmpty() && !text(binding.edtTaxCode).isEmpty()
                    && !businessCertificate.isEmpty();
        }
        binding.btnRegisterInfo.setEnabled(ready);
        binding.btnRegisterInfo.setBackgroundResource(ready ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private boolean validateInfo() {
        if (binding.edtName.validate()) return invalid(binding.edtName, R.string.error_input_full_name);
        if (text(binding.edtName).length() < 4) return invalid(binding.edtName, R.string.error_limit_input_full_name);
        if (personType == PersonTypeEnum.BUSINESS && text(binding.edtCompanyName).length() < 10) {
            return invalid(binding.edtCompanyName, R.string.error_input_company_name);
        }
        if (binding.edtAccount.validate()) return invalid(binding.edtAccount, R.string.error_input_phone_empty);
        if (BuildConfig.SHARED_SERVER) {
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(text(binding.edtEmail)).matches()) {
                showError(binding.edtEmail, "Email không hợp lệ.");
                return false;
            }
            if (text(binding.edtPass).length() < 12) {
                showError(binding.edtPass, "Mật khẩu phải có ít nhất 12 ký tự.");
                return false;
            }
        }
        int taxLength = text(binding.edtTaxCode).length();
        if (personType == PersonTypeEnum.BUSINESS && (taxLength < 10 || taxLength > 13)) {
            return invalid(binding.edtTaxCode, R.string.error_input_tax_empty);
        }
        if (binding.edtPass.validate()) return invalid(binding.edtPass, R.string.error_password_empty);
        if (text(binding.edtPass).length() < 6) return invalid(binding.edtPass, R.string.error_password_length);
        if (!text(binding.edtPass).equals(text(binding.edtPass2))) {
            return invalid(binding.edtPass2, R.string.error_input_verify_pass);
        }
        return true;
    }

    private boolean invalid(FormField input, int message) {
        showError(input, getString(message));
        return false;
    }

    private void showError(FormField input, String message) {
        if (input.getEditText() != null) {
            input.getEditText().setBackgroundResource(R.drawable.shape_edt_error);
            Keyboard.showSoftKeyboard(this, input.getEditText());
        }
        if (input.getTvError() != null) {
            input.getTvError().setText(message);
            input.getTvError().setVisibility(View.VISIBLE);
        }
        int offset = input.getId() == R.id.edtTaxCode ? input.getHeight() + 150 : 0;
        binding.viewInfo.scrollTo(0, input.getTop() + offset);
    }

    private static String text(FormField input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    @Override
    public void onDestroy() {
        if (otpTimer != null) otpTimer.cancel();
        super.onDestroy();
    }
}
