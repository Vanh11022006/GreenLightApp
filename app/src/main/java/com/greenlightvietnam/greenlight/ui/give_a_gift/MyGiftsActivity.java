package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ItemGiftInboxBinding;
import com.greenlightvietnam.greenlight.databinding.ViewGiftInboxStateBinding;
import com.greenlightvietnam.greenlight.ui.demo.DemoFormActivity;
import java.util.Collections;
import java.util.List;

public final class MyGiftsActivity extends DemoFormActivity {
    private List<CheckGiftModel.User> gifts = Collections.emptyList();
    private int version;
    private boolean loading = true;
    private boolean failed;

    @Override
    public void onCreate() {
        render("Quà của tôi");
        TabLayout tabs = binding.adminTabs;
        int green = getColor(R.color.colorPrimary);
        int white = getColor(R.color.white);
        binding.demoFormScroll.setBackgroundColor(ColorUtils.blendARGB(white, green, 0.05f));
        tabs.setTabTextColors(getColor(R.color.textBlueDarkV2), green);
        tabs.setSelectedTabIndicatorColor(green);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText("Chưa mở"));
        tabs.addTab(tabs.newTab().setText("Đã nhận"));
        tabs.selectTab(tabs.getTabAt(savedInstanceState == null ? 0 : savedInstanceState.getInt("giftTab")));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                binding.demoFormScroll.scrollTo(0, 0);
                showGifts();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        showGifts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGifts();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putInt("giftTab", binding.adminTabs.getSelectedTabPosition());
        super.onSaveInstanceState(state);
    }

    private void loadGifts() {
        int requested = ++version;
        loading = true;
        failed = false;
        showGifts();
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onGiftInbox(), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (requested == version) {
                    loading = false;
                    gifts = response.data;
                    updateCounts();
                    showGifts();
                }
            });
            observer.onError((message, code, type) -> {
                if (requested == version) {
                    loading = false;
                    failed = true;
                    showGifts();
                }
            });
        });
    }

    private void updateCounts() {
        int opened = 0;
        for (CheckGiftModel.User gift : gifts) {
            if (gift.opened) opened++;
        }
        binding.adminTabs.getTabAt(0).setText("Chưa mở (" + (gifts.size() - opened) + ")");
        binding.adminTabs.getTabAt(1).setText("Đã nhận (" + opened + ")");
    }

    private void showGifts() {
        getContent().removeAllViews();
        if (loading) {
            label("Đang tải quà…");
            return;
        }
        if (failed) {
            showInboxState(R.string.gift_inbox_load_error, true);
            return;
        }
        boolean opened = binding.adminTabs.getSelectedTabPosition() == 1;
        for (CheckGiftModel.User gift : gifts) {
            if (gift.opened == opened) addGift(gift);
        }
        if (getContent().getChildCount() == 0) {
            showInboxState(opened ? R.string.gift_inbox_empty_received : R.string.gift_inbox_empty_new, false);
        }
    }

    private void showInboxState(int message, boolean retry) {
        var state = ViewGiftInboxStateBinding.inflate(getLayoutInflater(), getContent(), false);
        state.tvGiftInboxStatus.setText(message);
        state.btnRetryGiftInbox.setVisibility(retry ? View.VISIBLE : View.GONE);
        state.btnRetryGiftInbox.setOnClickListener(view -> loadGifts());
        getContent().addView(state.getRoot());
    }

    private void addGift(CheckGiftModel.User gift) {
        var card = ItemGiftInboxBinding.inflate(getLayoutInflater(), getContent(), false);
        card.tvGiftProject.setText(gift.project_title);
        card.tvGiftSender.setText(getString(R.string.gift_inbox_sender, gift.name));
        card.tvGiftTreeCount.setText(getString(R.string.gift_inbox_tree_count, gift.count_tree));
        card.btnGiftAction.setText(gift.opened ? R.string.gift_inbox_view : R.string.gift_inbox_open);
        if (!gift.opened) {
            int white = getColor(R.color.white);
            card.btnGiftAction.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.colorPrimary)));
            card.btnGiftAction.setStrokeWidth(0);
            card.btnGiftAction.setTextColor(white);
        }
        card.btnGiftAction.setOnClickListener(view ->
                startActivity(new Intent(this, OpenTheGiftPackActivity.class)
                        .putExtra("checkGift", new Gson().toJson(new CheckGiftModel(true, gift)))));
        getContent().addView(card.getRoot());
    }
}
