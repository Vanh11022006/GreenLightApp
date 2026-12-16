package com.greenlightvietnam.greenlight.ui.base.dialog;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.greenlightvietnam.greenlight.R;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public final class NSDialogLoading extends DialogFragment {
    public static NSDialogLoading switcher(boolean shadow, boolean hideProgress) {
        NSDialogLoading dialog = new NSDialogLoading();
        Bundle args = new Bundle();
        args.putBoolean("isShadown", shadow);
        args.putBoolean("isHideLoading", hideProgress);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setCancelable(false);
        EventBus.getDefault().register(this);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle state) {
        Bundle args = requireArguments();
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_loading, null, false);
        if (args.getBoolean("isHideLoading")) {
            view.findViewById(R.id.viewProgressBar).setVisibility(View.INVISIBLE);
        }
        AlertDialog.Builder builder = args.getBoolean("isShadown")
                ? new AlertDialog.Builder(requireContext())
                : new AlertDialog.Builder(requireContext(), R.style.MyDialog);
        AlertDialog dialog = builder.setView(view).create();
        Window window = dialog.getWindow();
        if (window != null) window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return dialog;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventDismiss(String event) {
        if ("dismissLoading".equals(event) && isResumed()) dismissAllowingStateLoss();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
