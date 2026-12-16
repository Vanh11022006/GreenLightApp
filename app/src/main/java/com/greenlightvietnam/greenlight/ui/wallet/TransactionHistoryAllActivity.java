package com.greenlightvietnam.greenlight.ui.wallet;

import android.view.View;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.FragmentTransactionHistoryTabBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.wallet.adapter.TransactionHistoryAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class TransactionHistoryAllActivity extends BaseActivity<FragmentTransactionHistoryTabBinding> {
    private TransactionHistoryAdapter adapter;
    private WalletTypeEnum type = WalletTypeEnum.MONEY;
    private String start = "";
    private String end = "";

    public TransactionHistoryAllActivity() {
        super(FragmentTransactionHistoryTabBinding::inflate);
    }

    @Override
    public void onCreate() {
        if (getIntent().getSerializableExtra("typeEnum") instanceof WalletTypeEnum walletType) type = walletType;
        binding.btnMoreTransactionHistory.setVisibility(View.GONE);
        binding.includeViewEmpty.tvContent.setText("Lịch sử giao dịch trống!");
        setupWallet(type);
        binding.btnFilter.setOnClickListener(button -> new DialogFilterTransactionHistory(start, end, type,
                (from, to, selected) -> {
                    start = from;
                    end = to;
                    if (selected != type) setupWallet(selected);
                    else adapter.reloadData();
                }).show(getSupportFragmentManager(), "DialogFilterTransactionHistory"));
    }

    private void setupWallet(WalletTypeEnum selected) {
        type = selected;
        initViewTopBar(getString(switch (type) {
            case MONEY -> R.string.tab_transaction_history;
            case GREEN_POINT -> R.string.tab_green_history;
            case SEED_POINT -> R.string.tab_seed_point_history;
        }));
        TransactionHistoryAdapter rows = new TransactionHistoryAdapter(type);
        adapter = rows;
        rows.setRecyclerView(binding.rvListTransactionHistory, binding.includeViewEmpty.viewEmpty,
                RecyclerView.VERTICAL);
        rows.setLoadData(null, page -> LifecycleRequests.subscribeUntilDestroy(
                repository.onTransactionHistory(selected, page, start, end), this, page, observer -> {
                    observer.onNext(response -> {
                        if (adapter == rows) rows.setItems(response.list, response.index);
                    });
                }));
    }
}
