package com.greenlightvietnam.greenlight.ui.home.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.databinding.ItemTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class TreeAdapter extends ListAdapter<TreeModel.Data, TreeAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemTreeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, TreeModel.Data item, int position, int size) {
        if (item == null) return;
        ItemTreeBinding b = holder.binding;
        setImage(requireContextAdapter(), b.imvTree, item.image);
        b.tvNameTree.setText(item.name);
        b.tvDescription.setText(item.description);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemTreeBinding binding;

        AdapterHolder(ItemTreeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
