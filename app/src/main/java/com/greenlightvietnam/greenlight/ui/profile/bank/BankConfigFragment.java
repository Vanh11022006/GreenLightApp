package com.greenlightvietnam.greenlight.ui.profile.bank;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.base.BaseBottomSheetDialogFragment;
import com.greenlightvietnam.greenlight.ui.profile.bank.adapter.BankAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class BankConfigFragment extends BaseBottomSheetDialogFragment {
    public static final String RESULT = "bank_selected";
    private List<ConfigBackModel.Data> banks = Collections.emptyList();

    public BankConfigFragment() {
        super(R.layout.fragment_banks);
    }

    @Override
    public void onCreate() {
        isFullHeight = true;
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        EditText search = view.findViewById(R.id.edtSearch);
        search.setHint("Tìm theo tên hoặc mã ngân hàng");
        view.findViewById(R.id.btnClose).setOnClickListener(ignored -> dismiss());
        RecyclerView list = view.findViewById(R.id.rvListBank);
        BankAdapter adapter = new BankAdapter();
        adapter.setRecyclerView(list, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, bank, position) -> {
            Bundle result = new Bundle();
            result.putString("code", bank.code);
            result.putString("name", bank.name);
            getParentFragmentManager().setFragmentResult(RESULT, result);
            dismiss();
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) { filter(adapter, text.toString()); }
        });
        LifecycleRequests.subscribeUntilDestroy(new Repository().onConfigBanks(), requireActivity(), LoadingType.NOT,
                observer -> {
                    observer.onNext(response -> {
                        if (getView() == view) {
                            banks = response.list;
                            filter(adapter, search.getText().toString());
                        }
                    });
                });
    }

    private void filter(BankAdapter adapter, String value) {
        String query = value.trim().toLowerCase(Locale.ROOT);
        ArrayList<ConfigBackModel.Data> matches = new ArrayList<>();
        for (ConfigBackModel.Data bank : banks) {
            if (bank.name.toLowerCase(Locale.ROOT).contains(query) || bank.code.toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(bank);
            }
        }
        adapter.setItems(matches, 0);
    }
}
