package com.greenlightvietnam.greenlight.data.rest.exception;

import android.content.Context;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.trello.rxlifecycle4.android.ActivityEvent;
import com.trello.rxlifecycle4.components.support.RxAppCompatActivity;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.function.Consumer;

public final class LifecycleRequests {
    private LifecycleRequests() {
    }

    public static <T> void subscribeUntilDestroy(Single<T> request, Context context, LoadingType loading,
                                                Consumer<KObserver<T>> callbacks) {
        subscribe(request, context, loading, KObserver.DialogMode.ERROR, callbacks);
    }

    public static <T> void subscribeUntilDestroy(Single<T> request, Context context, int page,
                                                Consumer<KObserver<T>> callbacks) {
        subscribeUntilDestroy(request, context, page == 0 ? LoadingType.SHOW_SHADOW : LoadingType.NOT, callbacks);
    }

    public static <T> void subscribeUntilDestroyNotCheckError(Single<T> request, Context context, LoadingType loading,
                                                             Consumer<KObserver<T>> callbacks) {
        subscribe(request, context, loading, KObserver.DialogMode.QUIET, callbacks);
    }

    public static <T> void subscribeUntilDestroyCheckSuccess(Single<T> request, Context context, LoadingType loading,
                                                            Consumer<KObserver<T>> callbacks) {
        subscribe(request, context, loading, KObserver.DialogMode.SUCCESS, callbacks);
    }

    private static <T> void subscribe(Single<T> request, Context context, LoadingType loading,
                                      KObserver.DialogMode mode, Consumer<KObserver<T>> callbacks) {
        if (!(context instanceof RxAppCompatActivity activity) || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (loading != LoadingType.NOT && NetworkUtil.isOnline()) {
            AppDialogs.onDialogLoadingShadow(context);
        }
        KObserver<T> observer = new KObserver<>(context, mode, loading != LoadingType.NOT);
        callbacks.accept(observer);
        request.observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .compose(activity.<T>bindUntilEvent(ActivityEvent.DESTROY))
                .subscribe(observer);
    }
}
