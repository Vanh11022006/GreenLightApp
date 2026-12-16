package com.greenlightvietnam.greenlight.ui.home;

import android.content.Intent;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityTreeDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.WebviewExt;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class TreeDetailActivity extends BaseActivity<ActivityTreeDetailBinding> {
    public TreeDetailActivity() {
        super(ActivityTreeDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        setTransparentStatusBar();
        String id = getIntent().getStringExtra("idTree");
        binding.tvTreeName.setText(getIntent().getStringExtra("title"));
        binding.btnBack.setOnClickListener(view -> finish());
        binding.btnRegisterInfo.setOnClickListener(view -> {
            setResult(RESULT_OK, new Intent().putExtra("code", Defaults.PROFIT_FINISH_ACTIVITY));
            Keyboard.hideSoftKeyboard(this);
            finish();
        });
        LifecycleRequests.subscribeUntilDestroy(repository.onTreeDetail(id == null ? "" : id), this,
                LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        WebviewExt.setContentHtml(binding.webViewContent, response.data.content);
                        ImageExt.setImage(this, binding.imvImageTree, response.data.image);
                    });
                });
    }
}
