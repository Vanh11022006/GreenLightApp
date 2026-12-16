package com.greenlightvietnam.greenlight.ui.home.project.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.databinding.ItemProjectBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class ProjectBanner2Adapter extends ListAdapter<ProjectModel.Data, ProjectBanner2Adapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemProjectBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ProjectModel.Data item, int position, int size) {
        if (item == null) return;
        ItemProjectBinding b = holder.binding;
        b.tvTitle.setText(item.title);
        b.tvAndress.setText(item.address);
        b.tvDescription.setText(item.description);
        if (!item.image.isEmpty()) {
            setImage(requireContextAdapter(), b.imvTree, item.image);
        }
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemProjectBinding binding;

        AdapterHolder(ItemProjectBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
