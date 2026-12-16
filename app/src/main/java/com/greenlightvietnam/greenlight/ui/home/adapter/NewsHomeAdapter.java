package com.greenlightvietnam.greenlight.ui.home.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.databinding.ItemNewsHomeBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class NewsHomeAdapter extends ListAdapter<NewsModel.Data, NewsHomeAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemNewsHomeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, NewsModel.Data item, int position, int size) {
        if (item == null) return;
        ItemNewsHomeBinding b = holder.binding;
        setImage(requireContextAdapter(), b.imvTree, item.image);
        b.tvNameTree.setText(item.title);
        b.tvDescription.setText(item.description);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemNewsHomeBinding binding;

        AdapterHolder(ItemNewsHomeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
