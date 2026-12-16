package com.greenlightvietnam.greenlight.ui.tree.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.databinding.ItemInvestmentPackageTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class InvestmentPackageTreeAdapter extends ListAdapter<PackageInvestModel.Data, InvestmentPackageTreeAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemInvestmentPackageTreeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, PackageInvestModel.Data item, int position, int size) {
        if (item == null) return;
        ItemInvestmentPackageTreeBinding b = holder.binding;
        b.tvTitle.setText(item.title);
        b.tvDescription.setText(item.description);
        b.tvProfitPercentage.setText(item.profit + "%/năm");
        setImage(requireContextAdapter(), b.imvIconInvestment, item.image_mobile_invest);
        b.viewDescription.setVisibility(item.profit_status ? View.VISIBLE : View.GONE);
        holder.itemView.setAlpha(item.isHide ? 0.5f : 1.0f);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemInvestmentPackageTreeBinding binding;

        AdapterHolder(ItemInvestmentPackageTreeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
