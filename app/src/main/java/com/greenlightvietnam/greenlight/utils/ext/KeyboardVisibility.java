package com.greenlightvietnam.greenlight.utils.ext;

import android.graphics.Rect;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class KeyboardVisibility {
    private KeyboardVisibility() {}

    public static void observe(View view, Runnable shown, Runnable hidden) {
        Rect visibleFrame = new Rect();
        view.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            private boolean wasShown;

            @Override
            public void onGlobalLayout() {
                WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(view);
                View root = view.getRootView();
                view.getWindowVisibleDisplayFrame(visibleFrame);
                boolean visible = insets != null ? insets.isVisible(WindowInsetsCompat.Type.ime())
                        : root.getHeight() - visibleFrame.height() > root.getHeight() * 0.15f;
                if (visible == wasShown) return;
                wasShown = visible;
                if (visible) shown.run(); else hidden.run();
            }
        });
    }
}
