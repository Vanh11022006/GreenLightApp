package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel;
import com.greenlightvietnam.greenlight.data.model.request.UpdateAvatarRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityAccountInformationBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.subscribeUntilDestroy;

public final class AccountInformationActivity extends BaseActivity<ActivityAccountInformationBinding> {
    private int sex = -1;
    private boolean editable;
    private String frontUrl = "";
    private String backUrl = "";

    public AccountInformationActivity() {
        super(ActivityAccountInformationBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Thông tin tài khoản");
        editable = getIntent().getBooleanExtra("isEditInfo", false);
        binding.viewTax.setVisibility(View.GONE);
        binding.viewCompany.setVisibility(View.GONE);
        if (editable) configureEditor();
        else {
            binding.btnFrontIdentity.setVisibility(View.GONE);
            binding.viewBtn.setVisibility(View.INVISIBLE);
            disable(binding.edtName);
        }
        binding.btnUpdateAvatar.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_AVATAR));
        binding.btnCancel.setOnClickListener(view -> finish());
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this);
        loadInfo();
    }

    private void configureEditor() {
        showFront(null, "");
        showBack(null, "");
        binding.btnCloseFrontIdentity.setOnClickListener(view -> showFront(null, ""));
        binding.btnCloseBackIdentity.setOnClickListener(view -> showBack(null, ""));
        binding.btnFrontIdentity.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_CITIZEN_FRONT));
        binding.btnBackIdentity.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_CITIZEN_BACK));
        binding.btnSave.setOnClickListener(view -> saveKyc());
    }

    private void chooseImage(int request) {
        ActivityActions.onGetFile(this, MimeType.ofImage(), 1, request);
    }

    private void saveKyc() {
        if (!validateInput()) return;
        KYCRequsetModel model = new KYCRequsetModel(text(binding.edtAddress), backUrl, frontUrl,
                text(binding.edtIdentity), text(binding.edtDateOfBirth), text(binding.edtEmail),
                text(binding.edtAddressOfIdentity), text(binding.edtName), text(binding.edtPhone), sex);
        subscribeUntilDestroy(repository.onUpdateKyc(model), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                AppDialogs.onDialogNotification(this, response.msg, DialogNotificationType.SUCCESS, this::finish);
            });
        });
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || (request != Defaults.RESULT_IMAGE_CITIZEN_FRONT
                && request != Defaults.RESULT_IMAGE_CITIZEN_BACK && request != Defaults.RESULT_IMAGE_AVATAR)) return;
        List<Uri> selected = Matisse.obtainResult(data);
        if (selected == null || selected.isEmpty() || selected.get(0) == null) return;
        Uri uri = selected.get(0);
        repository.onUploadFile(this, uri, false, upload -> {
            switch (request) {
                case Defaults.RESULT_IMAGE_CITIZEN_FRONT -> {
                    showFront(uri, upload.fileStoreURL);
                    AppDialogs.onDismissDialogLoadingNow();
                }
                case Defaults.RESULT_IMAGE_CITIZEN_BACK -> {
                    showBack(uri, upload.fileStoreURL);
                    AppDialogs.onDismissDialogLoadingNow();
                }
                case Defaults.RESULT_IMAGE_AVATAR -> {
                    ProfileUserModel.User user = AppLayerManager.getInstance().profileUser.user;
                    subscribeUntilDestroy(repository.onUpdateAvatar(new UpdateAvatarRequestModel(user.id,
                            upload.fileStoreURL)), this, LoadingType.NOT, observer -> {
                        observer.onCompleted(() -> {
                            user.avatar = upload.preview;
                            binding.imvAvatar.setImageURI(uri);
                            AppDialogs.onDismissDialogLoadingNow();
                        });
                    });
                }
                default -> { }
            }
        });
    }

    private void showFront(Uri uri, String url) {
        frontUrl = url;
        binding.btnFrontIdentity.setVisibility(uri == null ? View.VISIBLE : View.GONE);
        binding.viewImageFrontIdentity.setVisibility(uri == null ? View.GONE : View.VISIBLE);
        binding.imvFrontIdentity.setImageURI(uri);
    }

    private void showBack(Uri uri, String url) {
        backUrl = url;
        binding.btnBackIdentity.setVisibility(uri == null ? View.VISIBLE : View.GONE);
        binding.viewImageBackIdentity.setVisibility(uri == null ? View.GONE : View.VISIBLE);
        binding.imvBackIdentity.setImageURI(uri);
    }

    private boolean validateInput() {
        FormField[] inputs = {binding.edtName, binding.edtPhone, binding.edtEmail, binding.edtAddress,
                binding.edtIdentity, binding.edtDateOfBirth, binding.edtAddressOfIdentity};
        for (int index = 0; index < inputs.length; index++) {
            FormField input = inputs[index];
            if (!input.validate()) continue;
            Runnable focus = () -> {
                if (input.getEditText() != null) Keyboard.showSoftKeyboard(this, input.getEditText());
            };
            if (index < 3) binding.viewScroll.post(() -> {
                binding.viewScroll.fullScroll(View.FOCUS_UP);
                binding.viewScroll.scrollTo(0, 0);
                focus.run();
            });
            else focus.run();
            return false;
        }
        if (sex == -1) return invalid("Vui lòng chọn giới tính");
        if (frontUrl.isEmpty()) return invalid("Vui lòng cập nhật ảnh mặt trước CCCD/ CMND");
        if (backUrl.isEmpty()) return invalid("Vui lòng cập nhật ảnh mặt sau CCCD/ CMND");
        return true;
    }

    private boolean invalid(String message) {
        AppDialogs.onDialogNotification(this, message, DialogNotificationType.ERROR);
        return false;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventDismiss(String event) {
        if (Defaults.NOTIFY_VERIFY_INFO.equals(event) || Defaults.NOTIFY_UNVERIFY_INFO.equals(event)) loadInfo();
    }

    private void loadInfo() {
        subscribeUntilDestroy(repository.onGetKYC(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                ProfileUserModel.User profile = AppLayerManager.getInstance().profileUser.user;
                applyUser(result.info.status >= 0 ? result.info : profile, profile.avatar);
                if (result.info.status == 1 || !editable) {
                    binding.viewBtn.setVisibility(View.INVISIBLE);
                    disableFields();
                }
                AppLayerManager.getInstance().isChangeUpdateKYC = false;
            });
        });
    }

    private void applyUser(ProfileUserModel.User user, String defaultAvatar) {
        binding.edtName.setTextEdt(user.name);
        binding.edtPhone.setTextEdt(user.phone);
        binding.edtEmail.setTextEdt(user.email);
        binding.edtAddress.setTextEdt(user.address);
        binding.edtIdentity.setTextEdt(user.cccd);
        binding.edtAddressOfIdentity.setTextEdt(user.issueBy);
        if (hasText(user.birthday)) {
            binding.edtDateOfBirth.setTextEdt(DisplayFormats.convertDate(user.birthday,
                    DisplayFormats.DATE_FORMAT_TIME_ZONE, DisplayFormats.DATE_FORMAT));
        }
        if (hasText(user.citizenCard_back_url_preview)) {
            backUrl = user.citizenCard_back_url_origina;
            binding.btnBackIdentity.setVisibility(View.GONE);
            binding.viewImageBackIdentity.setVisibility(View.VISIBLE);
            ImageExt.setImage(this, binding.imvBackIdentity, user.citizenCard_back_url_preview, 0);
        } else showBack(null, "");
        if (hasText(user.citizenCard_front_url_preview)) {
            frontUrl = user.citizenCard_front_url_original;
            binding.btnFrontIdentity.setVisibility(View.GONE);
            binding.viewImageFrontIdentity.setVisibility(View.VISIBLE);
            ImageExt.setImage(this, binding.imvFrontIdentity, user.citizenCard_front_url_preview, 0);
        } else showFront(null, "");
        ImageExt.setImage(this, binding.imvAvatar, hasText(user.avatar) ? user.avatar : defaultAvatar, 0);
        sex = user.sex;
        String[] choices = {"Nam", "Nữ"};
        var spinner = binding.spinnerSex;
        if (sex >= 0 && sex < choices.length) spinner.setText(choices[sex]);
        spinner.setOnClickListener(view -> {
            android.widget.PopupMenu menu = new android.widget.PopupMenu(this, spinner);
            for (int i = 0; i < choices.length; i++) menu.getMenu().add(0, i, i, choices[i]);
            menu.setOnMenuItemClickListener(item -> {
                sex = item.getItemId();
                spinner.setText(choices[sex]);
                return true;
            });
            menu.show();
        });
    }

    private void disableFields() {
        binding.btnCloseFrontIdentity.setVisibility(View.GONE);
        binding.btnCloseBackIdentity.setVisibility(View.GONE);
        for (FormField input : new FormField[]{binding.edtName, binding.edtPhone, binding.edtCompanyName,
                binding.edtTaxCode, binding.edtDateOfBirth, binding.edtEmail, binding.edtAddress,
                binding.edtIdentity, binding.edtAddressOfIdentity}) {
            disable(input);
        }
    }

    private static void disable(FormField input) {
        if (input.getEditText() != null) input.getEditText().setEnabled(false);
        if (input.getImvLeft() != null) {
            input.getImvLeft().setImageResource(0);
            input.getImvLeft().setEnabled(false);
        }
    }

    private static String text(FormField input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
