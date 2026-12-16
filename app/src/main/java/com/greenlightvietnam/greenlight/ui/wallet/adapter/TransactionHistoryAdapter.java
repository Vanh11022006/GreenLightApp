package com.greenlightvietnam.greenlight.ui.wallet.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.convertDate;
import static com.greenlightvietnam.greenlight.utils.ext.DisplayFormats.formatNumber;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.wallet.TransactionHistoryModel;
import com.greenlightvietnam.greenlight.databinding.ItemTransactionHistoryBinding;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.ui.wallet.WalletTypeEnum;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TransactionHistoryAdapter extends ListAdapter<TransactionHistoryModel.Data, TransactionHistoryAdapter.AdapterHolder> {
    private final WalletTypeEnum type;
    private final NumberFormat vnNumbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    public final String value;

    public TransactionHistoryAdapter(WalletTypeEnum type) {
        this.type = type;
        value = switch (type) {
            case MONEY -> "₫";
            case GREEN_POINT -> "Green";
            case SEED_POINT -> "Seed";
        };
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemTransactionHistoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, TransactionHistoryModel.Data item, int position, int size) {
        if (item == null) return;
        ItemTransactionHistoryBinding b = holder.binding;
        boolean money = type == WalletTypeEnum.MONEY;
        String order = item.registration_id;
        String title = item.title;
        if (money && "PAYMENT".equals(item.kind)) {
            title = "Thanh toán";
        } else if (money && "REFUND".equals(item.kind)) {
            title = "Hoàn tiền";
        }
        b.tvTitlePack.setText(title);
        boolean hasOrder = order != null && !order.trim().isEmpty();
        if (money) {
            List<String> details = new ArrayList<>();
            if (!item.description.trim().isEmpty()) {
                details.add(item.description);
            }
            if (order != null) {
                details.add("Mã đơn: #" + order.substring(0, Math.min(8, order.length())).toUpperCase(Locale.ROOT));
            }
            if (item.id != null && !item.id.trim().isEmpty()) {
                details.add("Mã giao dịch ví: " + item.id);
            }
            b.tvDescription.setText(String.join("\n", details));
        } else {
            b.tvDescription.setText(item.description);
        }
        b.getRoot().setOnClickListener(hasOrder ? view -> {
            Context context = view.getContext();
            context.startActivity(new Intent(context, NotificationDetailActivity.class).putExtra("registrationId", order));
        } : null);
        b.getRoot().setClickable(hasOrder);
        b.tvDate.setText(convertDate(item.created_at, DisplayFormats.DATE_FORMAT_TIME_ZONE, DisplayFormats.DATE_FORMAT));
        boolean credit = item.diff > 0;
        String amount;
        if (money && item.diff != 0) {
            amount = (credit ? "+" : "−") + vnNumbers.format(Math.abs((long) item.diff));
        } else {
            amount = (credit ? "+" : "") + formatNumber(item.diff);
        }
        b.tvPayment.setText(amount + " " + value);
        b.tvPayment.setTextColor(ContextCompat.getColor(requireContextAdapter(),
                credit ? R.color.colorPrimary : R.color.errorNotification));
        b.imvIconStatus.setImageResource(credit ? R.drawable.ic_plus_money : R.drawable.ic_minus_money);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemTransactionHistoryBinding binding;

        AdapterHolder(ItemTransactionHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
