package com.greenlightvietnam.greenlight.ui.base.dialog;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import androidx.appcompat.app.AlertDialog;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.view.WindowManager;

public final class AppDialogs {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable DISMISS_LOADING = AppDialogs::onDismissDialogLoadingNow;

    private AppDialogs() {
    }

    public static void onDialogLoadingShadow(Context context) {
        showLoading(context, true);
    }

    public static void onDialogLoadingNotShadow(Context context) {
        showLoading(context, false);
    }

    private static void showLoading(Context context, boolean shadow) {
        AppLayerManager state = AppLayerManager.getInstance();
        if (!(context instanceof AppCompatActivity activity) || activity.isFinishing()
                || activity.getSupportFragmentManager().isStateSaved()) return;
        MAIN.removeCallbacks(DISMISS_LOADING);
        if (state.dialogLoading != null) return;
        NSDialogLoading dialog = NSDialogLoading.switcher(shadow, false);
        try {
            dialog.show(activity.getSupportFragmentManager(), "NSDialogLoading");
            state.dialogLoading = dialog;
            state.timerLoading = SystemClock.uptimeMillis();
        } catch (IllegalStateException error) {
            Log.w("DialogLoading", "Loading dialog could not be shown", error);
        }
    }

    public static void onDismissDialogLoading() {
        onDismissDialogLoading(500);
    }

    public static void onDismissDialogLoading(long minimumDuration) {
        MAIN.removeCallbacks(DISMISS_LOADING);
        long elapsed = SystemClock.uptimeMillis() - AppLayerManager.getInstance().timerLoading;
        if (elapsed < minimumDuration) MAIN.postDelayed(DISMISS_LOADING, minimumDuration - elapsed);
        else onDismissDialogLoadingNow();
    }

    public static void onDismissDialogLoadingNow() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(DISMISS_LOADING);
            return;
        }
        MAIN.removeCallbacks(DISMISS_LOADING);
        AppLayerManager state = AppLayerManager.getInstance();
        NSDialogLoading dialog = state.dialogLoading;
        state.dialogLoading = null;
        if (dialog != null) dialog.dismissAllowingStateLoss();
    }

    public static void onDialogNotification(Context context, String message, DialogNotificationType type) {
        onDialogNotification(context, message, type, null);
    }

    public static void onDialogNotification(Context context, String message, DialogNotificationType type, Runnable afterDismiss) {
        AppLayerManager state = AppLayerManager.getInstance();
        try {
            if (state.cFAlertDialog != null) state.cFAlertDialog.dismiss();
            int background = switch (type) {
                case SUCCESS -> R.color.colorPrimary;
                case WARNING -> R.color.warningNotification;
                case ERROR -> R.color.errorNotification;
                default -> android.R.color.white;
            };
            int text = type == DialogNotificationType.EMPTY ? android.R.color.black : android.R.color.white;
            TextView label = new TextView(context);
            int padding = Math.round(18 * context.getResources().getDisplayMetrics().density);
            label.setPadding(padding, padding, padding, padding);
            label.setGravity(Gravity.CENTER);
            label.setTextColor(ContextCompat.getColor(context, text));
            label.setText(message);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(padding);
            shape.setColor(ContextCompat.getColor(context, background));
            label.setBackground(shape);
            AlertDialog dialog = new AlertDialog.Builder(context).setView(label).create();
            dialog.setOnDismissListener(ignored -> {
                if (state.cFAlertDialog == dialog) state.cFAlertDialog = null;
                if (afterDismiss != null) afterDismiss.run();
            });
            dialog.show();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setGravity(Gravity.TOP);
                dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            state.cFAlertDialog = dialog;
        } catch (RuntimeException error) {
            Log.w("DialogNotification", "Notification could not be shown", error);
        }
    }

    public static void onDialogNotificationBtnClose(Context context, String message, String close,
                                                     Runnable onClose, Runnable onDismiss) {
        AppLayerManager state = AppLayerManager.getInstance();
        if (state.cFAlertDialog != null && state.cFAlertDialog.isShowing()) return;
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.notification))
                .setMessage(message)
                .setPositiveButton(close, (current, button) -> onClose.run()).create();
        dialog.setOnDismissListener(ignored -> {
            state.isShowDialogNotification = false;
            if (onDismiss != null) onDismiss.run();
        });
        state.isShowDialogNotification = true;
        dialog.show();
    }
}
