package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityInvestDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.profit.adapter.MoneyValueAdapter;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;

public final class InvestDetailActivity extends BaseActivity<ActivityInvestDetailBinding> {
    private final ActivityResultLauncher<Intent> payment = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public InvestDetailActivity() {
        super(ActivityInvestDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        Intent args = getIntent();
        SelectProjectTypeEnum type = args.getSerializableExtra("selectProjectType") instanceof SelectProjectTypeEnum selected
                ? selected : SelectProjectTypeEnum.PLANTED;
        boolean gift = type == SelectProjectTypeEnum.TREE_GIFT;
        initViewTopBar(gift ? "Thanh toán quà tặng" : "Chi tiết tài trợ");
        Gson gson = new Gson();
        PackageInvestModel.Data item = gson.fromJson(args.getStringExtra("itemPackageInvest"), PackageInvestModel.Data.class);
        TransactionTreeRequestModel request = gson.fromJson(args.getStringExtra("requestTransaction"), TransactionTreeRequestModel.class);
        if (request == null || item == null) {
            finish();
            return;
        }
        if (gift) {
            binding.tvTypeInvest.setText("Dịp tặng");
            binding.tvTitleProfitYear.setText("Quà tặng tăng trưởng theo từng năm");
            binding.viewProfit.setVisibility(View.GONE);
        }
        MoneyValueAdapter rows = new MoneyValueAdapter();
        rows.setRecyclerView(binding.rvValueOfYear, null, RecyclerView.VERTICAL);
        rows.setLoadData(null, page -> LifecycleRequests.subscribeUntilDestroy(repository.onGetProfit(request.count_tree, request.tree_id),
                this, LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        rows.setItems(response.data.estimate, 0);
                        setDataChart(binding.chartMoney, response.data.estimate);
                    });
                }));
        String project = args.getStringExtra("projectName");
        int packs = request.package_quantities.values().stream().mapToInt(Integer::intValue).sum();
        binding.tvProjectName.setText(project);
        binding.tvPackageName.setText(item.title + " · " + packs + " gói");
        binding.tvTotalMoney.setText(money(request.total + request.saleoff));
        binding.tvDiscount.setText(money(request.saleoff));
        binding.tvPayment.setText(money(request.total));
        binding.tvCountTree.setText(DisplayFormats.formatNumber(request.count_tree) + " cây");
        binding.tvTypeTree.setText(request.treeName);
        binding.tvProfit.setText("Giá trị tăng trưởng ước tính gỗ cây " + request.treeName);
        binding.btnVerify.setOnClickListener(view -> payment.launch(new Intent(this, PaymentActivity.class)
                .putExtra("transactionTree", args.getStringExtra("transactionTree"))
                .putExtra("totalMoneyPayment", request.total).putExtra("projectName", project)
                .putExtra("selectProjectType", type)));
    }

    private String money(long amount) {
        return DisplayFormats.formatGroupedNumber(amount, ".") + " vnđ";
    }
}
