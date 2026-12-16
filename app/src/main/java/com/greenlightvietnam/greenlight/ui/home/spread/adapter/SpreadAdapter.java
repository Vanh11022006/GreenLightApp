package com.greenlightvietnam.greenlight.ui.home.spread.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.convertDate;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatGroupedNumber;
import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadMemberModel;
import com.greenlightvietnam.greenlight.databinding.ItemSpreadBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.util.function.Consumer;

public final class SpreadAdapter extends ListAdapter<SpreadMemberModel.Data, SpreadAdapter.AdapterHolder> {
    public boolean isScreenSpreadActivity;
    public Consumer<SpreadMemberModel.Data> onMemberClick;

    public SpreadAdapter() {
        this(false);
    }

    public SpreadAdapter(boolean isScreenSpreadActivity) {
        this.isScreenSpreadActivity = isScreenSpreadActivity;
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemSpreadBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, SpreadMemberModel.Data item, int position, int size) {
        if (item == null) return;
        ItemSpreadBinding b = holder.binding;
        b.tvUserName.setText(item.name);
        b.tvAccount.setText(item.phone.isEmpty() ? item.email : item.phone);
        Consumer<SpreadMemberModel.Data> listener = onMemberClick;
        b.getRoot().setOnClickListener(listener == null ? null : view -> listener.accept(item));
        b.getRoot().setClickable(listener != null);
        b.tvTotalMoney.setVisibility(listener == null && isScreenSpreadActivity ? View.GONE : View.VISIBLE);
        if (listener != null || isScreenSpreadActivity) {
            b.tvDate.setText(convertDate(item.time_create, DisplayFormats.DATE_FORMAT_TIME_ZONE, DisplayFormats.DATE_FORMAT));
            if (listener != null) {
                b.tvTotalMoney.setText(item.rewarded ? "Đã nhận 100.000 ₫" : "Đang chờ đủ điều kiện");
            }
        } else {
            b.tvDate.setText(item.revenue.count_tree + " cây");
            b.tvTotalMoney.setText(formatGroupedNumber(item.revenue.total, ",") + " VNĐ");
        }
        if (!item.avatar.isEmpty()) {
            setImage(requireContextAdapter(), b.imvAvatar, item.avatar, R.drawable.ic_user_empty);
        }
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemSpreadBinding binding;

        AdapterHolder(ItemSpreadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
