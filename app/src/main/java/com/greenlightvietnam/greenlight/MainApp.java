package com.greenlightvietnam.greenlight;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.exception.NetworkUtil;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import org.greenrobot.eventbus.EventBus;

public final class MainApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NetworkUtil.initNetwork(this);
        SharePreferencesManager.initializeInstance(this);
        DemoStore.initialize(this);
        registerActivityLifecycleCallbacks(new ScreenLifecycle());
    }

    private static final class ScreenLifecycle implements ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            AppLayerManager.getInstance().context = activity;
        }

        @Override
        public void onActivityStarted(Activity activity) {}

        @Override
        public void onActivityResumed(Activity activity) {
            AppLayerManager.getInstance().context = activity;
            EventBus.getDefault().post("UpdateConnect");
        }

        @Override
        public void onActivityPaused(Activity activity) {
            dismissLoading(activity, "onActivityPaused");
        }

        @Override
        public void onActivityStopped(Activity activity) {
            dismissLoading(activity, "onActivityStopped");
        }

        private void dismissLoading(Activity activity, String tag) {
            String screen = activity.getClass().getSimpleName();
            Log.d(tag, screen);
            if (!screen.equals("AccountInformationActivity") && !screen.equals("MatisseActivity")) {
                AppDialogs.onDismissDialogLoading(500);
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            var manager = AppLayerManager.getInstance();
            var dialog = manager.cFAlertDialog;
            if (dialog != null) dialog.dismiss();
            manager.cFAlertDialog = null;
        }
    }
}
