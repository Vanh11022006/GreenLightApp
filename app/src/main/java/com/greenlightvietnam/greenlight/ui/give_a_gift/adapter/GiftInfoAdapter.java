package com.greenlightvietnam.greenlight.ui.give_a_gift.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatNumber;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatGroupedNumber;
import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.databinding.ItemGiftInfoBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class GiftInfoAdapter extends ListAdapter<String, GiftInfoAdapter.AdapterHolder> {
    public CheckGiftModel checkGiftModel;

    public GiftInfoAdapter(CheckGiftModel checkGiftModel) {
        this.checkGiftModel = checkGiftModel;
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemGiftInfoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, String item, int position, int size) {
        ItemGiftInfoBinding b = holder.binding;
        boolean showMessage = position == 0;
        b.tvDescription.setVisibility(showMessage ? View.VISIBLE : View.GONE);
        b.viewInfo.setVisibility(showMessage ? View.GONE : View.VISIBLE);
        if (showMessage) {
            b.tvDescription.setText(checkGiftModel.user.message);
        } else {
            b.tvMoney.setText(formatGroupedNumber(checkGiftModel.user.total, ",") + " VNĐ");
            b.tvCountTree.setText(formatNumber(checkGiftModel.user.count_tree) + " cây");
            b.tvNameProject.setText(checkGiftModel.user.project_title);
        }
        setImage(requireContextAdapter(), b.image, checkGiftModel.user.tree_image);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemGiftInfoBinding binding;

        AdapterHolder(ItemGiftInfoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
