package com.greenlightvietnam.greenlight.ui.base;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.CalendarView;
import java.util.Calendar;

public final class DateSelectionView extends CalendarView {
    private Calendar rangeStart;

    public DateSelectionView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void showRangeEnd(Calendar date) {
        rangeStart = null;
        setDate(date.getTimeInMillis());
    }

    public void listen(boolean singleDay, Selection listener) {
        setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.clear();
            picked.set(year, month, dayOfMonth);
            if (singleDay || rangeStart == null) {
                listener.selected(picked, picked);
                if (!singleDay) rangeStart = picked;
                return;
            }
            Calendar start = rangeStart;
            rangeStart = null;
            if (picked.before(start)) listener.selected(picked, start);
            else listener.selected(start, picked);
        });
    }

    @FunctionalInterface public interface Selection {
        void selected(Calendar start, Calendar end);
    }
}
