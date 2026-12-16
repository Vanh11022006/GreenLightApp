package com.greenlightvietnam.greenlight.utils.ext;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import java.util.function.Consumer;

public final class TextInputListeners {
    private TextInputListeners() {
    }

    public static void setBackgroundEdtFocus(EditText field, Context context, View input) {
        field.setOnFocusChangeListener((view, focused) ->
                input.setBackgroundResource(focused ? R.drawable.shape_edt_focus : R.drawable.shape_edt));
    }

    public static void afterTextChanged(FormField input, Consumer<String> callback) {
        afterTextChanged(input.getEditText(), callback);
    }

    public static void afterTextChanged(EditText field, Consumer<String> callback) {
        if (field == null) return;
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int added) {}
            @Override public void onTextChanged(CharSequence value, int start, int beforeCount, int count) {}
            @Override public void afterTextChanged(Editable value) {
                callback.accept(value.toString());
            }
        });
    }
}
