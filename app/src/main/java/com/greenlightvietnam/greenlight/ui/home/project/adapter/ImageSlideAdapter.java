package com.greenlightvietnam.greenlight.ui.home.project.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ItemImageSildeBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class ImageSlideAdapter extends ListAdapter<String, ImageSlideAdapter.AdapterHolder> {
    private final ImageSlideAdapterListener listener;

    public ImageSlideAdapter(ImageSlideAdapterListener listener) {
        this.listener = listener;
    }

    public interface ImageSlideAdapterListener {
        void onClickImage(int position);
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemImageSildeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, String item, int position, int size) {
        if (item == null) return;
        ItemImageSildeBinding b = holder.binding;
        setImage(requireContextAdapter(), b.image, item, R.drawable.ic_logo_image_empt);
        b.image.setOnClickListener(view -> {
            if (listener != null) {
                listener.onClickImage(position);
            }
            notifyDataSetChanged();
        });
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemImageSildeBinding binding;

        AdapterHolder(ItemImageSildeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
