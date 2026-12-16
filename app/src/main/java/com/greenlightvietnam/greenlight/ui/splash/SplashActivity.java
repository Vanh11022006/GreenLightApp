package com.greenlightvietnam.greenlight.ui.splash;

import android.app.Activity;
import android.content.Intent;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySplashBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.login.LoginActivity;
import com.greenlightvietnam.greenlight.ui.main.MainActivity;
import com.greenlightvietnam.greenlight.ui.onboarding.OnboardingActivity;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;

public final class SplashActivity extends BaseActivity<ActivitySplashBinding> {
    public SplashActivity() {
        super(ActivitySplashBinding::inflate);
    }

    @Override
    public void onCreate() {
        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
        if (hasToken(preferences, SPKeyEnum.TOKEN)) {
            checkToken();
        } else if (hasToken(preferences, SPKeyEnum.REFRESH_TOKEN)) {
            refreshSession();
        } else if (preferences.hasOnboardingRecord()) {
            open(LoginActivity.class);
        } else {
            open(OnboardingActivity.class);
        }
    }

    private void checkToken() {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onCheckToken(), this, LoadingType.NOT,
                observer -> {
                    observer.onNext(profile -> {
                        openMain(profile);
                    });
                    observer.onError((message, code, error) -> {
                        refreshSession();
                    });
                });
    }

    private void refreshSession() {
        if (!hasToken(SharePreferencesManager.getInstance(), SPKeyEnum.REFRESH_TOKEN)) {
            open(LoginActivity.class);
            return;
        }
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onRefreshToken(), this, LoadingType.NOT,
                observer -> {
                    observer.onNext(profile -> {
                        openMain(profile);
                    });
                    observer.onError((message, code, error) -> {
                        open(LoginActivity.class);
                    });
                });
    }

    private void openMain(ProfileUserModel profile) {
        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
        preferences.setValue(SPKeyEnum.REFRESH_TOKEN, profile.refresh_token);
        preferences.setValue(SPKeyEnum.TOKEN, profile.access_token);
        AppLayerManager.getInstance().profileUser = profile;
        open(MainActivity.class);
    }

    private void open(Class<? extends Activity> target) {
        startActivity(new Intent(this, target));
        finish();
    }

    private boolean hasToken(SharePreferencesManager preferences, SPKeyEnum key) {
        String token = preferences.getValue(key);
        return token != null && !token.trim().isEmpty();
    }
}
