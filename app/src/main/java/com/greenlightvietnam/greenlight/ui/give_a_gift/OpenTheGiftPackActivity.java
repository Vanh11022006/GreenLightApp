package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import android.widget.Toast;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.data.model.request.GiftRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityOpenTheGiftPackBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.give_a_gift.adapter.GiftInfoAdapter;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import org.greenrobot.eventbus.EventBus;

public final class OpenTheGiftPackActivity extends BaseActivity<ActivityOpenTheGiftPackBinding> {
    public OpenTheGiftPackActivity() {
        super(ActivityOpenTheGiftPackBinding::inflate);
    }

    @Override
    public void onCreate() {
        CheckGiftModel gift = new Gson().fromJson(getIntent().getStringExtra("checkGift"), CheckGiftModel.class);
        if (gift == null || gift.user == null) {
            finish();
            return;
        }
        ActivityActions.setTransparentActivity(this);
        binding.btnClose.setOnClickListener(view -> finish());
        String avatar = AppLayerManager.getInstance().profileUser.user.avatar;
        if (!avatar.isEmpty()) {
            ImageExt.setImage(this, binding.imvAvatar, avatar, R.drawable.ic_user_empty);
        }
        GiftInfoAdapter adapter = new GiftInfoAdapter(gift);
        adapter.setCountItemTest(2);
        binding.rvInfoGift.setAdapter(adapter);
        if (gift.user.opened) showReceivedGift(gift.user.id);
        else receiveGift(gift.user.id);
    }

    private void receiveGift(String id) {
        binding.btnNext.setText("Đang nhận quà…");
        binding.btnNext.setEnabled(false);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onUpdateGift(new GiftRequestModel(id)),
                this, LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        EventBus.getDefault().post(Defaults.NOTIFY_CONTRACT_GIFT);
                        showReceivedGift(id);
                    });
                    observer.onError((message, code, type) -> {
                        String error = message.trim().isEmpty() ? "Chưa nhận được quà. Vui lòng thử lại." : message;
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        binding.btnNext.setText("Thử nhận lại");
                        binding.btnNext.setEnabled(true);
                        binding.btnNext.setOnClickListener(view -> receiveGift(id));
                    });
                });
    }

    private void showReceivedGift(String id) {
        binding.btnNext.setText("Xem chi tiết đăng ký");
        binding.btnNext.setEnabled(true);
        binding.btnNext.setOnClickListener(view -> startActivity(new Intent(this, NotificationDetailActivity.class)
                .putExtra("registrationId", id)));
    }
}
