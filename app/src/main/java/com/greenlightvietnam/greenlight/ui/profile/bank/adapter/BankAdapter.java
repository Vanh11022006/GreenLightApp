package com.greenlightvietnam.greenlight.ui.profile.bank.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel;
import com.greenlightvietnam.greenlight.databinding.ItemBankBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class BankAdapter extends ListAdapter<ConfigBackModel.Data, BankAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemBankBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ConfigBackModel.Data item, int position, int size) {
        if (item == null) return;
        ItemBankBinding b = holder.binding;
        b.tvNameBank.setText(item.name);
        b.tvCode.setText(item.code);
        if (item.logo.trim().isEmpty()) {
            b.imvBank.setImageResource(R.drawable.ic_link_bank);
        } else {
            setImage(requireContextAdapter(), b.imvBank, item.logo);
        }
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemBankBinding binding;

        AdapterHolder(ItemBankBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
