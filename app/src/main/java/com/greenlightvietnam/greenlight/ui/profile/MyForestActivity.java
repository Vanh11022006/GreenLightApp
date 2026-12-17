package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Space;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.data.model.profile.ForestProject;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityMyForestBinding;
import com.greenlightvietnam.greenlight.databinding.DialogForestProjectBinding;
import com.greenlightvietnam.greenlight.databinding.ItemForestProfitBinding;
import com.greenlightvietnam.greenlight.databinding.ItemMyForestBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.ui.home.project.ProjectActivity;
import com.greenlightvietnam.greenlight.ui.profile.adapter.TotalInvestmentAdapter;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.DigitalCertificateActivity;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MyForestActivity extends BaseActivity<ActivityMyForestBinding> {
    private final TotalInvestmentAdapter statsAdapter = new TotalInvestmentAdapter();
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private int loadVersion;
    private boolean initializedStats;

    public MyForestActivity() {
        super(ActivityMyForestBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.forest_title));
        binding.rvTotalInvestment.setAdapter(statsAdapter);
        binding.btnForestRetry.setOnClickListener(view -> loadForest());
        binding.btnPlantTrees.setOnClickListener(view -> startActivity(new Intent(this, ProjectActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadForest();
    }

    private void loadForest() {
        int requested = ++loadVersion;
        binding.btnForestRetry.setVisibility(View.GONE);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onForest(), this, LoadingType.NOT, observer -> {
            observer.onNext(forest -> {
                if (requested == loadVersion) showForest(forest);
            });
            observer.onError((message, code, type) -> {
                if (requested == loadVersion) {
                    binding.tvForestProfitNote.setText(R.string.forest_load_error);
                    binding.btnForestRetry.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private void showForest(ForestModel forest) {
        List<ForestModel.Data.Stati> stats = forest.data.statis;
        statsAdapter.setItems(new ArrayList<>(stats.subList(0, Math.min(3, stats.size()))), 0);
        if (!initializedStats && stats.size() > 1) {
            initializedStats = true;
            binding.rvTotalInvestment.post(() -> binding.rvTotalInvestment.scrollToPosition(1));
        }
        showSummary(forest.data.profit, forest.list_history.stream().noneMatch(this::isFunded));
        drawProjects(ForestProject.groupByProject(forest.list_history));
    }

    private void showSummary(ForestModel.ProfitSummary profit, boolean empty) {
        if (BuildConfig.SHARED_SERVER) {
            ((View) binding.tvForestProfitAmount.getParent()).setVisibility(View.GONE);
            return;
        }
        binding.tvForestProfitAmount.setVisibility(profit != null && profit.countedOrders > 0 ? View.VISIBLE : View.GONE);
        binding.tvForestProfitAmount.setText(money(profit == null ? 0 : profit.total));
        if (empty) binding.tvForestProfitNote.setText(R.string.forest_no_completed);
        else if (profit == null) binding.tvForestProfitNote.setText(R.string.forest_profit_unavailable);
        else binding.tvForestProfitNote.setText(getString(R.string.forest_profit_basis, displayDate(profit.asOf)));

        List<String> warnings = new ArrayList<>();
        if (profit != null && !empty) {
            String counted = getString(R.string.forest_counted_orders, profit.countedOrders);
            warnings.add(profit.missingCompletionOrders > 0
                    ? getString(R.string.forest_counted_and_missing, counted, profit.missingCompletionOrders)
                    : counted);
        }
        if (profit != null && profit.missingPaymentOrders > 0) {
            warnings.add(getString(R.string.forest_missing_payments, profit.missingPaymentOrders));
        }
        binding.tvForestProfitWarning.setText(String.join("\n", warnings));
        binding.tvForestProfitWarning.setVisibility(warnings.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tvForestProfitAssumption.setVisibility(profit != null && !empty ? View.VISIBLE : View.GONE);
    }

    private void drawProjects(List<ForestProject> projects) {
        long total = projects.stream().mapToLong(project -> project.trees).sum();
        binding.tvForestMapSummary.setText(getString(R.string.forest_map_summary,
                numbers.format(projects.size()), numbers.format(total)));
        binding.tvForestMapSummary.setVisibility(View.VISIBLE);
        binding.forestTrees.setVisibility(projects.isEmpty() ? View.GONE : View.VISIBLE);
        binding.forestTrees.removeAllViews();
        for (int start = 0; start < projects.size(); start += 2) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            addProjectTile(line, projects.get(start));
            if (start + 1 < projects.size()) {
                addProjectTile(line, projects.get(start + 1));
            } else {
                line.addView(new Space(this), new LinearLayout.LayoutParams(0, 0, 1));
            }
            binding.forestTrees.addView(line);
        }
    }

    private void addProjectTile(LinearLayout line, ForestProject project) {
        ItemMyForestBinding tile = ItemMyForestBinding.inflate(getLayoutInflater(), line, false);
        tile.tvForestTileProject.setText(projectName(project));
        tile.tvQuantityTree.setText(getString(R.string.forest_tree_count, numbers.format(project.trees)));
        tile.getRoot().setContentDescription(tile.tvForestTileProject.getText() + " · " + tile.tvQuantityTree.getText());
        tile.getRoot().setOnClickListener(view -> showProject(project));
        line.addView(tile.getRoot(), new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void showProject(ForestProject project) {
        DialogForestProjectBinding sheet = DialogForestProjectBinding.inflate(getLayoutInflater());
        String name = projectName(project);
        sheet.tvForestSheetProject.setText(name);
        sheet.tvForestSheetTotal.setText(getString(R.string.forest_project_total, numbers.format(project.trees)));
        sheet.tvForestSheetFunded.setText(getString(R.string.forest_project_funded, numbers.format(project.fundedTrees)));
        sheet.tvForestSheetGifts.setText(getString(R.string.forest_project_gifts, numbers.format(project.giftTrees)));
        sheet.tvForestSheetSeeds.setText(getString(R.string.forest_project_seeds, numbers.format(project.seedTrees)));
        for (ForestModel.History item : project.orders) addOrder(sheet.forestProjectOrders, item, name);
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(sheet.getRoot());
        dialog.setOnShowListener(ignored -> dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED));
        dialog.show();
    }

    private void addOrder(LinearLayout container, ForestModel.History item, String projectName) {
        ItemForestProfitBinding row = ItemForestProfitBinding.inflate(getLayoutInflater(), container, false);
        int type = item.received_gift ? R.string.forest_gift_label
                : item.seed_cost > 0 ? R.string.forest_seed_label : R.string.forest_funded_label;
        String code = item.id.substring(0, Math.min(8, item.id.length())).toUpperCase(Locale.ROOT);
        row.tvForestOrderProject.setText(getString(type) + " · #" + code);
        row.tvForestOrderPack.setText(getString(R.string.forest_pack_and_count,
                item.packs == null ? "" : item.packs, item.count_tree));
        boolean funded = isFunded(item);
        row.tvForestOrderProfit.setVisibility(funded ? View.VISIBLE : View.GONE);
        row.tvForestOrderProfit.setText(funded ? orderProfitLine(item.profit) : "");
        row.btnForestCalculation.setVisibility(funded && item.profit != null ? View.VISIBLE : View.GONE);
        row.btnForestCalculation.setOnClickListener(view -> {
            if (item.profit != null) showCalculation(item.profit);
        });
        row.btnForestOrderDetail.setOnClickListener(view -> startActivity(new Intent(this, NotificationDetailActivity.class)
                .putExtra("registrationId", item.id)));
        boolean hasCertificate = item.certification != null && !item.certification.trim().isEmpty();
        row.btnForestOrderCertificate.setVisibility(hasCertificate ? View.VISIBLE : View.GONE);
        row.btnForestOrderCertificate.setOnClickListener(view -> startActivity(new Intent(this, DigitalCertificateActivity.class)
                .putExtra("certification", item.certification).putExtra("projectName", projectName).putExtra("isView", true)));
        container.addView(row.getRoot());
    }

    private boolean isFunded(ForestModel.History item) {
        return !item.received_gift && item.seed_cost == 0;
    }

    private String projectName(ForestProject project) {
        return project.title == null ? getString(R.string.forest_unnamed_project) : project.title;
    }

    private String orderProfitLine(ForestModel.ProfitDetail detail) {
        if (detail == null) return getString(R.string.forest_profit_unavailable);
        if (detail.completedOn == null) return getString(R.string.forest_no_completion_date);
        if (detail.amount == null) return getString(R.string.forest_no_payment);
        return getString(R.string.forest_order_profit_line, money(detail.amount), displayDate(detail.completedOn));
    }

    private void showCalculation(ForestModel.ProfitDetail detail) {
        String pending = getString(R.string.forest_unknown_value);
        List<String> rows = new ArrayList<>();
        rows.add(getString(R.string.forest_calc_paid, detail.paidAmount == null ? pending : money(detail.paidAmount)));
        rows.add(getString(R.string.forest_calc_completed, detail.completedOn == null ? pending : displayDate(detail.completedOn)));
        rows.add(getString(R.string.forest_calc_days, detail.days == null ? pending : numbers.format(detail.days)));
        rows.add(getString(R.string.forest_calc_profit, detail.amount == null ? pending : money(detail.amount)));
        if (detail.amount == null) rows.add(orderProfitLine(detail));
        new AlertDialog.Builder(this).setTitle(R.string.forest_profit_calculation)
                .setMessage(String.join("\n\n", rows)).setPositiveButton(R.string.forest_close, null).show();
    }

    private String money(long amount) {
        return numbers.format(amount) + " ₫";
    }

    private String displayDate(String date) {
        return LocalDate.parse(date).format(dateFormat);
    }
}
