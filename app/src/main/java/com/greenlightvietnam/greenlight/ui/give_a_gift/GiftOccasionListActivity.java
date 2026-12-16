package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityGiftListBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.give_a_gift.adapter.GiftOccasionAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class GiftOccasionListActivity extends BaseActivity<ActivityGiftListBinding> {
    private final ActivityResultLauncher<Intent> chooseRecipient = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public GiftOccasionListActivity() {
        super(ActivityGiftListBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.give_a_gift));
        GiftOccasionAdapter adapter = new GiftOccasionAdapter();
        adapter.setRecyclerView(binding.rvGift, null, RecyclerView.VERTICAL);
        binding.btnNext.setEnabled(false);
        adapter.setOnAdapterListener((action, item, position) -> {
            binding.btnNext.setEnabled(true);
            binding.btnNext.setBackgroundResource(R.color.colorPrimary);
        });
        binding.btnNext.setOnClickListener(view -> {
            if (adapter.positionClick < 0) return;
            String holiday = new Gson().toJson(adapter.getItems(adapter.positionClick));
            chooseRecipient.launch(new Intent(this, GiftRecipientInfoActivity.class).putExtra("holidayJson", holiday));
        });
    }
}
