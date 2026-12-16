package com.greenlightvietnam.greenlight.ui.home.project.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.databinding.ItemProjectBinding;
import com.youth.banner.adapter.BannerAdapter;
import java.util.List;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class ProjectBannerAdapter extends BannerAdapter<ProjectModel.Data, ProjectBannerAdapter.ImageHolder> {
    public ProjectBannerAdapter(List<ProjectModel.Data> entries) {
        super(entries);
    }

    @Override
    public ImageHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new ImageHolder(ItemProjectBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(ImageHolder holder, ProjectModel.Data item, int position, int size) {
        ItemProjectBinding b = holder.binding;
        b.tvTitle.setText(item.title);
        b.tvAndress.setText(item.address);
        b.tvDescription.setText(item.description);
        if (!item.image.isEmpty()) {
            ImageExt.setImage(b.getRoot().getContext(), b.imvTree, item.image);
        }
    }

    public static final class ImageHolder extends RecyclerView.ViewHolder {
        public final ItemProjectBinding binding;

        ImageHolder(ItemProjectBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
