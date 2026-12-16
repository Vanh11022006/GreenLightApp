package com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.databinding.ItemValueOfYearBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class ValueOfYearAdapter extends ListAdapter<String, ValueOfYearAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemValueOfYearBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, String item, int position, int size) {
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemValueOfYearBinding binding;

        AdapterHolder(ItemValueOfYearBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
