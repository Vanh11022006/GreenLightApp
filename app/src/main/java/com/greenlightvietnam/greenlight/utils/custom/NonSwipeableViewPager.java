package com.greenlightvietnam.greenlight.utils.custom;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;
import android.widget.Scroller;
import androidx.viewpager.widget.ViewPager;
import java.lang.reflect.Field;

public final class NonSwipeableViewPager extends ViewPager {
    public NonSwipeableViewPager(Context context) {
        super(context);
        setPageScroller();
    }

    public NonSwipeableViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        setPageScroller();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    private void setPageScroller() {
        Scroller scroller = new Scroller(getContext(), new DecelerateInterpolator()) {
            @Override
            public void startScroll(int x, int y, int dx, int dy, int duration) {
                super.startScroll(x, y, dx, dy, 350);
            }
        };
        try {
            Field field = ViewPager.class.getDeclaredField("mScroller");
            field.setAccessible(true);
            field.set(this, scroller);
        } catch (ReflectiveOperationException exception) {
            Log.w("NonSwipeableViewPager", "Could not set page scroll duration", exception);
        }
    }
}
