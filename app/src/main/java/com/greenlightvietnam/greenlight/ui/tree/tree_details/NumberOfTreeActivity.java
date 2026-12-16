package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.gift.GiftModel;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.model.home.TreePackageModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.ErrorType;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityNumberOfTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter.TreePackAdapter;
import com.greenlightvietnam.greenlight.utils.ext.KeyboardVisibility;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import androidx.recyclerview.widget.RecyclerView;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.*;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatGroupedNumber;

public final class NumberOfTreeActivity extends BaseActivity<ActivityNumberOfTreeBinding> {
    private final ActivityResultLauncher<Intent> checkout = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private final Gson gson = new Gson();
    private TreePackAdapter adapter;
    private String projectId, projectName;
    private SelectProjectTypeEnum mode;
    private TreeModel.Data tree;
    private PackageInvestModel.Data investment;
    private long subtotal, discount, total;
    private int green, packages, trees;
    private boolean keyboardOpened;

    public NumberOfTreeActivity() {
        super(ActivityNumberOfTreeBinding::inflate);
    }

    @Override
    public void onCreate() {
        isAutoCheckHiderKeyboard = false;
        Intent args = getIntent();
        mode = (SelectProjectTypeEnum) args.getSerializableExtra("selectProjectType");
        if (mode == null) mode = SelectProjectTypeEnum.PLANTED;
        initViewTopBar(mode == SelectProjectTypeEnum.PLANTED ? "Trồng cây" : "Tặng quà");
        projectId = args.getStringExtra("projectId");
        projectName = args.getStringExtra("projectName");
        tree = gson.fromJson(args.getStringExtra("itemTree"), TreeModel.Data.class);
        investment = gson.fromJson(args.getStringExtra("itemPackageInvest"), PackageInvestModel.Data.class);
        if (tree == null || investment == null) {
            finish();
            return;
        }
        binding.getRoot().setOnClickListener(view -> Keyboard.hideKeyboard(this, binding.getRoot()));
        adapter = new TreePackAdapter(tree.price);
        adapter.setRecyclerView(binding.rvListTreePack, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, pack, position) -> {
            if (action != 3) Keyboard.hideKeyboard(this, binding.getRoot());
            if (action == 1) updateTotals();
            if (action == 2) applyTypedCounts();
        });
        loadPacks(null);
        binding.btnNext.setOnClickListener(view -> createOrder());
        updateTotals();
        KeyboardVisibility.observe(binding.getRoot(), () -> {
            keyboardOpened = true;
            binding.viewPayment.setVisibility(View.GONE);
        }, () -> {
            if (keyboardOpened) applyTypedCounts();
            binding.viewPayment.setVisibility(View.VISIBLE);
            keyboardOpened = false;
        });
    }

    private void loadPacks(Map<String, Integer> previous) {
        subscribeUntilDestroy(repository.onGetTreePackage(projectId), this,
                previous == null ? LoadingType.SHOW_SHADOW : LoadingType.NOT, observer -> {
                    observer.onNext(result -> {
                        if (previous != null) {
                            for (TreePackageModel.Data pack : result.data) {
                                pack.count = Math.min(previous.getOrDefault(pack._id, 0), pack.max);
                            }
                        }
                        adapter.setItems(result.data, 0);
                        if (result.data.isEmpty()) showMessage("Dự án hiện chưa có gói cây đang mở.");
                        updateTotals();
                    });
                });
    }

    private void createOrder() {
        TransactionTreeRequestModel order = new TransactionTreeRequestModel(
                packages, trees, green, investment._id, projectId, discount, total, tree.id, tree.name);
        order.package_quantities = new LinkedHashMap<>();
        for (TreePackageModel.Data pack : adapter.getItems()) {
            if (pack.count > 0) order.package_quantities.put(pack._id, pack.count);
        }
        if (mode == SelectProjectTypeEnum.TREE_GIFT) {
            order.info_send = gson.fromJson(getIntent().getStringExtra("infoSendJson"),
                    TransactionTreeRequestModel.InfoSend.class);
            if (order.info_send == null) {
                showMessage("Vui lòng quay lại và nhập người nhận quà.");
                return;
            }
            GiftModel holiday = gson.fromJson(getIntent().getStringExtra("holidayJson"), GiftModel.class);
            order.holiday_id = String.valueOf(holiday.id);
            order.give = true;
            order.timer = order.info_send.timer;
        }
        binding.btnNext.setEnabled(false);
        subscribeUntilDestroyNotCheckError(repository.onCreateTransaction(order), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(result -> {
                        binding.btnNext.setEnabled(true);
                        if (order.give && !result.transaction.gift_recorded) {
                            new AlertDialog.Builder(this).setTitle("Chưa thể gửi quà")
                                    .setMessage("Máy chủ chưa lưu được người nhận. Vui lòng cập nhật máy chủ rồi tạo lại đơn quà.")
                                    .setPositiveButton("Đóng", null).show();
                        } else {
                            checkout.launch(new Intent(this, InvestDetailActivity.class)
                                    .putExtra("selectProjectType", mode)
                                    .putExtra("requestTransaction", gson.toJson(order))
                                    .putExtra("itemPackageInvest", gson.toJson(investment))
                                    .putExtra("projectName", projectName)
                                    .putExtra("transactionTree", gson.toJson(result.transaction)));
                        }
                    });
                    observer.onError((message, code, type) -> {
                        binding.btnNext.setEnabled(true);
                        String text = message.isBlank() ? "Không tạo được đăng ký. Vui lòng thử lại." : message;
                        if (type == ErrorType.API_ERROR) {
                            new AlertDialog.Builder(this).setTitle("Kiểm tra lại gói cây").setMessage(text)
                                    .setNegativeButton("Đóng", null)
                                    .setPositiveButton("Tải lại gói", (dialog, which) ->
                                            loadPacks(order.package_quantities)).show();
                        } else {
                            showMessage(text);
                        }
                    });
                });
    }

    private void applyTypedCounts() {
        for (int index = 0; index < adapter.getItems().size(); index++) {
            RecyclerView.ViewHolder holder = binding.rvListTreePack.findViewHolderForAdapterPosition(index);
            if (holder instanceof TreePackAdapter.AdapterHolder row) {
                String text = row.binding.edtCount.getText().toString();
                if (text.isEmpty()) continue;
                TreePackageModel.Data pack = adapter.getItems().get(index);
                pack.count = parseCount(text, pack.max);
                row.binding.edtCount.clearFocus();
                row.binding.edtCount.setCursorVisible(false);
            }
        }
        adapter.notifyDataSetChanged();
        updateTotals();
    }

    static int parseCount(String text, int maximum) {
        try {
            return Math.max(0, Math.min(maximum, Integer.parseInt(text)));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private void updateTotals() {
        subtotal = discount = 0;
        packages = trees = green = 0;
        for (TreePackageModel.Data pack : adapter.getItems()) {
            if (pack.count <= 0) continue;
            long itemTotal = pack.count * tree.price * pack.tree;
            subtotal += itemTotal;
            discount += pack.sale * itemTotal / 100;
            green += pack.green;
            trees += pack.count * pack.tree;
            packages++;
        }
        total = subtotal - discount;
        binding.tvTotalMoney.setText(formatGroupedNumber(subtotal, "."));
        binding.tvDiscount.setText(formatGroupedNumber(discount, "."));
        binding.tvPayment.setText(formatGroupedNumber(total, "."));
        binding.btnNext.setEnabled(total > 0);
        binding.btnNext.setBackgroundResource(total > 0 ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
