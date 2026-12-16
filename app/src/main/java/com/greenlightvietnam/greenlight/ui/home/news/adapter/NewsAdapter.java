package com.greenlightvietnam.greenlight.ui.home.news.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.databinding.ItemNewsBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class NewsAdapter extends ListAdapter<NewsModel.Data, NewsAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemNewsBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, NewsModel.Data item, int position, int size) {
        if (item == null) return;
        ItemNewsBinding b = holder.binding;
        setImage(requireContextAdapter(), b.imvTree, item.image);
        b.tvNameTree.setText(item.title);
        b.tvDescription.setText(item.description);
        b.tvMoreNews.setOnClickListener(view -> getMOnAdapterListener().onItemClick(1, item, position));
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemNewsBinding binding;

        AdapterHolder(ItemNewsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
