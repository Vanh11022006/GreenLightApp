package com.greenlightvietnam.greenlight.ui.home.spread;

import android.content.res.ColorStateList;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.spread.ReferralProgressModel;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.DialogReferralProgressBinding;
import com.greenlightvietnam.greenlight.databinding.ItemReferralProgressStepBinding;

final class ReferralProgressDialog {
    private ReferralProgressDialog() {
    }

    static void show(AppCompatActivity activity, Repository repository, String phone) {
        LifecycleRequests.subscribeUntilDestroy(repository.onReferralProgress(phone), activity,
                LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        showProgress(activity, response.data);
                    });
                });
    }

    private static void showProgress(AppCompatActivity activity, ReferralProgressModel.Progress progress) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        var sheet = DialogReferralProgressBinding.inflate(activity.getLayoutInflater());
        sheet.tvReferralMemberName.setText(progress.name);
        boolean verified = progress.kyc_status == 1;
        int kycStatus = switch (progress.kyc_status) {
            case 1 -> R.string.referral_kyc_verified;
            case 0 -> R.string.referral_kyc_pending;
            default -> R.string.referral_kyc_unverified;
        };
        bindStep(sheet.referralKycStep, R.string.referral_kyc_step, kycStatus, verified);
        bindStep(sheet.referralPaymentStep, R.string.referral_payment_step,
                progress.paid ? R.string.referral_payment_done : R.string.referral_payment_pending, progress.paid);
        int rewardStatus = progress.rewarded ? R.string.referral_reward_received
                : verified ? R.string.referral_reward_waiting_payment : R.string.referral_reward_waiting_kyc;
        sheet.tvReferralRewardStatus.setText(rewardStatus);

        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        dialog.setContentView(sheet.getRoot());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.btnCloseReferralProgress.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }

    private static void bindStep(ItemReferralProgressStepBinding row, int title, int status, boolean completed) {
        var context = row.getRoot().getContext();
        int color = context.getColor(completed ? R.color.colorPrimary : R.color.textBlueDarkV2);
        row.tvReferralStepTitle.setText(title);
        row.tvReferralStepStatus.setText(status);
        row.ivReferralStepStatus.setImageResource(completed
                ? R.drawable.ic_seed_species_check : R.drawable.ic_referral_step_waiting);
        row.ivReferralStepStatus.setImageTintList(ColorStateList.valueOf(color));
    }
}
