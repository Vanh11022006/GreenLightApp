package com.greenlightvietnam.greenlight.utils.custom;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.core.widget.NestedScrollView;

public final class SmartNestedScrollView extends NestedScrollView {
    private float xDistance;
    private float yDistance;
    private float lastX;
    private float lastY;

    public SmartNestedScrollView(Context context) {
        super(context);
    }

    public SmartNestedScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SmartNestedScrollView(Context context, AttributeSet attrs, int style) {
        super(context, attrs, style);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                xDistance = 0;
                yDistance = 0;
                lastX = event.getX();
                lastY = event.getY();
                computeScroll();
                break;
            case MotionEvent.ACTION_MOVE:
                float x = event.getX();
                float y = event.getY();
                xDistance += Math.abs(x - lastX);
                yDistance += Math.abs(y - lastY);
                lastX = x;
                lastY = y;
                if (xDistance > yDistance) {
                    return false;
                }
                break;
            default:
                break;
        }
        return super.onInterceptTouchEvent(event);
    }
}
