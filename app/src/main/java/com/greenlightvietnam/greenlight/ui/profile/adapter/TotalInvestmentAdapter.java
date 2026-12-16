package com.greenlightvietnam.greenlight.ui.profile.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatNumber;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.databinding.ItemTotalInvestmentBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class TotalInvestmentAdapter extends ListAdapter<ForestModel.Data.Stati, TotalInvestmentAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemTotalInvestmentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ForestModel.Data.Stati item, int position, int size) {
        if (item == null) return;
        ItemTotalInvestmentBinding b = holder.binding;
        String unit = switch (position) {
            case 0, 3 -> "VNĐ";
            case 1 -> "Cây";
            case 2 -> "Hecta";
            default -> "";
        };
        int icon = switch (position) {
            case 1 -> R.drawable.ic_count_planted;
            case 2 -> R.drawable.ic_count_hecta;
            case 3 -> R.drawable.ic_total_profit;
            default -> R.drawable.ic_total_invest;
        };
        b.tvMoney.setText(formatNumber((int) item.value) + " " + unit);
        b.tvTitle.setText(item.title);
        b.imvIcon.setImageResource(icon);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemTotalInvestmentBinding binding;

        AdapterHolder(ItemTotalInvestmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
