package com.greenlightvietnam.greenlight.ui.demo;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.res.ResourcesCompat;
import com.google.android.material.button.MaterialButton;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityDemoFormBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;

public abstract class DemoFormActivity extends BaseActivity<ActivityDemoFormBinding> {
    protected DemoFormActivity() {
        super(ActivityDemoFormBinding::inflate);
    }

    protected String getToken() {
        return SharePreferencesManager.getInstance().getValue(SPKeyEnum.TOKEN, "");
    }

    protected LinearLayout getContent() {
        return binding.formContent;
    }

    protected void render(String title) {
        isAutoCheckHiderKeyboard = false;
        initViewTopBar(title);
        getContent().removeAllViews();
    }

    protected LinearLayout section(String title) {
        return section(title, null);
    }

    protected LinearLayout section(String title, String detail) {
        return section(title, detail, getContent());
    }

    protected LinearLayout section(String title, String detail, LinearLayout parent) {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setBackground(surface(R.color.backgroundBtn));
        section.setPadding(dp(16), dp(12), dp(16), dp(12));
        add(parent, section);
        label(title, section, true);
        if (detail != null) label(detail, section);
        return section;
    }

    protected void label(String text) {
        label(text, getContent());
    }

    protected void label(String text, boolean heading) {
        label(text, getContent(), heading);
    }

    protected void label(String text, LinearLayout parent) {
        label(text, parent, false);
    }

    protected void label(String text, LinearLayout parent, boolean heading) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(heading ? 18 : 15);
        label.setTypeface(ResourcesCompat.getFont(this, R.font.sf_pro_display_medium));
        label.setTextColor(getColor(heading ? R.color.textBlack : R.color.textGreyDark));
        add(parent, label);
    }

    protected EditText input(String label, String value) {
        return input(label, value, InputType.TYPE_CLASS_TEXT);
    }

    protected EditText input(String label, String value, int type) {
        label(label);
        EditText field = new EditText(this);
        field.setText(value);
        field.setHint(label);
        field.setInputType(type);
        field.setTextColor(getColor(R.color.textBlack));
        field.setTextSize(16);
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        field.setBackground(surface(R.color.backgroundEdt));
        add(getContent(), field);
        return field;
    }

    protected void action(String text, Runnable onClick) {
        action(text, getContent(), true, onClick);
    }

    protected void action(String text, boolean primary, Runnable onClick) {
        action(text, getContent(), primary, onClick);
    }

    protected void action(String text, LinearLayout parent, Runnable onClick) {
        action(text, parent, true, onClick);
    }

    protected void action(String text, LinearLayout parent, boolean primary, Runnable onClick) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setCornerRadius(dp(10));
        button.setBackgroundTintList(ColorStateList.valueOf(getColor(primary ? R.color.colorPrimary : R.color.backgroundEdt)));
        button.setTextColor(getColor(primary ? android.R.color.white : R.color.textBlueDark));
        button.setOnClickListener(view -> onClick.run());
        add(parent, button);
    }

    protected void perform(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException error) {
            String message = error.getMessage();
            Toast.makeText(this, message == null ? "Dữ liệu không hợp lệ." : message, Toast.LENGTH_LONG).show();
        }
    }

    private void add(LinearLayout parent, View view) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        parent.addView(view, params);
    }

    private GradientDrawable surface(int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(getColor(color));
        background.setCornerRadius(dp(10));
        return background;
    }

    private int dp(int pixels) {
        return (int) (getResources().getDisplayMetrics().density * pixels);
    }
}
