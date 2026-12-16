package com.greenlightvietnam.greenlight.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.greenlightvietnam.greenlight.data.model.wallet.TransactionHistoryModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.FragmentTransactionHistoryTabBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;
import com.greenlightvietnam.greenlight.ui.wallet.adapter.TransactionHistoryAdapter;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public final class TransactionHistoryTabFragment extends BaseFragment<FragmentTransactionHistoryTabBinding> {
    private WalletTypeEnum type;
    private TransactionHistoryAdapter adapter;
    private int filter;

    public TransactionHistoryTabFragment() {
        super(FragmentTransactionHistoryTabBinding::inflate);
    }

    public TransactionHistoryTabFragment(WalletTypeEnum type) {
        this();
        Bundle args = new Bundle();
        args.putSerializable("typeEnum", type);
        setArguments(args);
    }

    @Override
    public void onCreate() {
        Object value = getArguments() == null ? null : getArguments().getSerializable("typeEnum");
        type = value instanceof WalletTypeEnum walletType ? walletType : WalletTypeEnum.MONEY;
        adapter = new TransactionHistoryAdapter(type);
        EventBus.getDefault().register(this);
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        binding.include.viewTopBar.setVisibility(View.GONE);
        binding.includeViewEmpty.tvContent.setText("Lịch sử giao dịch trống!");
        adapter.setRecyclerView(binding.rvListTransactionHistory, binding.includeViewEmpty.viewEmpty,
                RecyclerView.VERTICAL);
        adapter.setLoadData(null, this::load);
        binding.btnFilter.setOnClickListener(button -> {
            if (type == WalletTypeEnum.MONEY) {
                new AlertDialog.Builder(requireContext()).setTitle("Lọc giao dịch")
                        .setSingleChoiceItems(new String[]{"Tất cả", "Thanh toán", "Hoàn tiền"}, filter,
                                (dialog, choice) -> {
                                    filter = choice;
                                    dialog.dismiss();
                                    adapter.reloadData();
                                }).setNegativeButton("Đóng", null).show();
            }
        });
        binding.btnMoreTransactionHistory.setOnClickListener(button ->
                startActivity(new Intent(requireContext(), TransactionHistoryAllActivity.class).putExtra("typeEnum", type)));
    }

    private void load(int index) {
        LifecycleRequests.subscribeUntilDestroy(repository.onTransactionHistory(type, index, "", ""), requireContext(),
                index, observer -> {
                    observer.onNext(response -> {
                        if (getView() == null) return;
                        ArrayList<TransactionHistoryModel.Data> items = new ArrayList<>();
                        for (TransactionHistoryModel.Data item : response.list) {
                            if (accepts(item)) items.add(item);
                        }
                        adapter.setItems(items, response.index);
                        binding.btnMoreTransactionHistory.setVisibility(
                                response.index <= 10 && !response.list.isEmpty() ? View.VISIBLE : View.GONE);
                    });
                });
    }

    private boolean accepts(TransactionHistoryModel.Data transaction) {
        return switch (filter) {
            case 1 -> "PAYMENT".equals(transaction.kind) || (transaction.kind == null && transaction.diff < 0);
            case 2 -> "REFUND".equals(transaction.kind) || (transaction.kind == null && transaction.diff > 0);
            default -> true;
        };
    }

    @Override
    public void onResume() {
        super.onResume();
        adapter.reloadData();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventNotify(String event) {
        if (Defaults.RELOAD_HISTORY.equals(event) && getView() != null) adapter.reloadData();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
