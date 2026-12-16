package com.greenlightvietnam.greenlight.utils.ext;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

public final class Keyboard {
    private Keyboard() {}

    public static void hideSoftKeyboard(Activity activity) {
        hideKeyboard(activity, activity.getWindow().getDecorView());
    }

    public static void hideKeyboard(Context context, View view) {
        InputMethodManager manager = context.getSystemService(InputMethodManager.class);
        if (manager != null) manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void showSoftKeyboard(Context context, View view) {
        view.requestFocus();
        view.post(() -> {
            InputMethodManager manager = context.getSystemService(InputMethodManager.class);
            if (manager != null) manager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    public static void dismissOnOutsideTouch(Activity activity, View root) {
        if (root instanceof EditText) return;
        root.setOnTouchListener((view, event) -> {
            View focus = activity.getCurrentFocus();
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN && focus instanceof EditText) {
                Rect bounds = new Rect();
                focus.getGlobalVisibleRect(bounds);
                if (!bounds.contains((int) event.getRawX(), (int) event.getRawY())) {
                    hideSoftKeyboard(activity);
                }
            }
            return false;
        });
    }
}
