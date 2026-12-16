package com.greenlightvietnam.greenlight.ui.base;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public abstract class BaseBottomSheetDialogFragment extends BottomSheetDialogFragment {
    @LayoutRes private final int layoutResource;
    protected boolean isFullHeight;

    protected BaseBottomSheetDialogFragment(@LayoutRes int layoutResource) {
        this.layoutResource = layoutResource;
    }

    @Override
    public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        onCreate();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle state) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext(), getTheme());
        if (isFullHeight) {
            dialog.setOnShowListener(ignored -> {
                View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (sheet == null) return;
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
                behavior.setDraggable(false);
                ViewGroup.LayoutParams params = sheet.getLayoutParams();
                params.height = ViewGroup.LayoutParams.MATCH_PARENT;
                sheet.setLayoutParams(params);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            });
        }
        return dialog;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(layoutResource, null);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        onViewCreated(view);
    }

    public abstract void onCreate();

    public abstract void onViewCreated(@NonNull View view);
}
