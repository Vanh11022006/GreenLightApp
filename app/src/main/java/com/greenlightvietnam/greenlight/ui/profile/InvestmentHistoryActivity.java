package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityInvestmentHistoryBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.ui.profile.adapter.InvestmentHistoryAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class InvestmentHistoryActivity extends BaseActivity<ActivityInvestmentHistoryBinding> {
    public InvestmentHistoryActivity() {
        super(ActivityInvestmentHistoryBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Lịch sử trồng rừng");
        InvestmentHistoryAdapter adapter = new InvestmentHistoryAdapter(this::showDetail);
        adapter.setRecyclerView(binding.rvInvestmentHistory, null, RecyclerView.VERTICAL);
        adapter.setLoadData(null, index -> LifecycleRequests.subscribeUntilDestroy(repository.onContractList(index),
                this, index, observer -> {
                    observer.onNext(model -> {
                        adapter.setItems(model.list, model.page);
                    });
                }));
    }

    private void showDetail(ContractModel.Data order) {
        startActivity(new Intent(this, NotificationDetailActivity.class).putExtra("registrationId", order._id));
    }
}
