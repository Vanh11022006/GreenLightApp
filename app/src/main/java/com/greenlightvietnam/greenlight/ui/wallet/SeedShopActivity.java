package com.greenlightvietnam.greenlight.ui.wallet;

import android.content.res.ColorStateList;
import android.content.Intent;
import android.util.Pair;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.ColorUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedOffersModel.Offer;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedRedemptionRequest;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySeedShopBinding;
import com.greenlightvietnam.greenlight.databinding.DialogSeedSpeciesBinding;
import com.greenlightvietnam.greenlight.databinding.ItemSeedOfferBinding;
import com.greenlightvietnam.greenlight.databinding.ItemSeedSpeciesBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class SeedShopActivity extends BaseActivity<ActivitySeedShopBinding> {
    public static final String PROJECT_ID = "seed_shop_project_id";
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    public SeedShopActivity() {
        super(ActivitySeedShopBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Đổi quà", null);
        if (BuildConfig.SHARED_SERVER) {
            getBinding().tvSeedShopRate.setText("100 Seed mỗi cây trước giảm. Seed là điểm nội bộ.");
        }
        getBinding().btnRetryShop.setOnClickListener(view -> load());
        load();
    }

    private void load() {
        var binding = getBinding();
        binding.seedOfferList.removeAllViews();
        binding.tvShopStatus.setText("Đang tải gói cây…");
        binding.tvShopStatus.setVisibility(View.VISIBLE);
        binding.btnRetryShop.setVisibility(View.GONE);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(getRepository().onSeedStatus(), this, LoadingType.NOT, observer -> {
            observer.onNext(status -> {
                binding.seedBalance.tvSeedBalance.setText(numbers.format(status.data.balance) + " Seed");
                loadOffers(status.data.balance);
            });
            observer.onError((message, code, type) -> {
                showLoadError(message);
            });
        });
    }

    private void loadOffers(long balance) {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(getRepository().onSeedOffers(), this, LoadingType.NOT, observer -> {
            observer.onNext(result -> {
                String project = getIntent().getStringExtra(PROJECT_ID);
                showOffers(balance, project == null ? result.data
                        : result.data.stream().filter(offer -> project.equals(offer.projectId)).collect(Collectors.toList()));
            });
            observer.onError((message, code, type) -> {
                showLoadError(message);
            });
        });
    }

    private void showLoadError(String message) {
        var binding = getBinding();
        binding.tvShopStatus.setText(message.trim().isEmpty() ? "Không tải được danh sách quà." : message);
        binding.tvShopStatus.setVisibility(View.VISIBLE);
        binding.btnRetryShop.setVisibility(View.VISIBLE);
    }

    private void showOffers(long balance, List<Offer> offers) {
        var binding = getBinding();
        binding.tvShopStatus.setText("Hiện chưa có gói cây để đổi.");
        binding.tvShopStatus.setVisibility(offers.isEmpty() ? View.VISIBLE : View.GONE);
        Map<Pair<String, String>, List<Offer>> packs = new LinkedHashMap<>();
        for (Offer offer : offers) {
            packs.computeIfAbsent(new Pair<>(offer.projectId, offer.packId), key -> new ArrayList<>()).add(offer);
        }
        for (List<Offer> choices : packs.values()) {
            showPack(choices, balance);
        }
    }

    private void showPack(List<Offer> choices, long balance) {
        var list = getBinding().seedOfferList;
        Offer pack = choices.get(0);
        int low = pack.points;
        int high = pack.points;
        for (Offer choice : choices) {
            low = Math.min(low, choice.points);
            high = Math.max(high, choice.points);
        }
        String price = low == high ? numbers.format(low) : numbers.format(low) + "–" + numbers.format(high);
        var card = ItemSeedOfferBinding.inflate(getLayoutInflater(), list, false);
        card.tvSeedPackName.setText(pack.pack);
        card.tvSeedPackProject.setText(pack.project);
        card.tvSeedPackPrice.setText(price + " Seed");
        card.tvSeedPackShortfall.setVisibility(balance < low ? View.VISIBLE : View.GONE);
        if (balance < low) card.tvSeedPackShortfall.setText("Cần thêm " + numbers.format(low - balance) + " Seed");
        card.btnSeedPackSpecies.setOnClickListener(view -> chooseSpecies(choices, balance));
        list.addView(card.getRoot());
    }

    private void chooseSpecies(List<Offer> choices, long balance) {
        var picker = DialogSeedSpeciesBinding.inflate(getLayoutInflater());
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(picker.getRoot());
        Offer pack = choices.get(0);
        picker.tvSpeciesPack.setText(pack.pack + " · " + pack.project);
        picker.tvSpeciesBalance.setText("Số dư " + numbers.format(balance) + " Seed");
        picker.btnCloseSpecies.setOnClickListener(view -> dialog.dismiss());

        int green = getColor(R.color.colorPrimary);
        int white = getColor(R.color.white);
        int selectedBackground = ColorUtils.blendARGB(white, green, 0.09f);
        ColorStateList stroke = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{green, ColorUtils.blendARGB(white, green, 0.19f)});

        List<MaterialCardView> cards = new ArrayList<>(choices.size());
        for (Offer offer : choices) {
            var row = ItemSeedSpeciesBinding.inflate(getLayoutInflater(), picker.speciesList, false);
            MaterialCardView card = row.getRoot();
            card.setStrokeColor(stroke);
            row.tvSpeciesName.setText(offer.tree);
            row.tvSpeciesPrice.setText(numbers.format(offer.points) + " Seed");
            card.setOnClickListener(view -> {
                for (MaterialCardView option : cards) {
                    boolean selected = option == card;
                    option.setChecked(selected);
                    option.setCardBackgroundColor(selected ? selectedBackground : white);
                }
                long shortfall = offer.points - balance;
                picker.tvSpeciesShortfall.setVisibility(shortfall > 0 ? View.VISIBLE : View.GONE);
                if (shortfall > 0) {
                    picker.tvSpeciesShortfall.setText("Cần thêm " + numbers.format(shortfall) + " Seed để đổi loài này.");
                }
                picker.btnConfirmSpecies.setEnabled(shortfall <= 0);
                picker.btnConfirmSpecies.setOnClickListener(confirmSelection -> {
                    dialog.dismiss();
                    ApprovedKyc.require(this, getRepository(), () -> confirm(offer));
                });
            });
            cards.add(card);
            picker.speciesList.addView(card);
        }
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    private void confirm(Offer offer) {
        var request = new SeedRedemptionRequest(offer.projectId, offer.packId, offer.treeId,
                offer.points, UUID.randomUUID().toString());
        var dialog = new AlertDialog.Builder(this).setTitle("Đổi gói cây")
                .setMessage(offer.project + "\n" + offer.pack + " · " + offer.tree + "\n"
                        + numbers.format(offer.points) + " Seed"
                        + (BuildConfig.SHARED_SERVER ? "" : " · Giá trị " + numbers.format(offer.vnd) + " ₫"))
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đổi quà", null)
                .show();
        Button confirm = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        confirm.setOnClickListener(view -> {
            confirm.setEnabled(false);
            cancel.setEnabled(false);
            dialog.setCancelable(false);
            LifecycleRequests.subscribeUntilDestroyNotCheckError(getRepository().onRedeemSeed(request),
                    this, LoadingType.SHOW_SHADOW, observer -> {
                        observer.onNext(response -> {
                            dialog.dismiss();
                            load();
                            showReceipt(response.data.registrationId);
                        });
                        observer.onError((message, code, type) -> {
                            confirm.setEnabled(true);
                            cancel.setEnabled(true);
                            dialog.setCancelable(true);
                            new AlertDialog.Builder(this).setTitle("Chưa đổi được quà")
                                    .setMessage(message.trim().isEmpty() ? "Vui lòng thử lại." : message)
                                    .setNeutralButton("Tải lại gói", (errorDialog, which) -> {
                                        dialog.dismiss();
                                        load();
                                    })
                                    .setPositiveButton("Đóng", null).show();
                        });
                    });
        });
    }

    private void showReceipt(String registrationId) {
        new AlertDialog.Builder(this)
                .setTitle("Đã đổi gói cây")
                .setMessage("Đơn đổi quà đang chờ Admin duyệt.")
                .setNegativeButton("Đóng", null)
                .setPositiveButton("Xem đơn", (dialog, index) -> startActivity(
                        new Intent(this, NotificationDetailActivity.class)
                                .putExtra("registrationId", registrationId)))
                .show();
    }
}
