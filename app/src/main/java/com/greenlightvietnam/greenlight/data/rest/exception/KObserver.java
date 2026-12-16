package com.greenlightvietnam.greenlight.data.rest.exception;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.base.dialog.DialogNotificationType;
import com.greenlightvietnam.greenlight.ui.login.LoginActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.function.Consumer;

public final class KObserver<T> implements SingleObserver<T> {
    enum DialogMode { ERROR, QUIET, SUCCESS }

    private final Context context;
    private final DialogMode mode;
    private final boolean loading;
    private Consumer<? super T> next;
    private ErrorCallback failure;
    private Runnable completed;

    @FunctionalInterface
    public interface ErrorCallback {
        void onError(String message, String code, ErrorType type);
    }

    KObserver(Context context, DialogMode mode, boolean loading) {
        this.context = context;
        this.mode = mode;
        this.loading = loading;
    }

    public void onNext(Consumer<? super T> callback) {
        next = callback;
    }

    public void onError(ErrorCallback callback) {
        failure = callback;
    }

    public void onCompleted(Runnable callback) {
        completed = callback;
    }

    @Override
    public void onSuccess(T result) {
        try {
            ResponseBase response = (ResponseBase) result;
            if (completed != null) completed.run();
            dismissLoading();
            if (response.error) {
                if (mode != DialogMode.QUIET && (Defaults.ERROR_CODE_TOKEN_FAILURE.equals(response.code)
                        || (response.msg != null && response.msg.contains("Token sai")))) {
                    context.startActivity(new Intent(context, LoginActivity.class));
                    return;
                }
                if (mode != DialogMode.QUIET && !AppLayerManager.getInstance().isShowDialogNotification) {
                    AppDialogs.onDialogNotification(context, response.msg, DialogNotificationType.ERROR);
                }
                reportFailure(response.msg, response.code, ErrorType.API_ERROR);
            } else if (mode == DialogMode.SUCCESS && !AppLayerManager.getInstance().isShowDialogNotification) {
                AppDialogs.onDialogNotification(context, response.msg, DialogNotificationType.SUCCESS, () -> deliver(result));
            } else {
                deliver(result);
            }
        } catch (RuntimeException error) {
            dismissLoading();
            Log.w("Repository", "Could not process response", error);
            reportFailure("", "0", ErrorType.API_ERROR);
        }
    }

    @Override
    public void onError(Throwable error) {
        dismissLoading();
        reportFailure(String.valueOf(error.getMessage()), "", ErrorType.NETWORK_ERROR);
        if (mode != DialogMode.QUIET) {
            AppDialogs.onDialogNotification(context, NetworkUtil.isOnline() ? Defaults.ERROR_API : Defaults.ERROR_NET_WORK,
                    DialogNotificationType.ERROR);
        }
    }

    @Override public void onSubscribe(Disposable subscription) {
    }

    private void deliver(T result) {
        if (next != null) next.accept(result);
    }

    private void reportFailure(String message, String code, ErrorType type) {
        if (failure != null) failure.onError(message == null ? "" : message, code == null ? "" : code, type);
    }

    private void dismissLoading() {
        if (loading) AppDialogs.onDismissDialogLoading();
    }
}
