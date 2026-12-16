package com.greenlightvietnam.greenlight.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.databinding.ItemAdsBannerBinding;
import com.youth.banner.adapter.BannerAdapter;
import java.util.List;
import android.view.View;


public final class AdsAdapter extends BannerAdapter<HomeBanner, AdsAdapter.ImageHolder> {
    public AdsAdapter(List<HomeBanner> entries) {
        super(entries);
    }

    @Override
    public ImageHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new ImageHolder(ItemAdsBannerBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(ImageHolder holder, HomeBanner item, int position, int size) {
        ItemAdsBannerBinding b = holder.binding;
        b.tvTitle.setText(item.title);
        b.tvBanner.setText(item.button);
        b.viewItem.setBackgroundResource(item.background);
        b.image.setVisibility(item.icon == 0 ? View.GONE : View.VISIBLE);
        if (item.icon != 0) {
            b.image.setImageResource(item.icon);
        }
    }

    public static final class ImageHolder extends RecyclerView.ViewHolder {
        public final ItemAdsBannerBinding binding;

        ImageHolder(ItemAdsBannerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
