package com.greenlightvietnam.greenlight.ui.main;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityMainBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.demo.AdminDashboardActivity;
import com.greenlightvietnam.greenlight.ui.home.HomeFragment;
import com.greenlightvietnam.greenlight.ui.home.spread.SpreadActivity;
import com.greenlightvietnam.greenlight.ui.profile.ProfileFragment;
import com.greenlightvietnam.greenlight.ui.tree.TreeFragment;
import com.greenlightvietnam.greenlight.ui.wallet.WalletFragment;
import com.greenlightvietnam.greenlight.ui.wallet.SeedShopActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.custom.ButtonBottomBar;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;

public final class MainActivity extends BaseActivity<ActivityMainBinding> {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ButtonBottomBar[] tabs;
    private boolean backPressed;

    public MainActivity() {
        super(ActivityMainBinding::inflate);
    }

    @Override
    public void onCreate() {
        SharePreferencesManager.getInstance().setValue(SPKeyEnum.ON_BOARDING_VIEW, true);
        if ("admin".equals(AppLayerManager.getInstance().profileUser.user.account_role)) {
            binding.getRoot().setVisibility(View.INVISIBLE);
            startActivity(new Intent(this, AdminDashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            return;
        }

        ActivityActions.setTransparentActivity(this);
        tabs = new ButtonBottomBar[]{binding.btnHome, binding.btnTree, binding.btnWallet, binding.btnProfile};
        for (ButtonBottomBar tab : tabs) {
            tab.setOnClickListener(view -> clickBtnBottomBar(view.getId()));
        }
        binding.btnQrcode.setOnClickListener(view -> startActivity(new Intent(this, SpreadActivity.class)));
        if (BuildConfig.SHARED_SERVER) binding.btnQrcode.setVisibility(View.GONE);
        showFragment(new HomeFragment());
    }

    public void clickBtnBottomBar(int id) {
        if (tabs == null) return;
        if (BuildConfig.SHARED_SERVER && id == R.id.btnTree) {
            startActivity(new Intent(this, SeedShopActivity.class));
            return;
        }
        for (ButtonBottomBar tab : tabs) {
            if (tab.getId() == id) {
                tab.setButtonActive();
            } else {
                tab.setButtonDisable();
            }
        }
        if (id == R.id.btnHome) {
            showFragment(new HomeFragment());
        } else if (id == R.id.btnTree) {
            showFragment(new TreeFragment());
        } else if (id == R.id.btnWallet) {
            showFragment(new WalletFragment());
        } else if (id == R.id.btnProfile) {
            showFragment(new ProfileFragment());
        }
    }

    private void showFragment(Fragment fragment) {
        ActivityActions.switchFragment(this, binding.container, fragment);
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
            return;
        }
        if (backPressed) {
            finish();
            return;
        }
        backPressed = true;
        Toast.makeText(this, "Nhấn back 2 lần để thoát !", Toast.LENGTH_SHORT).show();
        handler.postDelayed(() -> backPressed = false, 3000);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            int code = data.getIntExtra("code", 0);
            if (code == Defaults.PROFIT_FINISH_ACTIVITY || code == Defaults.PROJECT_DETAIL_FINISH_ACTIVITY) {
                clickBtnBottomBar(R.id.btnTree);
            }
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
