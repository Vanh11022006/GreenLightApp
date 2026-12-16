package com.greenlightvietnam.greenlight.ui.base;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import androidx.activity.result.ActivityResult;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.viewbinding.ViewBinding;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.custom.MyAxisValueFormatter;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import com.trello.rxlifecycle4.components.support.RxAppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public abstract class BaseActivity<VB extends ViewBinding> extends RxAppCompatActivity {
    private final Function<LayoutInflater, VB> bindingFactory;
    protected Repository repository;
    protected VB binding;
    protected boolean isAutoCheckHiderKeyboard = true;
    @Nullable protected Bundle savedInstanceState;

    protected BaseActivity(Function<LayoutInflater, VB> bindingFactory) {
        this.bindingFactory = bindingFactory;
    }

    protected VB getBinding() {
        return binding;
    }

    protected Repository getRepository() {
        return repository;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = bindingFactory.apply(getLayoutInflater());
        setContentView(binding.getRoot());
        this.savedInstanceState = savedInstanceState;
        repository = new Repository();
        Keyboard.hideSoftKeyboard(this);
        onCreate();
    }

    public abstract void onCreate();

    public void initViewTopBar(String category) {
        initViewTopBar(category, this::finish);
    }

    public void initViewTopBar(String category, @Nullable Runnable onFinish) {
        View back = findViewById(R.id.btnBack);
        TextView title = findViewById(R.id.tvCategory);
        Runnable goBack = onFinish == null ? this::finish : onFinish;
        back.setOnClickListener(view -> goBack.run());
        title.setText(category);
    }

    protected void finishIfRequested(ActivityResult result) {
        Intent data = result.getData();
        if (data != null && data.getIntExtra("code", 0) == Defaults.FINISH_ACTIVITY) {
            setResult(RESULT_OK, new Intent().putExtra("code", Defaults.FINISH_ACTIVITY));
            Keyboard.hideSoftKeyboard(this);
            finish();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        View focused = getCurrentFocus();
        if (focused != null && isAutoCheckHiderKeyboard) {
            InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onStop() {
        super.onStop();
        AppDialogs.onDismissDialogLoadingNow();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Keyboard.hideSoftKeyboard(this);
    }

    protected void setDataChart(BarChart chart, List<ProfitModel.Data.Estimate> items) {
        String[] labels = new String[items.size()];
        List<BarEntry> entries = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            ProfitModel.Data.Estimate item = items.get(i);
            labels[i] = item.label.replace("Năm 20", "");
            entries.add(new BarEntry(i, (float) item.total));
        }

        int grey = ContextCompat.getColor(this, R.color.textGreyDark);
        int white = ContextCompat.getColor(this, android.R.color.white);
        int transparent = ContextCompat.getColor(this, android.R.color.transparent);
        int green = ContextCompat.getColor(this, R.color.colorPrimary);
        chart.getDescription().setEnabled(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelCount(items.size());
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(items.size() - 0.5f);
        xAxis.setGranularity(1f);
        xAxis.setAxisLineColor(white);
        xAxis.setTextColor(grey);
        xAxis.mLabelRotatedWidth = 20;
        xAxis.setDrawAxisLine(false);
        xAxis.setAxisLineWidth(0f);
        xAxis.setSpaceMax(10f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setAxisLineColor(transparent);
        leftAxis.setTextColor(grey);
        leftAxis.setZeroLineColor(transparent);
        leftAxis.setLabelCount(8, false);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setValueFormatter(new MyAxisValueFormatter());
        chart.getAxisRight().setEnabled(false);

        BarDataSet bars = new BarDataSet(entries, "");
        bars.setValueTextColor(transparent);
        bars.setBarBorderColor(grey);
        bars.setDrawIcons(false);
        bars.setGradientColor(white, green);
        bars.setFormLineWidth(1f);
        bars.setColors(white);
        BarData data = new BarData(bars);
        data.setValueTextSize(10f);
        data.setBarWidth(0.6f);
        chart.setData(data);
        chart.setEnabled(false);
        chart.setClickable(false);
        chart.setContextClickable(false);
        chart.setTouchEnabled(false);
        chart.setVisibleXRangeMaximum(8f);
        chart.invalidate();
    }

    public void setTransparentStatusBar() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
    }
}
