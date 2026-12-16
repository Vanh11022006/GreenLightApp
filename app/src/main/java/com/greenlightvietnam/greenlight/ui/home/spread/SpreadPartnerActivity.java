package com.greenlightvietnam.greenlight.ui.home.spread;

import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.databinding.ActivitySpreadPartnerBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class SpreadPartnerActivity extends BaseActivity<ActivitySpreadPartnerBinding> {
    public SpreadPartnerActivity() {
        super(ActivitySpreadPartnerBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Danh sách đối tác");
        ProfileUserModel.User user = AppLayerManager.getInstance().profileUser.user;
        binding.tvUserName.setText(user.name);
        binding.tvRegency.setText(jobTitle(user.job_title));
        binding.tvPhone.setText(user.phone.isEmpty() ? user.email : user.phone);
        if (!user.avatar.isEmpty()) {
            ImageExt.setImage(this, binding.imvAvatar, user.avatar, R.drawable.ic_user_empty);
        }
        new SpreadMembers(this, repository, binding.rvSpreadList, binding.viewEmpty,
                binding.tvCount, binding.tvClick, total -> {
                    binding.tvTotalMoney.setText(total.total + " " + Defaults.MONEY_UNIT);
                    binding.tvTotalTree.setText(total.count_tree + " " + Defaults.TREE_UNIT);
                    binding.tvTotalSeedPoint.setText(String.valueOf(total.balance_seed));
                }).load();
    }

    private String jobTitle(String role) {
        if (role == null) return "";
        return switch (role) {
            case "ndt" -> "Nhà tài trợ";
            case "ctv" -> "Cộng tác viên";
            case "tn" -> "Trưởng nhóm";
            case "tp" -> "Trưởng phòng";
            case "gd" -> "Giám đốc";
            default -> "";
        };
    }
}
