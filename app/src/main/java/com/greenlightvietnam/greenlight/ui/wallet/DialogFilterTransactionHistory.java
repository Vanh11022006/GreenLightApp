package com.greenlightvietnam.greenlight.ui.wallet;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import carbon.widget.TextView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.ui.base.BaseBottomSheetDialogFragment;
import com.greenlightvietnam.greenlight.ui.base.DateSelectionView;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class DialogFilterTransactionHistory extends BaseBottomSheetDialogFragment {
    private static final String START = "dateStart";
    private static final String END = "dateEnd";
    private static final String TYPE = "type";
    private FilterSelection callback;
    private WalletTypeEnum type;
    private Calendar selectedStart;
    private Calendar selectedEnd;

    public DialogFilterTransactionHistory() {
        super(R.layout.dialog_bottom_sheet_filter_transaction_history);
    }

    public DialogFilterTransactionHistory(String start, String end, WalletTypeEnum type, FilterSelection callback) {
        this();
        Bundle args = new Bundle();
        args.putString(START, start);
        args.putString(END, end);
        args.putSerializable(TYPE, type);
        setArguments(args);
        this.callback = callback;
    }

    @Override
    public void onCreate() {
        isFullHeight = true;
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        TextView selectDate = view.findViewById(R.id.btnSelectDate);
        ImageView arrow = view.findViewById(R.id.imageTypeInvest);
        View calendarPanel = view.findViewById(R.id.viewCalender);
        android.widget.TextView spinner = view.findViewById(R.id.typeInvest);
        DateSelectionView calendar = view.findViewById(R.id.cdrvCalendar);
        Bundle args = requireArguments();
        WalletTypeEnum initialType = (WalletTypeEnum) args.getSerializable(TYPE);
        List<WalletTypeEnum> wallets = new ArrayList<>();
        wallets.add(WalletTypeEnum.MONEY);
        wallets.add(WalletTypeEnum.SEED_POINT);
        if (initialType == WalletTypeEnum.GREEN_POINT) wallets.add(WalletTypeEnum.GREEN_POINT);
        spinner.setOnClickListener(widget -> {
            selectDate.setBackgroundResource(R.drawable.shape_white_rd12);
            spinner.setBackgroundResource(R.drawable.shape_white_linerd12);
            arrow.setImageResource(R.drawable.ic_arrow_up);
            PopupMenu menu = new PopupMenu(requireContext(), spinner);
            for (int i = 0; i < wallets.size(); i++) menu.getMenu().add(0, i, i, walletLabel(wallets.get(i)));
            menu.setOnMenuItemClickListener(item -> {
                type = wallets.get(item.getItemId());
                spinner.setText(walletLabel(type));
                return true;
            });
            menu.setOnDismissListener(ignored -> arrow.setImageResource(R.drawable.ic_arrow_down));
            menu.show();
        });

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        Calendar defaultStart = (Calendar) today.clone();
        defaultStart.add(Calendar.DAY_OF_MONTH, -7);
        Calendar inputStart = parse(args.getString(START, ""), defaultStart);
        Calendar inputEnd = parse(args.getString(END, ""), today);
        Calendar initialStart = inputStart.before(inputEnd) ? inputStart : inputEnd;
        Calendar initialEnd = inputStart.after(inputEnd) ? inputStart : inputEnd;
        Calendar firstMonth = (Calendar) today.clone();
        firstMonth.add(Calendar.MONTH, -30);
        Calendar lastMonth = (Calendar) today.clone();
        lastMonth.add(Calendar.MONTH, 30);
        calendar.setMinDate((firstMonth.before(initialStart) ? firstMonth : initialStart).getTimeInMillis());
        calendar.setMaxDate((lastMonth.after(initialEnd) ? lastMonth : initialEnd).getTimeInMillis());

        Runnable reset = () -> {
            type = initialType == null ? WalletTypeEnum.MONEY : initialType;
            spinner.setText(walletLabel(type));
            updateRange(selectDate, initialStart, initialEnd);
            calendar.showRangeEnd(initialEnd);
        };
        reset.run();
        calendar.listen(false, (start, end) -> updateRange(selectDate, start, end));

        calendarPanel.setVisibility(View.GONE);
        selectDate.setOnClickListener(button -> {
            spinner.setBackgroundResource(R.drawable.shape_white_rd12);
            selectDate.setBackgroundResource(R.drawable.shape_white_linerd12);
            calendarPanel.setVisibility(View.VISIBLE);
        });
        view.findViewById(R.id.btnReset).setOnClickListener(button -> reset.run());
        view.findViewById(R.id.btnClose).setOnClickListener(button -> dismiss());
        view.findViewById(R.id.btnFilter).setOnClickListener(button -> {
            if (callback != null) callback.selected(format(selectedStart), format(selectedEnd), type);
            dismiss();
        });
    }

    private static String walletLabel(WalletTypeEnum type) {
        return switch (type) {
            case MONEY -> "Ví VNĐ";
            case SEED_POINT -> "Điểm Seed";
            case GREEN_POINT -> "Ví Green";
        };
    }

    private void updateRange(TextView label, Calendar start, Calendar end) {
        selectedStart = start;
        selectedEnd = end;
        label.setText(format(start) + " - " + format(end));
    }

    private static String format(Calendar date) {
        return new SimpleDateFormat(DisplayFormats.DATE_FORMAT, Locale.getDefault()).format(date.getTime());
    }

    private static Calendar parse(String text, Calendar fallback) {
        SimpleDateFormat format = new SimpleDateFormat(DisplayFormats.DATE_FORMAT, Locale.getDefault());
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = format.parse(text, position);
        if (date == null || position.getIndex() != text.length()) return fallback;
        Calendar result = Calendar.getInstance();
        result.setTime(date);
        return result;
    }

    @FunctionalInterface
    public interface FilterSelection {
        void selected(String start, String end, WalletTypeEnum type);
    }
}
