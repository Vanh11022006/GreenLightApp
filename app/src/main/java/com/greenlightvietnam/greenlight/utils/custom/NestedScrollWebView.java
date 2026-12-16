package com.greenlightvietnam.greenlight.utils.custom;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.webkit.WebView;
import androidx.core.view.NestedScrollingChild2;
import androidx.core.view.NestedScrollingChildHelper;
import androidx.core.view.ViewCompat;

public final class NestedScrollWebView extends WebView implements NestedScrollingChild2 {
    private final int[] scrollOffset = new int[2];
    private final int[] scrollConsumed = new int[2];
    private final NestedScrollingChildHelper childHelper = new NestedScrollingChildHelper(this);
    private int lastY;

    public NestedScrollWebView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setNestedScrollingEnabled(true);
        childHelper.setNestedScrollingEnabled(true);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event == null) return false;
        int currentY = (int) event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastY = currentY;
                startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL);
                break;
            case MotionEvent.ACTION_MOVE:
                int delta = lastY - currentY;
                if (dispatchNestedPreScroll(0, delta, scrollConsumed, scrollOffset)) delta -= scrollConsumed[1];
                lastY = currentY - scrollOffset[1];
                int consumed = Math.max(0, getScrollY() + delta) - getScrollY();
                if (dispatchNestedScroll(0, consumed, 0, delta - consumed, scrollOffset)) lastY -= scrollOffset[1];
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                stopNestedScroll();
                break;
            default:
                break;
        }
        return super.onTouchEvent(event);
    }

    @Override public boolean startNestedScroll(int axes, int type) {
        return childHelper.startNestedScroll(axes, type);
    }
    @Override public void stopNestedScroll(int type) {
        childHelper.stopNestedScroll(type);
    }
    @Override public boolean hasNestedScrollingParent(int type) {
        return childHelper.hasNestedScrollingParent(type);
    }
    @Override public boolean dispatchNestedPreScroll(int dx, int dy, int[] consumed, int[] offset, int type) {
        return childHelper.dispatchNestedPreScroll(dx, dy, consumed, offset, type);
    }
    @Override public boolean dispatchNestedScroll(int dxUsed, int dyUsed, int dxLeft, int dyLeft, int[] offset, int type) {
        return childHelper.dispatchNestedScroll(dxUsed, dyUsed, dxLeft, dyLeft, offset, type);
    }
}
