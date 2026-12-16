package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import com.google.android.material.chip.Chip;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.model.home.TreePackageModel;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.data.rest.TreePackPricing;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityAccumulationDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.profit.adapter.MoneyValueAdapter;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter.TreePackAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.utils.ext.KeyboardVisibility;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.subscribeUntilDestroy;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatGroupedNumber;

public final class AccumulationDetailActivity extends BaseActivity<ActivityAccumulationDetailBinding> {
    private static final int[] TERMS = {1, 3, 6, 12, 24, 36, 60};
    private static final int DEFAULT_TERM = 12;
    private final ActivityResultLauncher<Intent> checkout = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private final Gson gson = new Gson();
    private TreePackAdapter packs;
    private MoneyValueAdapter values;
    private PackageInvestModel.Data investment;
    private TreeModel.Data tree;
    private String projectId, projectName;
    private long discount, total;
    private int termMonths = DEFAULT_TERM;
    private int trees;
    private boolean keyboardOpened;
    private boolean creatingOrder;

    public AccumulationDetailActivity() {
        super(ActivityAccumulationDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        Intent args = getIntent();
        projectId = args.getStringExtra("projectId");
        projectName = args.getStringExtra("projectName");
        tree = gson.fromJson(args.getStringExtra("itemTree"), TreeModel.Data.class);
        investment = gson.fromJson(args.getStringExtra("itemPackageInvest"), PackageInvestModel.Data.class);
        initViewTopBar("Trồng cây");
        if (tree == null || investment == null) {
            finish();
            return;
        }
        binding.tvNameProject.setText(projectName);
        binding.tvNamePackage.setText(investment.title);
        binding.tvTypeTree.setText(tree.name);
        binding.tvAccumulationRate.setText(getString(R.string.accumulation_annual_rate,
                AccumulationEstimate.ANNUAL_RATE_PERCENT));
        packs = new TreePackAdapter(tree.price);
        packs.setRecyclerView(binding.rvListTreePack, null, RecyclerView.VERTICAL);
        packs.setOnAdapterListener((id, item, position) -> {
            if (id == 1) refreshProfit();
        });
        values = new MoneyValueAdapter();
        values.setRecyclerView(binding.rvListMoney, null, RecyclerView.VERTICAL);
        binding.btnVerify.setOnClickListener(view -> createOrder());
        setupTerms();
        refreshProfit();
        subscribeUntilDestroy(repository.onGetTreePackage(projectId), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                if (result.data.isEmpty()) {
                    Toast.makeText(this, "Dự án hiện chưa có gói cây đang mở.", Toast.LENGTH_LONG).show();
                } else {
                    TreePackageModel.Data pack = result.data.get(0);
                    int initial = savedInstanceState == null ? 1 : savedInstanceState.getInt("packCount", 1);
                    pack.count = Math.min(pack.max, initial);
                    var available = new ArrayList<TreePackageModel.Data>(1);
                    available.add(pack);
                    packs.setItems(available, 0);
                    refreshProfit();
                }
            });
        });
        KeyboardVisibility.observe(binding.getRoot(), () -> {
            keyboardOpened = true;
        }, () -> {
            if (keyboardOpened) {
                commitPackCount();
                refreshProfit();
            }
            keyboardOpened = false;
        });
    }

    private void setupTerms() {
        int initial = savedInstanceState == null ? DEFAULT_TERM : savedInstanceState.getInt("termMonths", DEFAULT_TERM);
        int green = getColor(R.color.colorPrimary);
        int white = getColor(R.color.white);
        int greenText = getColor(R.color.textBlack);
        var checkedStates = new int[][]{{android.R.attr.state_checked}, {}};
        var fill = new ColorStateList(checkedStates, new int[]{0xFFE7F4E4, white});
        var outline = new ColorStateList(checkedStates, new int[]{green, 0xFFDBEDD7});
        var ink = new ColorStateList(checkedStates, new int[]{0xFF286C1D, greenText});
        for (int months : TERMS) {
            Chip option = (Chip) getLayoutInflater().inflate(R.layout.item_accumulation_term, binding.accumulationTerms, false);
            option.setId(View.generateViewId());
            option.setTag(months);
            option.setText(termLabel(months));
            option.setChipBackgroundColor(fill);
            option.setChipStrokeColor(outline);
            option.setTextColor(ink);
            binding.accumulationTerms.addView(option);
            if (months == initial) {
                binding.accumulationTerms.check(option.getId());
                termMonths = months;
            }
        }
        binding.accumulationTerms.setOnCheckedStateChangeListener((group, checked) -> {
            if (!checked.isEmpty()) {
                termMonths = (int) group.findViewById(checked.get(0)).getTag();
                if (keyboardOpened) commitPackCount();
                refreshProfit();
            }
        });
    }

    private void commitPackCount() {
        if (packs.getItems().isEmpty()) return;
        TreePackageModel.Data pack = packs.getItems().get(0);
        RecyclerView.ViewHolder holder = binding.rvListTreePack.findViewHolderForAdapterPosition(0);
        if (holder instanceof TreePackAdapter.AdapterHolder row) {
            String count = row.binding.edtCount.getText().toString();
            int next = NumberOfTreeActivity.parseCount(count, pack.max);
            if (next != pack.count) pack.count = next;
        }
    }

    private void refreshProfit() {
        long subtotal = 0;
        trees = 0;
        total = 0;
        if (!packs.getItems().isEmpty()) {
            TreePackageModel.Data pack = packs.getItems().get(0);
            trees = pack.count * pack.tree;
            subtotal = trees * tree.price;
            total = TreePackPricing.discountedTreePackPrice(tree.price, trees, pack.sale);
        }
        discount = subtotal - total;
        binding.tvTotalMoney.setText(money(subtotal));
        binding.tvDiscount.setText(money(discount));
        binding.tvPayment.setText(money(total));
        binding.tvCountTree.setText(trees + " cây");
        binding.btnVerify.setEnabled(trees > 0 && !creatingOrder);
        binding.tvAccumulationTerm.setText(getString(R.string.accumulation_profit_after, termLabel(termMonths)));
        long profit = AccumulationEstimate.profit(total, termMonths);
        binding.tvAccumulationPrincipal.setText(money(total));
        binding.tvAccumulationProfit.setText(money(profit));
        binding.tvAccumulationTotal.setText(money(total + profit));
        binding.accumulationBreakdown.setVisibility(trees > 0 ? View.VISIBLE : View.GONE);
        if (trees <= 0) return;

        int step = termMonths > 12 ? 12 : termMonths == 12 ? 3 : termMonths == 6 ? 2 : 1;
        List<ProfitModel.Data.Estimate> milestones = new ArrayList<>();
        for (int month = step; month <= termMonths; month += step) {
            milestones.add(new ProfitModel.Data.Estimate(termLabel(month), AccumulationEstimate.profit(total, month)));
        }
        values.setItems(milestones, 0);
        binding.chartProfit.setVisibility(milestones.size() > 1 ? View.VISIBLE : View.GONE);
        if (milestones.size() > 1) setDataChart(binding.chartProfit, milestones);
    }

    private String termLabel(int months) {
        return months % 12 == 0 ? getString(R.string.accumulation_term_years, months / 12)
                : getString(R.string.accumulation_term_months, months);
    }

    private String money(long amount) {
        return formatGroupedNumber(amount, ".") + " ₫";
    }

    private void createOrder() {
        if (packs.getItems().isEmpty() || creatingOrder) return;
        if (keyboardOpened) commitPackCount();
        refreshProfit();
        if (trees <= 0) return;
        TreePackageModel.Data pack = packs.getItems().get(0);
        TransactionTreeRequestModel order = new TransactionTreeRequestModel(
                1, trees, pack.green, investment._id, projectId, discount, total, tree.id, tree.name);
        order.package_quantities = Collections.singletonMap(pack._id, pack.count);
        creatingOrder = true;
        binding.btnVerify.setEnabled(false);
        subscribeUntilDestroy(repository.onCreateTransaction(order), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(result -> {
                creatingOrder = false;
                binding.btnVerify.setEnabled(true);
                checkout.launch(new Intent(this, PaymentActivity.class)
                        .putExtra("transactionTree", gson.toJson(result.transaction))
                        .putExtra("totalMoneyPayment", order.total)
                        .putExtra("projectName", projectName)
                        .putExtra("selectProjectType", SelectProjectTypeEnum.PLANTED));
            });
            observer.onError((message, code, type) -> {
                creatingOrder = false;
                refreshProfit();
            });
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putInt("termMonths", termMonths);
        if (packs != null && !packs.getItems().isEmpty()) {
            if (keyboardOpened) commitPackCount();
            state.putInt("packCount", packs.getItems().get(0).count);
        }
        super.onSaveInstanceState(state);
    }
}
