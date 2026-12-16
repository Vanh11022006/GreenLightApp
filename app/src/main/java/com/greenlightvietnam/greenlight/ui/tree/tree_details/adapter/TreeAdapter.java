package com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.databinding.ItemSelectTreeBinding;
import com.youth.banner.adapter.BannerAdapter;
import java.util.List;
import android.content.Context;
import androidx.core.content.ContextCompat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;

public final class TreeAdapter extends BannerAdapter<TreeModel.Data, TreeAdapter.ImageHolder> {
    public TreeAdapter(List<TreeModel.Data> entries) {
        super(entries);
    }

    private int selectedPosition;

    public void updateData(List<TreeModel.Data> entries) {
        mDatas.clear();
        mDatas.addAll(entries);
        notifyDataSetChanged();
    }

    public void updatePos(int position) {
        selectedPosition = position;
        notifyDataSetChanged();
    }

    @Override
    public ImageHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new ImageHolder(ItemSelectTreeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(ImageHolder holder, TreeModel.Data item, int position, int size) {
        ItemSelectTreeBinding b = holder.binding;
        Context context = b.getRoot().getContext();
        ImageExt.setImage(context, b.imvTree, item.image);
        b.tvNameProject.setText(item.name);
        b.tvAndress.setText(DisplayFormats.formatNumber(item.count_planted) + " cây đã được trồng");
        b.tvDescription.setText(item.description);
        b.viewTree.setStroke(ContextCompat.getColor(context,
                selectedPosition == position ? R.color.colorPrimary : android.R.color.white));
    }

    public static final class ImageHolder extends RecyclerView.ViewHolder {
        public final ItemSelectTreeBinding binding;

        ImageHolder(ItemSelectTreeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
