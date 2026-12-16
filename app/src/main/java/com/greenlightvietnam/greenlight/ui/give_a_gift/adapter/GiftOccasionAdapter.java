package com.greenlightvietnam.greenlight.ui.give_a_gift.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.gift.GiftModel;
import com.greenlightvietnam.greenlight.databinding.ItemGiftOccasionBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class GiftOccasionAdapter extends ListAdapter<GiftModel, GiftOccasionAdapter.AdapterHolder> {
    public int positionClick = -1;

    public GiftOccasionAdapter() {
        getItems().add(new GiftModel(1, R.drawable.image_gift_1, "Ngày con chào đời"));
        getItems().add(new GiftModel(2, R.drawable.image_gift_2, "Chúc mừng năm mới"));
        getItems().add(new GiftModel(3, R.drawable.image_gift_3, "Chúc mừng giáng sinh"));
        getItems().add(new GiftModel(4, R.drawable.image_gift_4, "Chúc mừng sinh nhật"));
        getItems().add(new GiftModel(5, R.drawable.image_gift_5, "Chúc mừng ngày cưới"));
        getItems().add(new GiftModel(6, R.drawable.image_gift_6, "Valentine"));
        getItems().add(new GiftModel(7, R.drawable.image_gift_7, "Chúc mừng ngày của bố"));
        getItems().add(new GiftModel(8, R.drawable.image_gift_8, "Chúc mừng ngày của mẹ"));
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemGiftOccasionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, GiftModel item, int position, int size) {
        if (item == null) return;
        ItemGiftOccasionBinding b = holder.binding;
        b.btnView.setStroke(ContextCompat.getColor(requireContextAdapter(),
                positionClick == position ? R.color.colorPrimary : android.R.color.white));
        b.imvOccasion.setImageResource(item.image);
        b.tvTitle.setText(item.title);
        b.btnView.setOnClickListener(view -> {
            positionClick = position;
            getMOnAdapterListener().onItemClick(1, item, position);
            notifyDataSetChanged();
        });
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemGiftOccasionBinding binding;

        AdapterHolder(ItemGiftOccasionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
