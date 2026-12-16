package com.greenlightvietnam.greenlight.utils;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.greenlightvietnam.greenlight.databinding.DialogMonthYearPickerBinding;
import java.util.Calendar;

public final class MonthYearPickerDialog extends DialogFragment {
    private static final int MAX_YEAR = 2099;
    @Nullable private DatePickerDialog.OnDateSetListener listener;

    public void setListener(@Nullable DatePickerDialog.OnDateSetListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle state) {
        DialogMonthYearPickerBinding binding = DialogMonthYearPickerBinding.inflate(requireActivity().getLayoutInflater());
        Calendar today = Calendar.getInstance();
        binding.pickerMonth.setMinValue(0);
        binding.pickerMonth.setMaxValue(11);
        binding.pickerMonth.setValue(today.get(Calendar.MONTH));
        binding.pickerMonth.setDisplayedValues(new String[]{
                "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
                "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"});
        int year = today.get(Calendar.YEAR);
        binding.pickerYear.setMinValue(year);
        binding.pickerYear.setMaxValue(MAX_YEAR);
        binding.pickerYear.setValue(year);
        return new AlertDialog.Builder(requireContext())
                .setTitle("Chọn thời gian hết hạn")
                .setView(binding.getRoot())
                .setPositiveButton("Ok", (dialog, button) -> {
                    if (listener != null) listener.onDateSet(null, binding.pickerYear.getValue(), binding.pickerMonth.getValue(), 1);
                })
                .setNegativeButton("Cancel", (dialog, button) -> dialog.cancel())
                .create();
    }
}
