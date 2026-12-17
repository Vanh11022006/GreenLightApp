package com.greenlightvietnam.greenlight.ui.profile;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.DialogSupportBinding;
import com.greenlightvietnam.greenlight.databinding.FragmentProfileBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;
import com.greenlightvietnam.greenlight.ui.demo.AdminActivity;
import com.greenlightvietnam.greenlight.ui.demo.EditProfileActivity;
import com.greenlightvietnam.greenlight.ui.give_a_gift.MyGiftsActivity;
import com.greenlightvietnam.greenlight.ui.home.spread.SpreadPartnerActivity;
import com.greenlightvietnam.greenlight.ui.login.LogoutConfirmation;
import com.greenlightvietnam.greenlight.ui.login.PolicyTermsActivity;
import com.greenlightvietnam.greenlight.ui.profile.bank.BankLinkActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.AppPermissions;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import java.util.Objects;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public final class ProfileFragment extends BaseFragment<FragmentProfileBinding> {
    private String phone = "";
    private final ActivityResultLauncher<Intent> contracts = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data != null && data.getIntExtra("code", 0) == Defaults.CONTRACT_ACTIVITY_OPEN_KYC) {
                    startActivity(new Intent(requireContext(), AccountInformationActivity.class).putExtra("isEditInfo", true));
                }
            });

    public ProfileFragment() {
        super(FragmentProfileBinding::inflate);
    }

    @Override
    public void onCreate() {
        EventBus.getDefault().register(this);
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        binding.btnChangePass.setOnClickListener(button -> open(ChangePassActivity.class));
        binding.btnInfo.setOnClickListener(button -> open(EditProfileActivity.class));
        binding.btnAdminCatalog.setOnClickListener(button -> open(AdminActivity.class));
        binding.btnAdminRegistrations.setOnClickListener(button ->
                startActivity(new Intent(requireContext(), AdminActivity.class).putExtra("registrations", true)));
        binding.btnVerifyAccount.setOnClickListener(button -> open(KycStatusActivity.class));
        binding.btnContact.setOnClickListener(button -> open(ContactActivity.class));
        binding.btnSupport.setOnClickListener(button -> showSupport());
        binding.btnMyForest.setOnClickListener(button -> open(MyForestActivity.class));
        binding.btnContract.setOnClickListener(button -> contracts.launch(new Intent(requireContext(), ContractActivity.class)));
        binding.btnPolicyAndTerms.setOnClickListener(button -> open(PolicyTermsActivity.class));
        binding.btnPartnerList.setOnClickListener(button ->
                startActivity(new Intent(requireContext(), SpreadPartnerActivity.class).putExtra("userItem", "")));
        binding.btnCollaborators.setOnClickListener(button -> open(CollaboratorsActivity.class));
        binding.btnInvestmentHistory.setOnClickListener(button -> open(InvestmentHistoryActivity.class));
        binding.btnAccountBank.setOnClickListener(button -> ApprovedKyc.require((AppCompatActivity) requireActivity(),
                repository, () -> open(BankLinkActivity.class)));
        binding.btnCertificate.setOnClickListener(button -> open(DigitalCertificateListActivity.class));
        binding.btnMyGifts.setOnClickListener(button -> open(MyGiftsActivity.class));
        if (BuildConfig.SHARED_SERVER) {
            binding.btnVerifyEmail.setVisibility(View.VISIBLE);
            binding.btnVerifyEmail.setOnClickListener(button -> open(EmailVerificationActivity.class));
            binding.btnAccountBank.setVisibility(View.GONE);
            binding.btnMyGifts.setVisibility(View.GONE);
        }
        binding.btnLogout.setOnClickListener(button -> LogoutConfirmation.show(requireActivity()));
        LifecycleRequests.subscribeUntilDestroy(repository.onContact(), requireContext(), LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (response.data != null && response.data.phone != null) {
                    phone = response.data.phone.split("-", 2)[0];
                }
            });
        });
        if (!AppLayerManager.getInstance().isChangeUpdateKYC) refreshProfile();
    }

    private void open(Class<? extends Activity> screen) {
        startActivity(new Intent(requireContext(), screen));
    }

    @Override
    public void onResume() {
        super.onResume();
        showProfile();
        updateStats();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && getView() != null) updateStats();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventDismiss(String event) {
        if (getView() == null) return;
        if (Defaults.NOTIFY_VERIFY_INFO.equals(event) || Defaults.NOTIFY_UNVERIFY_INFO.equals(event)) refreshProfile();
        if (Defaults.NOTIFY_CONTRACT.equals(event) || Defaults.NOTIFY_CONTRACT_GIFT.equals(event)) updateStats();
    }

    private void updateStats() {
        LifecycleRequests.subscribeUntilDestroy(repository.onGetCO2(), requireContext(), LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (getView() != null) {
                    binding.tvNumberEmissions.setText(response.co2 + " tấn");
                    binding.tvNumberTree.setText(String.valueOf(response.count_tree));
                    binding.tvNumberProject.setText(String.valueOf(response.count_project));
                    binding.tvCertify.setText(String.valueOf(response.count_cer));
                }
            });
        });
    }

    private void refreshProfile() {
        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
        String token = preferences.getValue(SPKeyEnum.TOKEN);
        if (token == null || token.trim().isEmpty()) return;
        LifecycleRequests.subscribeUntilDestroy(repository.onCheckToken(), requireContext(), LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(profile -> {
                if (Objects.equals(preferences.getValue(SPKeyEnum.TOKEN), token)) {
                    preferences.setValue(SPKeyEnum.REFRESH_TOKEN, profile.refresh_token);
                    preferences.setValue(SPKeyEnum.TOKEN, profile.access_token);
                    AppLayerManager.getInstance().profileUser = profile;
                    if (getView() != null) showProfile();
                }
            });
        });
    }

    private void showProfile() {
        AppLayerManager state = AppLayerManager.getInstance();
        ProfileUserModel.User user = state.profileUser.user;
        int admin = "admin".equals(user.account_role) ? View.VISIBLE : View.GONE;
        binding.btnAdminCatalog.setVisibility(admin);
        binding.btnAdminRegistrations.setVisibility(admin);
        binding.tvUserName.setText(user.name);
        binding.tvRegency.setText(switch (String.valueOf(user.job_title)) {
            case "ndt" -> "Nhà tài trợ";
            case "ctv" -> "Cộng tác viên";
            case "tn" -> "Trưởng nhóm";
            case "tp" -> "Trưởng phòng";
            case "gd" -> "Giám đốc";
            default -> "";
        });
        boolean verified = user.isVerify != -1 && user.isVerify != 0 && user.isVerify != 2;
        binding.tvStatusVerify.setText(switch (user.isVerify) {
            case -1 -> "Chưa xác minh";
            case 0 -> "Đang chờ duyệt";
            case 2 -> "Từ chối";
            default -> "Đã xác minh";
        });
        binding.tvStatusVerify.setTextColor(requireContext().getColor(verified ? R.color.colorPrimary : R.color.textYellow2));
        binding.tvStatusVerify.setCompoundDrawablesRelativeWithIntrinsicBounds(
                verified ? R.drawable.ic_verify : R.drawable.ic_not_verify, 0, 0, 0);
        if (user.avatar != null && !user.avatar.isEmpty()) {
            ImageExt.setImage(requireContext(), binding.imvAvatar, user.avatar, R.drawable.ic_user_empty);
        }
        state.isChangeUpdateKYC = false;
    }

    private void showSupport() {
        var content = DialogSupportBinding.inflate(getLayoutInflater());
        GradientDrawable background = new GradientDrawable();
        background.setColor(requireContext().getColor(R.color.white));
        background.setCornerRadius(22 * getResources().getDisplayMetrics().density);
        var dialog = new MaterialAlertDialogBuilder(requireContext())
                .setBackground(background)
                .setView(content.getRoot())
                .create();
        content.btnCloseSupport.setOnClickListener(button -> dialog.dismiss());
        content.btnCallSupport.setOnClickListener(button ->
                AppPermissions.runWhenGranted(requireActivity(), () -> {
                    ActivityActions.callPhone(requireActivity(), phone);
                    dialog.dismiss();
                    }, Manifest.permission.CALL_PHONE));
        content.btnFanpage.setOnClickListener(button -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/VietnamGreenlight/")));
            } catch (ActivityNotFoundException ignored) {
            }
            dialog.dismiss();
        });
        dialog.show();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
