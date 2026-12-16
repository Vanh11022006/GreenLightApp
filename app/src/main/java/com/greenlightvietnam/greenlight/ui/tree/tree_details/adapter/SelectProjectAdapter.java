package com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.databinding.ItemSelectProjectBinding;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class SelectProjectAdapter extends ListAdapter<ProjectModel.Data, SelectProjectAdapter.AdapterHolder> {
    public final SelectProjectTypeEnum selectProjectType;

    public SelectProjectAdapter(SelectProjectTypeEnum selectProjectType) {
        this.selectProjectType = selectProjectType;
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemSelectProjectBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, ProjectModel.Data item, int position, int size) {
        if (item == null) return;
        ItemSelectProjectBinding b = holder.binding;
        b.tvNameProject.setText(item.title);
        b.tvAndress.setText(item.address);
        b.tvDescription.setText(item.description);
        if (!item.image.isEmpty()) {
            setImage(requireContextAdapter(), b.imvTree, item.image);
        }
        b.btnChooseProject.setText(selectProjectType == SelectProjectTypeEnum.TREE_GIFT
                ? "Trồng cây ngay" : "Chọn dự án");
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemSelectProjectBinding binding;

        AdapterHolder(ItemSelectProjectBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
