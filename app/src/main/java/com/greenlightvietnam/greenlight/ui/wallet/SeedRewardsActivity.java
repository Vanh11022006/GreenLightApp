package com.greenlightvietnam.greenlight.ui.wallet;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedStatusModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySeedRewardsBinding;
import com.greenlightvietnam.greenlight.databinding.ItemSeedDayBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import io.reactivex.rxjava3.core.Single;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;

public final class SeedRewardsActivity extends BaseActivity<ActivitySeedRewardsBinding> {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    private final Handler dayChangeHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshAtDayChange = this::refreshForNewDay;
    private SeedStatusModel.Status status;
    private boolean loading;

    public SeedRewardsActivity() {
        super(ActivitySeedRewardsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Điểm danh hằng ngày", null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load(false);
        scheduleDayChange();
    }

    @Override
    protected void onPause() {
        dayChangeHandler.removeCallbacks(refreshAtDayChange);
        super.onPause();
    }

    private void refreshForNewDay() {
        if (loading) {
            dayChangeHandler.postDelayed(refreshAtDayChange, 1000);
            return;
        }
        load(false);
        scheduleDayChange();
    }

    private void scheduleDayChange() {
        var now = ZonedDateTime.now(VIETNAM);
        var nextDay = now.toLocalDate().plusDays(1).atStartOfDay(VIETNAM);
        dayChangeHandler.postDelayed(refreshAtDayChange, Duration.between(now, nextDay).toMillis() + 1);
    }

    private void load(boolean checkIn) {
        if (loading) return;
        loading = true;
        var binding = getBinding();
        binding.btnCheckIn.setEnabled(false);
        if (checkIn || status == null) {
            binding.tvCheckInStatus.setText(checkIn ? "Đang ghi nhận điểm danh…" : "Đang tải điểm Seed…");
        }
        Single<SeedStatusModel> request = checkIn ? getRepository().onSeedCheckIn() : getRepository().onSeedStatus();
        LifecycleRequests.subscribeUntilDestroyNotCheckError(request, this, LoadingType.NOT, observer -> {
            observer.onNext(result -> {
                loading = false;
                status = result.data;
                showPoints();
            });
            observer.onError((message, code, type) -> {
                loading = false;
                binding.tvCheckInStatus.setText(message == null || message.isBlank() ? "Không tải được điểm Seed." : message);
                binding.btnCheckIn.setText("Thử lại");
                binding.btnCheckIn.setOnClickListener(view -> load(false));
                binding.btnCheckIn.setVisibility(View.VISIBLE);
                binding.btnCheckIn.setEnabled(true);
            });
        });
    }

    private void showPoints() {
        var binding = getBinding();
        int day = Math.max(1, Math.min(status.cycleDay, 7));
        int completed = status.checkedIn ? day : day - 1;
        int earned = status.earnedToday == null ? 0 : status.earnedToday;
        binding.seedBalance.tvSeedBalance.setText(numbers.format(status.balance) + " Seed");
        binding.tvCheckInStatus.setText(status.checkedIn
                ? "Đã nhận +" + numbers.format(earned) + " Seed hôm nay" : "Hôm nay đến lượt ngày " + day);
        binding.btnCheckIn.setText("Điểm danh hôm nay");
        binding.btnCheckIn.setOnClickListener(view -> load(true));
        binding.btnCheckIn.setVisibility(status.checkedIn ? View.GONE : View.VISIBLE);
        binding.btnCheckIn.setEnabled(!status.checkedIn);
        binding.seedDays.removeAllViews();
        for (int slot = 1; slot <= 7; slot++) {
            showDay(slot, slot <= completed, slot == day && !status.checkedIn);
        }
    }

    private void showDay(int day, boolean checked, boolean current) {
        var days = getBinding().seedDays;
        var item = ItemSeedDayBinding.inflate(getLayoutInflater(), days, false);
        boolean gift = day == 7 && !checked;
        float density = getResources().getDisplayMetrics().density;
        int green = getColor(R.color.colorPrimary);
        var background = new GradientDrawable();
        background.setCornerRadius(10 * density);
        background.setColor(checked ? green : current ? 0xFFEAF7E7 : 0xFFF1F5F1);
        if (current) background.setStroke((int) density, green);
        item.seedDayTile.setBackground(background);
        item.tvSeedDayLabel.setText("Ngày " + day);
        item.tvSeedDayValue.setVisibility(gift ? View.GONE : View.VISIBLE);
        item.ivSeedDayGift.setVisibility(gift ? View.VISIBLE : View.GONE);
        item.tvSeedDayValue.setText(checked ? "✓" : "+100");
        if (checked) item.tvSeedDayValue.setTextSize(21);
        item.tvSeedDayValue.setTextColor(checked ? Color.WHITE : getColor(R.color.textBlueDarkV2));
        String description;
        if (checked) description = "Đã điểm danh";
        else if (gift) description = current ? "Hôm nay, quà ngẫu nhiên" : "Quà ngẫu nhiên";
        else description = current ? "Hôm nay, 100 Seed" : "Chưa điểm danh, 100 Seed";
        item.getRoot().setScreenReaderFocusable(true);
        item.getRoot().setContentDescription("Ngày " + day + " · " + description);
        days.addView(item.getRoot());
    }
}
