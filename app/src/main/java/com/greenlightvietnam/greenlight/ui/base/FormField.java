package com.greenlightvietnam.greenlight.ui.base;

import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.text.method.DigitsKeyListener;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageButton;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;

public final class FormField extends LinearLayout {
    private final EditText input;
    private final TextView error;
    private final ImageView toggle;
    private final String fieldType;

    public FormField(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setPadding(0, 0, 0, 0);
        var config = context.obtainStyledAttributes(attrs, R.styleable.FormField);
        String type = config.getString(R.styleable.FormField_fieldType);
        fieldType = type == null ? "" : type;
        String errorText = config.getString(R.styleable.FormField_errorText);
        int errorColor = config.getColor(R.styleable.FormField_errorTextColor, Color.RED);
        int show = config.getResourceId(R.styleable.FormField_drawableIconPassInvisible, 0);
        int hide = config.getResourceId(R.styleable.FormField_drawableIconPassVisible, 0);
        config.recycle();

        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        input = new AppCompatEditText(context, attrs);
        input.setId(NO_ID);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setSingleLine(true);
        input.setInputType(switch (fieldType) {
            case "phone" -> InputType.TYPE_CLASS_PHONE;
            case "money", "numeric" -> InputType.TYPE_CLASS_NUMBER;
            case "date" -> InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE;
            case "email" -> InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;
            case "pass" -> InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
            default -> InputType.TYPE_CLASS_TEXT;
        });
        if ("date".equals(fieldType)) {
            input.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
            TextInputListeners.afterTextChanged(input, this::formatDate);
        } else if ("money".equals(fieldType)) {
            input.setKeyListener(DigitsKeyListener.getInstance("0123456789."));
            TextInputListeners.afterTextChanged(input, this::formatAmount);
        }
        row.addView(input, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        toggle = new AppCompatImageButton(context);
        if ("pass".equals(fieldType) && show != 0 && hide != 0) {
            toggle.setImageResource(show);
            toggle.setBackgroundColor(Color.TRANSPARENT);
            toggle.setContentDescription("Hiện mật khẩu");
            int targetSize = Math.round(44 * getResources().getDisplayMetrics().density);
            row.addView(toggle, new LayoutParams(targetSize, targetSize));
            toggle.setOnClickListener(view -> {
                boolean wasHidden = input.getTransformationMethod() instanceof PasswordTransformationMethod;
                input.setTransformationMethod(wasHidden ? null : PasswordTransformationMethod.getInstance());
                input.setSelection(input.length());
                toggle.setImageResource(wasHidden ? hide : show);
                toggle.setContentDescription(wasHidden ? "Ẩn mật khẩu" : "Hiện mật khẩu");
            });
        }

        error = new TextView(context);
        error.setTextColor(errorColor);
        error.setText(errorText);
        error.setVisibility(GONE);
        addView(error, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    public EditText getEditText() { return input; }
    public TextView getTvError() { return error; }
    public ImageView getImvLeft() { return toggle; }
    public String getText() {
        String value = input.getText().toString();
        return "money".equals(fieldType) ? value.replace(".", "") : value;
    }
    public void setTextEdt(String value) { input.setText(value); }
    public void reset() { error.setVisibility(GONE); }

    public boolean validate() {
        String value = getText().trim();
        return value.isEmpty() || ("email".equals(fieldType)
                && !android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches());
    }

    private void formatDate(String value) {
        String digits = value.replace("/", "");
        if (digits.length() > 8) digits = digits.substring(0, 8);
        String formatted = digits.length() <= 2 ? digits : digits.substring(0, 2) + "/" + digits.substring(2);
        if (digits.length() > 4) formatted = formatted.substring(0, 5) + "/" + formatted.substring(5);
        updateFormatted(value, formatted);
    }

    private void formatAmount(String value) {
        String digits = value.replace(".", "");
        if (digits.isEmpty()) {
            updateFormatted(value, "");
            return;
        }
        try {
            updateFormatted(value, DisplayFormats.formatNumber(Long.parseLong(digits)));
        } catch (NumberFormatException ignored) {
            // Let the caller report a number outside its supported range.
        }
    }

    private void updateFormatted(String original, String formatted) {
        if (!original.equals(formatted)) {
            input.setText(formatted);
            input.setSelection(formatted.length());
        }
    }
}
