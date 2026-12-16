package com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatNumber;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.TreePackageModel;
import com.greenlightvietnam.greenlight.databinding.ItemSelectTreePackBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;

public final class TreePackAdapter extends ListAdapter<TreePackageModel.Data, TreePackAdapter.AdapterHolder> {
    public final long price;

    public TreePackAdapter(long price) {
        this.price = price;
    }

    private static long parseCount(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException exception) {
            return Long.MAX_VALUE;
        }
    }

    private static int packImage(int trees) {
        if (trees <= 2) return R.drawable.ic_tree_pack2;
        if (trees <= 10) return R.drawable.ic_tree_pack10;
        if (trees <= 50) return R.drawable.ic_tree_pack50;
        return R.drawable.ic_tree_pack250;
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemSelectTreePackBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, TreePackageModel.Data item, int position, int size) {
        if (item == null) return;
        ItemSelectTreePackBinding b = holder.binding;
        b.tvTitlePack.setText(item.title);
        b.tvDonate.setText("Tặng " + formatNumber(item.green) + " Green");
        if (item.count == 0) {
            b.edtCount.setText("");
            b.edtCount.setHint("0");
        } else {
            b.edtCount.setText(String.valueOf(item.count));
        }
        TextInputListeners.afterTextChanged(b.edtCount, value -> {
            if (!value.isEmpty()) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    int currentPosition = holder.getAdapterPosition();
                    if (currentPosition == RecyclerView.NO_POSITION || getItems().get(currentPosition) != item) {
                        return;
                    }
                    if ("0".equals(value)) {
                        item.count = 1;
                        notifyItemChanged(currentPosition);
                    }
                    if (parseCount(value) > item.max) {
                        item.count = item.max;
                        notifyItemChanged(currentPosition);
                    }
                }, 300);
            }
        });

        long discountedPrice = price - item.sale * price / 100;
        b.tvMoney.setText(formatNumber((int) discountedPrice) + " vnđ/cây");
        b.viewDiscount.setVisibility(item.sale > 0 ? View.VISIBLE : View.GONE);
        b.tvDiscount.setText("Giảm\n" + item.sale + "%");
        if (item.tree >= 0) {
            b.imvTree.setImageResource(packImage(item.tree));
        }

        b.btnMinus.setOnClickListener(view -> {
            if (item.count > 0) {
                item.count--;
                notifyDataSetChanged();
                getMOnAdapterListener().onItemClick(1, item, position);
            }
        });
        b.viewTree.setStroke(ContextCompat.getColor(requireContextAdapter(),
                item.count > 0 ? R.color.colorPrimary : android.R.color.white));
        b.btnPlus.setOnClickListener(view -> {
            if (item.count < item.max) {
                item.count++;
                notifyDataSetChanged();
                getMOnAdapterListener().onItemClick(1, item, position);
            }
        });
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemSelectTreePackBinding binding;

        AdapterHolder(ItemSelectTreePackBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
