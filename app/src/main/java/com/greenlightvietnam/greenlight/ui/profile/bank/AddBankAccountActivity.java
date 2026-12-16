package com.greenlightvietnam.greenlight.ui.profile.bank;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.annotation.NonNull;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.request.AddBankRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityAddBankAccountBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import java.util.regex.Pattern;

public final class AddBankAccountActivity extends BaseActivity<ActivityAddBankAccountBinding> {
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("[0-9]{6,20}");
    private String bankCode = "";
    private boolean saving;

    public AddBankAccountActivity() {
        super(ActivityAddBankAccountBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Thêm tài khoản ngân hàng");
        if (savedInstanceState != null) {
            bankCode = savedInstanceState.getString("bankCode", "");
            if (savedInstanceState.containsKey("bankName")) {
                binding.btnChooseBankName.setText(savedInstanceState.getString("bankName"));
            }
        }
        getSupportFragmentManager().setFragmentResultListener(BankConfigFragment.RESULT, this, (key, result) -> {
            bankCode = result.getString("code", "");
            binding.btnChooseBankName.setText(result.getString("name", ""));
            updateSaveState();
        });
        binding.btnChooseBankName.setOnClickListener(view -> {
            if (!saving) new BankConfigFragment().show(getSupportFragmentManager(), "select_bank");
        });
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) { updateSaveState(); }
        };
        binding.edtBankAccountName.addTextChangedListener(watcher);
        binding.edtBankNumber.addTextChangedListener(watcher);
        binding.btnVerify.setOnClickListener(view -> save());
        updateSaveState();
    }

    private void save() {
        saving = true;
        updateSaveState();
        var request = new AddBankRequestModel(bankCode, accountName(), accountNumber());
        LifecycleRequests.subscribeUntilDestroy(repository.onAddBank(request), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                setResult(RESULT_OK, new Intent().putExtra("code", Defaults.FINISH_ACTIVITY_RELOAD));
                Keyboard.hideSoftKeyboard(this);
                finish();
            });
            observer.onError((message, code, type) -> {
                saving = false;
                updateSaveState();
            });
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putString("bankCode", bankCode);
        if (!bankCode.isEmpty()) state.putString("bankName", binding.btnChooseBankName.getText().toString());
        super.onSaveInstanceState(state);
    }

    private void updateSaveState() {
        int nameLength = accountName().length();
        boolean valid = !saving && !bankCode.isEmpty() && nameLength >= 2 && nameLength <= 100
                && ACCOUNT_NUMBER.matcher(accountNumber()).matches();
        binding.btnVerify.setEnabled(valid);
        binding.btnVerify.setBackgroundResource(valid ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private String accountName() {
        return binding.edtBankAccountName.getText().toString().trim();
    }

    private String accountNumber() {
        return binding.edtBankNumber.getText().toString().trim();
    }
}
