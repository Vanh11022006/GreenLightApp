package com.greenlightvietnam.greenlight.ui.profile.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.convertDate;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatNumber;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.databinding.ItemInvestmentHistoryBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.util.function.Consumer;

public final class InvestmentHistoryAdapter extends ListAdapter<ContractModel.Data, InvestmentHistoryAdapter.AdapterHolder> {
    private final Consumer<ContractModel.Data> onDetail;

    public InvestmentHistoryAdapter(Consumer<ContractModel.Data> onDetail) {
        this.onDetail = onDetail;
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemInvestmentHistoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ContractModel.Data item, int position, int size) {
        if (item == null) return;
        ItemInvestmentHistoryBinding b = holder.binding;
        StringBuilder title = new StringBuilder(item.project_title).append('\n').append(item.registration_status);
        if (item.received_gift) {
            title.append(" · Quà đã nhận");
        }
        if (item.rejection_reason != null && !item.rejection_reason.trim().isEmpty()) {
            title.append("\nLý do: ").append(item.rejection_reason);
        }
        b.tvTitlePack.setText(title);
        b.tvMoney.setText(item.seed_cost > 0 ? formatNumber(item.seed_cost) + " Seed" : formatNumber(item.total) + " VNĐ");
        b.tvDate.setText(convertDate(item.created_at, DisplayFormats.DATE_FORMAT_TIME_ZONE, DisplayFormats.DATE_FORMAT3));
        b.tvValue.setText("SL:" + item.count_tree);
        b.getRoot().setOnClickListener(view -> onDetail.accept(item));
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemInvestmentHistoryBinding binding;

        AdapterHolder(ItemInvestmentHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
