package com.greenlightvietnam.greenlight.ui.base;

import android.content.Context;
import androidx.annotation.Nullable;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.ui.base.dialog.NSDialogLoading;
import androidx.appcompat.app.AlertDialog;
import java.util.Timer;
import java.util.function.Consumer;

public final class AppLayerManager {
    public String titleUserGift = "";
    public final boolean isOpenApp = false;
    public boolean isShowDialogNotification;
    @Nullable public AlertDialog cFAlertDialog;
    @Nullable public NSDialogLoading dialogLoading;
    public long timerLoading;
    @Nullable public Timer timerDelayLoading;
    @Nullable public Context context;
    public ProfileUserModel profileUser = new ProfileUserModel();
    public boolean isChangeUpdateKYC;

    private static final class Holder {
        private static final AppLayerManager INSTANCE = new AppLayerManager();
    }

    public static AppLayerManager getInstance() {
        return Holder.INSTANCE;
    }

    public void getTokenFirebase(Consumer<String> result) {
        result.accept("");
    }
}
