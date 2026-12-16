package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityGiftTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;

public final class GiftTreeActivity extends BaseActivity<ActivityGiftTreeBinding> {
    private final ActivityResultLauncher<Intent> selectOccasion = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public GiftTreeActivity() {
        super(ActivityGiftTreeBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.give_a_gift));
        binding.btnDonate.setOnClickListener(view ->
                selectOccasion.launch(new Intent(this, GiftOccasionListActivity.class)));
    }
}
