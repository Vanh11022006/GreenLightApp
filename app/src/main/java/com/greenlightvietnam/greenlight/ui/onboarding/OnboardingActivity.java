package com.greenlightvietnam.greenlight.ui.onboarding;

import android.content.Intent;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.base.OnboardingModel;
import com.greenlightvietnam.greenlight.databinding.ActivityOnboardingBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.login.LoginActivity;
import com.greenlightvietnam.greenlight.utils.custom.PaperAdapter;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;

public final class OnboardingActivity extends BaseActivity<ActivityOnboardingBinding> {
    private static final OnboardingModel[] PAGES = {
            new OnboardingModel(
                    "Khí hậu nằm trong tay bạn",
                    "Trồng Rừng là phương cách thuận tự nhiên tốt\nnhất để Chống biến đổi khí hậu và tạo dựng nền\nkinh tế xanh bền vững",
                    "Tiếp theo", R.drawable.image_onboading_1),
            new OnboardingModel(
                    "Hãy để Greenlight giúp bạn",
                    "Nếu bạn chưa biết cách trồng rừng cũng như\nchăm sóc cây trồng, hãy để chúng tôi giúp bạn\nlàm những việc đó.",
                    "Tiếp theo", R.drawable.image_onboading_2),
            new OnboardingModel(
                    "Thành quả trồng cây",
                    "Bằng cách tài trợ dịch vụ trồng rừng, bạn đã góp\nphần giúp cho trái đất giảm thiểu hàng triệu tấn\nCO2 và gia tăng nguồn thu nhập của bạn.",
                    "Bắt đầu", R.drawable.image_onboading_3)
    };

    public OnboardingActivity() {
        super(ActivityOnboardingBinding::inflate);
    }

    @Override
    public void onCreate() {
        PaperAdapter adapter = new PaperAdapter(getSupportFragmentManager());
        for (int page = 0; page < PAGES.length; page++) {
            adapter.addTab(OnboardingFragment.create(page));
        }
        binding.vpManager.setAdapter(adapter);
    }

    OnboardingModel pageAt(int index) {
        return PAGES[index];
    }

    void nextPage() {
        int next = binding.vpManager.getCurrentItem() + 1;
        if (next == PAGES.length) {
            onSkip();
        } else {
            binding.vpManager.setCurrentItem(next);
        }
    }

    public void onSkip() {
        SharePreferencesManager.getInstance().setValue(SPKeyEnum.ON_BOARDING_VIEW, true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
