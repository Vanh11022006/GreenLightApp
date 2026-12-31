package com.greenlightvietnam.greenlight.ui.profile;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel;
import com.greenlightvietnam.greenlight.data.model.request.UpdateAvatarRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.ErrorType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityAccountInformationBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.utils.ext.AppPermissions;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.subscribeUntilDestroy;

public final class AccountInformationActivity extends BaseActivity<ActivityAccountInformationBinding> {
    public static final String REVIEW_PHONE = "review_kyc_phone";
    private String reviewPhone;
    private int sex = -1;
    private boolean editable;
    private boolean sendingKyc;
    private String frontUrl = "";
    private String backUrl = "";
    private final CompositeDisposable photos = new CompositeDisposable();
    private File pendingCamera;

    public AccountInformationActivity() {
        super(ActivityAccountInformationBinding::inflate);
    }

    @Override
    public void onCreate() {
        reviewPhone = getIntent().getStringExtra(REVIEW_PHONE);
        initViewTopBar(reviewPhone == null ? "Thông tin tài khoản" : "Hồ sơ chờ duyệt KYC");
        if (savedInstanceState != null) {
            String capture = savedInstanceState.getString("kyc_camera_file");
            if (capture != null) pendingCamera = new File(cameraDirectory(), capture);
        }
        editable = reviewPhone == null && getIntent().getBooleanExtra("isEditInfo", false);
        binding.viewTax.setVisibility(View.GONE);
        binding.viewCompany.setVisibility(View.GONE);
        disable(binding.edtPhone);
        if (editable) configureEditor();
        else {
            binding.btnFrontIdentity.setVisibility(View.GONE);
            binding.viewBtn.setVisibility(View.INVISIBLE);
            disable(binding.edtName);
        }
        binding.btnUpdateAvatar.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_AVATAR));
        if (reviewPhone != null) binding.btnUpdateAvatar.setVisibility(View.GONE);
        binding.btnCancel.setOnClickListener(view -> finish());
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this);
        loadInfo();
    }

    private void configureEditor() {
        showFront("");
        showBack("");
        binding.btnCloseFrontIdentity.setOnClickListener(view -> showFront(""));
        binding.btnCloseBackIdentity.setOnClickListener(view -> showBack(""));
        binding.btnFrontIdentity.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_CITIZEN_FRONT));
        binding.btnBackIdentity.setOnClickListener(view -> chooseImage(Defaults.RESULT_IMAGE_CITIZEN_BACK));
        binding.btnSave.setOnClickListener(view -> saveKyc());
    }

    private void chooseImage(int request) {
        if (request == Defaults.RESULT_IMAGE_AVATAR) {
            ActivityActions.onGetFile(this, MimeType.ofImage(), 1, request);
            return;
        }
        new AlertDialog.Builder(this).setTitle("Ảnh giấy tờ")
                .setItems(new String[]{"Chọn ảnh", "Chụp ảnh"}, (dialog, option) -> {
                    if (option == 0) {
                        try {
                            startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT)
                                    .setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), request);
                        } catch (ActivityNotFoundException error) {
                            invalid("Thiết bị chưa có ứng dụng chọn ảnh.");
                        }
                    } else {
                        AppPermissions.runWhenGranted(this, () -> takePhoto(request), Manifest.permission.CAMERA);
                    }
                }).show();
    }

    private File cameraDirectory() {
        return new File(getCacheDir(), "kyc-camera");
    }

    private void takePhoto(int request) {
        File directory = cameraDirectory();
        try {
            if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Không tạo được thư mục ảnh.");
            pendingCamera = File.createTempFile("capture-", ".jpg", directory);
            Uri output = FileProvider.getUriForFile(this, getPackageName() + ".provider", pendingCamera);
            startActivityForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    .putExtra(MediaStore.EXTRA_OUTPUT, output)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION), request);
        } catch (IOException | RuntimeException error) {
            if (pendingCamera != null) pendingCamera.delete();
            pendingCamera = null;
            invalid("Không mở được camera.");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        if (pendingCamera != null) state.putString("kyc_camera_file", pendingCamera.getName());
        super.onSaveInstanceState(state);
    }

    private void saveKyc() {
        if (sendingKyc || !validateInput()) return;
        sendingKyc = true;
        binding.btnSave.setEnabled(false);
        KYCRequsetModel model = new KYCRequsetModel(text(binding.edtAddress), backUrl, frontUrl,
                text(binding.edtIdentity), text(binding.edtDateOfBirth), text(binding.edtEmail),
                text(binding.edtAddressOfIdentity), text(binding.edtName), text(binding.edtPhone), sex);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.submitKyc(model), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                AppDialogs.onDialogNotification(this, "Đã gửi hồ sơ xác minh.", DialogNotificationType.SUCCESS, this::finish);
            });
            observer.onError((message, code, type) -> {
                if (type == ErrorType.NETWORK_ERROR) checkSubmissionStatus(message);
                else showSubmissionError(message);
            });
        });
    }

    private void checkSubmissionStatus(String error) {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onGetKYC(), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (response.info != null && response.info.status >= 0 && response.info.status <= 1) {
                    String message = response.info.status == 0
                            ? "Máy chủ đã nhận hồ sơ. Hồ sơ đang chờ Admin duyệt."
                            : "Hồ sơ KYC đã được duyệt.";
                    AppDialogs.onDialogNotification(this, message, DialogNotificationType.SUCCESS, this::finish);
                } else {
                    showSubmissionError(error);
                }
            });
            observer.onError((message, code, type) -> showSubmissionError(error));
        });
    }

    private void showSubmissionError(String message) {
        sendingKyc = false;
        binding.btnSave.setEnabled(true);
        invalid(message.isBlank() ? "Chưa gửi được hồ sơ KYC. Vui lòng thử lại." : message);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == Defaults.RESULT_IMAGE_CITIZEN_FRONT || request == Defaults.RESULT_IMAGE_CITIZEN_BACK) {
            File capture = pendingCamera;
            pendingCamera = null;
            if (result != RESULT_OK) {
                if (capture != null) capture.delete();
                return;
            }
            Uri uri = capture != null ? Uri.fromFile(capture) : data == null ? null : data.getData();
            if (uri == null) return;
            photos.add(Single.fromCallable(() -> {
                        try {
                            return encodePhoto(uri);
                        } finally {
                            if (capture != null) capture.delete();
                        }
                    }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                    .subscribe(photo -> {
                        if (request == Defaults.RESULT_IMAGE_CITIZEN_FRONT) showFront(photo);
                        else showBack(photo);
                    }, error -> invalid("Không đọc được ảnh giấy tờ hoặc ảnh quá lớn.")));
            return;
        }
        if (request != Defaults.RESULT_IMAGE_AVATAR || result != RESULT_OK || data == null) return;
        List<Uri> selected = Matisse.obtainResult(data);
        if (selected == null || selected.isEmpty() || selected.get(0) == null) return;
        Uri uri = selected.get(0);
        repository.onUploadFile(this, uri, false, upload -> {
            switch (request) {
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

    private String encodePhoto(Uri uri) throws IOException {
        ImageDecoder.Source input = "file".equals(uri.getScheme())
                ? ImageDecoder.createSource(new File(uri.getPath()))
                : ImageDecoder.createSource(getContentResolver(), uri);
        Bitmap bitmap = ImageDecoder.decodeBitmap(input,
                (decoder, info, source) -> {
                    int width = info.getSize().getWidth();
                    int height = info.getSize().getHeight();
                    int longest = Math.max(width, height);
                    if (longest > 1100) {
                        decoder.setTargetSize(Math.max(1, width * 1100 / longest),
                                Math.max(1, height * 1100 / longest));
                    }
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                });
        try {
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            for (int quality : new int[]{85, 70, 55, 40}) {
                jpeg.reset();
                if (bitmap.compress(Bitmap.CompressFormat.JPEG, quality, jpeg) && jpeg.size() <= 220_000) {
                    return "data:image/jpeg;base64," + Base64.encodeToString(jpeg.toByteArray(), Base64.NO_WRAP);
                }
            }
            throw new IOException("Ảnh quá lớn.");
        } finally {
            bitmap.recycle();
        }
    }

    private void showFront(String url) {
        frontUrl = url;
        showPhoto(url, binding.btnFrontIdentity, binding.viewImageFrontIdentity, binding.imvFrontIdentity);
    }

    private void showBack(String url) {
        backUrl = url;
        showPhoto(url, binding.btnBackIdentity, binding.viewImageBackIdentity, binding.imvBackIdentity);
    }

    private void showPhoto(String url, View choose, View preview, ImageView image) {
        boolean present = !url.isEmpty();
        choose.setVisibility(!present && editable ? View.VISIBLE : View.GONE);
        preview.setVisibility(present ? View.VISIBLE : View.GONE);
        var glide = Glide.with(image);
        if (present) glide.load(url).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(image);
        else glide.clear(image);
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
        if (!text(binding.edtIdentity).matches("[0-9]{9}|[0-9]{12}")) return invalid("Số CCCD/CMND không hợp lệ.");
        try {
            var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            if (java.time.LocalDate.parse(text(binding.edtDateOfBirth), format).isAfter(java.time.LocalDate.now())) {
                return invalid("Ngày sinh không hợp lệ.");
            }
        } catch (java.time.format.DateTimeParseException error) {
            return invalid("Ngày sinh phải theo định dạng dd/MM/yyyy.");
        }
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
        var request = reviewPhone == null ? repository.getKycDetails(true) : repository.reviewKyc(reviewPhone);
        subscribeUntilDestroy(request, this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                ProfileUserModel.User profile = AppLayerManager.getInstance().profileUser.user;
                if (result.info.status == 1) editable = false;
                applyUser(result.info, profile.avatar);
                if (result.info.status == 1 || !editable) {
                    binding.viewBtn.setVisibility(View.INVISIBLE);
                    disableFields();
                }
                if (reviewPhone != null && result.info.has_kyc_application) {
                    binding.viewBtn.setVisibility(View.VISIBLE);
                    binding.btnSave.setText("Duyệt KYC");
                    binding.btnSave.setOnClickListener(view -> confirmApproval());
                }
                AppLayerManager.getInstance().isChangeUpdateKYC = false;
            });
        });
    }

    private void confirmApproval() {
        new AlertDialog.Builder(this).setTitle("Duyệt hồ sơ KYC")
                .setMessage("Xác nhận bạn đã đối chiếu hồ sơ giấy tờ của người dùng.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Duyệt", (dialog, button) ->
                        subscribeUntilDestroy(repository.approveReviewedKyc(reviewPhone), this, LoadingType.SHOW_SHADOW,
                                observer -> observer.onNext(result -> {
                                    setResult(RESULT_OK);
                                    finish();
                                }))).show();
    }

    private void applyUser(ProfileUserModel.User user, String defaultAvatar) {
        binding.edtName.setTextEdt(user.name);
        binding.edtPhone.setTextEdt(user.phone);
        binding.edtEmail.setTextEdt(user.email);
        binding.edtAddress.setTextEdt(user.address);
        binding.edtIdentity.setTextEdt(user.cccd);
        binding.edtAddressOfIdentity.setTextEdt(user.issueBy);
        binding.edtDateOfBirth.setTextEdt(user.birthday);
        showBack(hasText(user.citizenCard_back_url_origina) ? user.citizenCard_back_url_origina : "");
        showFront(hasText(user.citizenCard_front_url_original) ? user.citizenCard_front_url_original : "");
        ImageExt.setImage(this, binding.imvAvatar, hasText(user.avatar) ? user.avatar : defaultAvatar, 0);
        sex = user.has_kyc_application ? user.sex : -1;
        String[] choices = {"Nam", "Nữ"};
        var spinner = binding.spinnerSex;
        if (sex >= 0 && sex < choices.length) spinner.setText(choices[sex]);
        if (editable) spinner.setOnClickListener(view -> {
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
        binding.btnFrontIdentity.setVisibility(View.GONE);
        binding.btnBackIdentity.setVisibility(View.GONE);
        binding.spinnerSex.setOnClickListener(null);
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
        photos.dispose();
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
