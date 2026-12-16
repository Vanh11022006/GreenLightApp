package com.greenlightvietnam.greenlight.ui.profile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.databinding.ItemContractBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class ContractAdapter extends ListAdapter<ContractModel.Data, ContractAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemContractBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ContractModel.Data item, int position, int size) {
        if (item == null) return;
        ItemContractBinding b = holder.binding;
        b.tvContractName.setText(item.project_title);
        b.tvContractPack.setText(item.package_title);
        if (item.sign == 0) {
            b.tvContractStatus.setText(HtmlCompat.fromHtml("<u>Ký xác nhận</u>", HtmlCompat.FROM_HTML_MODE_LEGACY));
            b.tvContractStatus.setTextColor(ContextCompat.getColor(requireContextAdapter(), R.color.textBlue));
            b.btnDownload.setVisibility(View.INVISIBLE);
        } else {
            b.btnDownload.setVisibility(View.VISIBLE);
            b.tvContractStatus.setText(R.string.confirmation_success);
            b.tvContractStatus.setTextColor(ContextCompat.getColor(requireContextAdapter(), R.color.colorPrimary));
        }
        b.btnDownload.setOnClickListener(view -> getMOnAdapterListener().onItemClick(2, item, position));
        b.tvContractStatus.setOnClickListener(view -> getMOnAdapterListener().onItemClick(1, item, position));
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemContractBinding binding;

        AdapterHolder(ItemContractBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
