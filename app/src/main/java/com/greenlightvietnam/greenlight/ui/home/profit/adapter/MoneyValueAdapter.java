package com.greenlightvietnam.greenlight.ui.home.profit.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatGroupedNumber;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.databinding.ItemMoneyValueBinding;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class MoneyValueAdapter extends ListAdapter<ProfitModel.Data.Estimate, MoneyValueAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemMoneyValueBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ProfitModel.Data.Estimate item, int position, int size) {
        if (item == null) return;
        ItemMoneyValueBinding b = holder.binding;
        b.tvYear.setText(item.label + ":");
        b.tvTotalMoney.setText(formatGroupedNumber((long) item.total, ".") + " " + Defaults.MONEY_UNIT);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemMoneyValueBinding binding;

        AdapterHolder(ItemMoneyValueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
