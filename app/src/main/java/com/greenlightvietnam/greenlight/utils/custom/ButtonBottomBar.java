package com.greenlightvietnam.greenlight.utils.custom;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import carbon.widget.LinearLayout;
import com.greenlightvietnam.greenlight.R;

public class ButtonBottomBar extends LinearLayout {
    private ImageView icon;
    private TextView title;

    public ButtonBottomBar(Context context, AttributeSet attributes) {
        super(context, attributes);
        initialize(context, attributes);
    }

    public ButtonBottomBar(Context context, AttributeSet attributes, int style) {
        super(context, attributes, style);
        initialize(context, attributes);
    }

    public ButtonBottomBar(Context context, AttributeSet attributes, int style, int styleResource) {
        super(context, attributes, style, styleResource);
        initialize(context, attributes);
    }

    private void initialize(Context context, AttributeSet attributes) {
        TypedArray styles = context.obtainStyledAttributes(attributes, R.styleable.ButtonBottomBar);
        View content = LayoutInflater.from(context).inflate(R.layout.view_btn_bottom_bar, this, false);
        icon = content.findViewById(R.id.imvIcon);
        title = content.findViewById(R.id.tvTitle);
        try {
            int image = styles.getResourceId(R.styleable.ButtonBottomBar_iconBottomBar, 0);
            if (image != 0) icon.setImageResource(image);
            title.setText(styles.getString(R.styleable.ButtonBottomBar_textBottomBar));
            setActive(styles.getBoolean(R.styleable.ButtonBottomBar_isActive, false));
        } finally {
            styles.recycle();
        }
        addView(content, new android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    public void setButtonActive() {
        setActive(true);
    }

    public void setButtonDisable() {
        setActive(false);
    }

    private void setActive(boolean active) {
        Context context = getContext();
        String label = title.getText().toString();
        if (label.equals(context.getString(R.string.title_tab_tree))) {
            icon.setImageResource(active ? R.drawable.ic_tree_active : R.drawable.ic_tab_tree);
        } else if (label.equals(context.getString(R.string.title_tab_wallet))) {
            icon.setImageResource(active ? R.drawable.ic_wallet_active : R.drawable.ic_tab_wallet);
        } else if (label.equals(context.getString(R.string.title_tab_profile))) {
            icon.setImageResource(active ? R.drawable.ic_profile_active : R.drawable.ic_profile);
        }
        int color = context.getColor(active ? R.color.colorPrimary : R.color.textHint);
        icon.setImageTintList(ColorStateList.valueOf(color));
        title.setTextColor(color);
    }
}
