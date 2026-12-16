package com.greenlightvietnam.greenlight.ui.login;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.ui.base.BaseBottomSheetDialogFragment;
import com.greenlightvietnam.greenlight.ui.login.login_enum.VerifyTypeEnum;

public final class UpdateInfoSuccessDialog extends BaseBottomSheetDialogFragment {
    private static final String TYPE = "verifyType";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable dismissTask = this::dismissDialog;
    private Runnable afterDismiss;

    public UpdateInfoSuccessDialog() {
        super(R.layout.dialog_register_success);
    }

    public UpdateInfoSuccessDialog(VerifyTypeEnum verifyType, Runnable afterDismiss) {
        this();
        this.afterDismiss = afterDismiss;
        Bundle args = new Bundle();
        args.putString(TYPE, verifyType.name());
        setArguments(args);
    }

    @Override
    public void onCreate() {
        isFullHeight = true;
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        View close = view.findViewById(R.id.btnClose);
        Bundle args = getArguments();
        if (args != null && VerifyTypeEnum.FORGOT_PASS.name().equals(args.getString(TYPE))) {
            TextView content = view.findViewById(R.id.tvContentSuccess);
            content.setText(R.string.fogot_pass_success);
            close.setVisibility(View.GONE);
            view.findViewById(R.id.tvWelcome).setVisibility(View.GONE);
            ImageView success = view.findViewById(R.id.imvSuccess);
            success.setImageResource(R.drawable.ic_forgot_pass_success);
        }
        view.findViewById(R.id.paintView).setOnClickListener(button -> dismissDialog());
        close.setOnClickListener(button -> dismissDialog());
        handler.postDelayed(dismissTask, 1500);
    }

    private void dismissDialog() {
        handler.removeCallbacks(dismissTask);
        Runnable callback = afterDismiss;
        afterDismiss = null;
        if (callback != null) callback.run();
        dismissAllowingStateLoss();
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacks(dismissTask);
        super.onDestroyView();
    }
}
