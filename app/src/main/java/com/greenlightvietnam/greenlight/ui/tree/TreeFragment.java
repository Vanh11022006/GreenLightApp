package com.greenlightvietnam.greenlight.ui.tree;

import android.content.Intent;
import android.view.View;
import androidx.annotation.NonNull;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.profit.TransactionCacheModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.FragmentTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;
import com.greenlightvietnam.greenlight.ui.tree.adapter.InvestmentPackageTreeAdapter;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.PackageDetailsActivity;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.PaymentActivity;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import androidx.recyclerview.widget.RecyclerView;

public final class TreeFragment extends BaseFragment<FragmentTreeBinding> {
    private final InvestmentPackageTreeAdapter adapter = new InvestmentPackageTreeAdapter();
    private final Gson gson = new Gson();

    public TreeFragment() {
        super(FragmentTreeBinding::inflate);
    }

    @Override
    public void onCreate() {
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        adapter.setRecyclerView(binding.rvTabTreeList, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> openPackage(item));
        LifecycleRequests.subscribeUntilDestroy(repository.onGetPackageInvest(), requireContext(), LoadingType.SHOW_SHADOW,
                observer -> {
                    observer.onNext(response -> {
                        adapter.setItems(response.data, 0);
                    });
                });
    }

    private void openPackage(PackageInvestModel.Data item) {
        if (item.isHide) return;
        checkTransactionCache();
        String json = SharePreferencesManager.getInstance().getValue(SPKeyEnum.TRANSACTION_CACHE, "");
        if (!json.isEmpty()) {
            TransactionCacheModel cache = gson.fromJson(json, TransactionCacheModel.class);
            startActivity(new Intent(requireContext(), PaymentActivity.class)
                    .putExtra("transactionTree", gson.toJson(cache.transactionTree))
                    .putExtra("totalMoneyPayment", cache.totalMoneyPayment)
                    .putExtra("projectName", cache.projectName)
                    .putExtra("selectProjectType", cache.selectProjectType));
        } else {
            startActivity(new Intent(requireContext(), PackageDetailsActivity.class)
                    .putExtra("itemPackageInvest", gson.toJson(item)));
        }
    }
}
