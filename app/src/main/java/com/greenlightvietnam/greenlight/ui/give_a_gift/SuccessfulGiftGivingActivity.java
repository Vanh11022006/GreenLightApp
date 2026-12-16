package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import androidx.core.text.HtmlCompat;
import com.greenlightvietnam.greenlight.databinding.ActivitySuccessfulGiftGivingBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;

public final class SuccessfulGiftGivingActivity extends BaseActivity<ActivitySuccessfulGiftGivingBinding> {
    public SuccessfulGiftGivingActivity() {
        super(ActivitySuccessfulGiftGivingBinding::inflate);
    }

    @Override
    public void onCreate() {
        binding.btnVerify.setOnClickListener(view -> closeGiftResult());
        String recipient = AppLayerManager.getInstance().titleUserGift;
        String message = "Bạn đã tặng quà cho <font color=#3DAB25>" + recipient
                + "</font> Hãy khám phá<br>món quà và đừng quên cảm ơn nhé!";
        binding.tvWelcome.setText(HtmlCompat.fromHtml(message, HtmlCompat.FROM_HTML_MODE_LEGACY));
    }

    @Override
    public void onBackPressed() {
        closeGiftResult();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        AppLayerManager.getInstance().titleUserGift = "";
    }

    private void closeGiftResult() {
        setResult(RESULT_OK, new Intent().putExtra("code", Defaults.FINISH_ACTIVITY));
        Keyboard.hideSoftKeyboard(this);
        finish();
    }
}
