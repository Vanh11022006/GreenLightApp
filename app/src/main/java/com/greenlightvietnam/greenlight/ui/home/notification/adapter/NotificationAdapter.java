package com.greenlightvietnam.greenlight.ui.home.notification.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.convertDate;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.notification.NotificationModel;
import com.greenlightvietnam.greenlight.databinding.ItemNotificationBinding;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;

public final class NotificationAdapter extends ListAdapter<NotificationModel.Data, NotificationAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemNotificationBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, NotificationModel.Data item, int position, int size) {
        if (item == null) return;
        ItemNotificationBinding b = holder.binding;
        b.tvTitle.setText(item.title);
        b.tvDescription.setText(item.content);
        b.tvTime.setText(convertDate(item.created_at, DisplayFormats.DATE_FORMAT_TIME_ZONE, DisplayFormats.DATE_FORMAT));
        int icon = switch (item.type) {
            case Defaults.NOTIFY_CONTRACT, Defaults.NOTIFY_CONTRACT_SUCCESS, Defaults.NOTIFY_RECEIVE_MONEY ->
                    R.drawable.ic_money_recive;
            case Defaults.NOTIFY_WITHDRAW_MONEY -> R.drawable.ic_withdraw_money;
            default -> R.drawable.ic_notification;
        };
        b.imvIconNotification.setImageResource(icon);
        int textColor = ContextCompat.getColor(requireContextAdapter(),
                item.isRead ? R.color.textGreyDark : R.color.textBlack);
        b.imvIcon.setVisibility(item.isRead ? View.INVISIBLE : View.VISIBLE);
        b.imvIconNotification.setImageTintList(ColorStateList.valueOf(textColor));
        b.tvTitle.setTextColor(textColor);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemNotificationBinding binding;

        AdapterHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
