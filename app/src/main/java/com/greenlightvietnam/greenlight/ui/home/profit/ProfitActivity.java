package com.greenlightvietnam.greenlight.ui.home.profit;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.TextKeyListener;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.databinding.ActivityProfitBinding;
import com.greenlightvietnam.greenlight.databinding.ItemMoneyValueBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class ProfitActivity extends BaseActivity<ActivityProfitBinding> {
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    private Disposable catalogRequest;
    private Disposable estimateRequest;
    private TreeModel.Data selectedTree;
    private boolean catalogFailed;

    public ProfitActivity() {
        super(ActivityProfitBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.profit_title));
        isAutoCheckHiderKeyboard = false;
        binding.edtCount.setKeyListener(TextKeyListener.getInstance());
        binding.edtCount.setRawInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        binding.edtCount.setText(savedInstanceState == null ? "1" : savedInstanceState.getString("profitCount", "1"));
        binding.edtCount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) { updateEstimate(); }
        });
        binding.btnMinus.setOnClickListener(view -> stepCount(-1));
        binding.btnPlus.setOnClickListener(view -> stepCount(1));
        binding.btnRetryEstimate.setOnClickListener(view -> {
            if (catalogFailed) loadTrees();
            else updateEstimate();
        });
        binding.btnRegisterInfo.setOnClickListener(view -> {
            setResult(RESULT_OK, new Intent().putExtra("code", Defaults.PROFIT_FINISH_ACTIVITY));
            Keyboard.hideSoftKeyboard(this);
            finish();
        });
        loadTrees();
    }

    private void loadTrees() {
        catalogFailed = false;
        binding.spTree.setEnabled(false);
        updateEstimate();
        if (catalogRequest != null) catalogRequest.dispose();
        catalogRequest = repository.onGetTree().subscribeOn(Schedulers.io())
                .map(response -> {
                    if (response.error || response.data.isEmpty()) throw new IllegalStateException("Catalog is empty");
                    return response.data;
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::showTrees, error -> {
                    catalogFailed = true;
                    updateEstimate();
                });
    }

    private void showTrees(List<TreeModel.Data> trees) {
        String savedTree = savedInstanceState == null ? null : savedInstanceState.getString("profitTree");
        int initial = 0;
        List<String> names = new ArrayList<>(trees.size());
        for (int i = 0; i < trees.size(); i++) {
            TreeModel.Data tree = trees.get(i);
            names.add(tree.name);
            if (tree.id.equals(savedTree)) initial = i;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spTree.setAdapter(adapter);
        binding.spTree.setSelection(initial, false);
        binding.spTree.setEnabled(true);
        binding.spTree.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> parent) { }
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TreeModel.Data tree = trees.get(position);
                if (!tree.equals(selectedTree)) selectTree(tree);
            }
        });
        selectTree(trees.get(initial));
    }

    private void selectTree(TreeModel.Data tree) {
        selectedTree = tree;
        binding.tvUnitPrice.setText(getString(R.string.profit_unit_price, tree.name, money(tree.price)));
        updateEstimate();
    }

    private void stepCount(int step) {
        int count = treeCount(binding.edtCount.getText().toString());
        if (count < 1 || count > Defaults.MAX_PROFIT_TREE_COUNT) return;
        int next = count + step;
        if (next >= 1 && next <= Defaults.MAX_PROFIT_TREE_COUNT) {
            binding.edtCount.setText(String.valueOf(next));
            binding.edtCount.setSelection(binding.edtCount.length());
        }
    }

    private void updateEstimate() {
        if (estimateRequest != null) estimateRequest.dispose();
        binding.profitResult.setVisibility(View.GONE);
        binding.profitBreakdown.setVisibility(View.GONE);
        binding.btnRetryEstimate.setVisibility(View.GONE);
        binding.tvEstimateStatus.setVisibility(View.GONE);

        String input = binding.edtCount.getText().toString();
        int count = treeCount(input);
        boolean valid = count >= 1 && count <= Defaults.MAX_PROFIT_TREE_COUNT;
        setCountButton(binding.btnMinus, valid && count > 1);
        setCountButton(binding.btnPlus, valid && count < Defaults.MAX_PROFIT_TREE_COUNT);
        String guide = "";
        if (input.isEmpty()) {
            guide = getString(R.string.profit_count_prompt);
        } else if (count <= 0) {
            guide = getString(R.string.profit_count_invalid);
        } else if (!valid) {
            guide = getString(R.string.profit_count_max, numbers.format(Defaults.MAX_PROFIT_TREE_COUNT));
        }
        binding.tvCountHelp.setText(guide);
        binding.tvCountHelp.setVisibility(valid ? View.GONE : View.VISIBLE);
        binding.tvCountHelp.setTextColor(getColor(input.isEmpty() ? R.color.textGreyDark : R.color.errorNotification));
        if (catalogFailed) {
            showStatus(R.string.profit_catalog_error, true);
        } else if (valid) {
            if (selectedTree == null) showStatus(R.string.profit_catalog_loading, false);
            else requestEstimate(selectedTree, count);
        }
    }

    private int treeCount(String input) {
        int count = 0;
        for (int i = 0; i < input.length(); i++) {
            char digit = input.charAt(i);
            if (digit < '0' || digit > '9') return -1;
            if (count <= Defaults.MAX_PROFIT_TREE_COUNT) count = count * 10 + digit - '0';
        }
        return count;
    }

    private void setCountButton(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.4f);
    }

    private void requestEstimate(TreeModel.Data tree, int count) {
        showStatus(R.string.profit_loading, false);
        estimateRequest = Single.timer(300, TimeUnit.MILLISECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(ignored -> {
                    binding.tvTotalMoney.setText(money(tree.price * count));
                    binding.profitOutcome.setVisibility(View.GONE);
                    binding.profitResult.setVisibility(View.VISIBLE);
                    return repository.onGetProfit(count, tree.id).subscribeOn(Schedulers.io());
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(response -> {
                    List<ProfitModel.Data.Estimate> estimates = response.data == null ? null : response.data.estimate;
                    if (!response.error && estimates != null && estimates.size() == 5
                            && estimates.stream().allMatch(year -> Double.isFinite(year.total))) {
                        showEstimate(estimates);
                    } else {
                        showStatus(R.string.profit_load_error, true);
                    }
                }, error -> showStatus(R.string.profit_load_error, true));
    }

    private void showStatus(int text, boolean retry) {
        binding.tvEstimateStatus.setText(text);
        binding.tvEstimateStatus.setVisibility(View.VISIBLE);
        binding.btnRetryEstimate.setVisibility(retry ? View.VISIBLE : View.GONE);
    }

    private void showEstimate(List<ProfitModel.Data.Estimate> estimates) {
        binding.tvEstimateStatus.setVisibility(View.GONE);
        binding.tvProfitMoney.setText(money(Math.round(estimates.get(estimates.size() - 1).total)));
        binding.profitOutcome.setVisibility(View.VISIBLE);
        binding.yearRows.removeAllViews();
        for (ProfitModel.Data.Estimate year : estimates) {
            ItemMoneyValueBinding row = ItemMoneyValueBinding.inflate(getLayoutInflater(), binding.yearRows, false);
            row.tvYear.setText(year.label);
            row.tvTotalMoney.setText(money(Math.round(year.total)));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = (int) (12 * getResources().getDisplayMetrics().density);
            binding.yearRows.addView(row.getRoot(), params);
        }
        binding.profitBreakdown.setVisibility(View.VISIBLE);
        setDataChart(binding.chartProfit, estimates);
    }

    private String money(long value) {
        return numbers.format(value) + " ₫";
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putString("profitTree", selectedTree == null ? null : selectedTree.id);
        state.putString("profitCount", binding.edtCount.getText().toString());
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        if (catalogRequest != null) catalogRequest.dispose();
        if (estimateRequest != null) estimateRequest.dispose();
        super.onDestroy();
    }
}
