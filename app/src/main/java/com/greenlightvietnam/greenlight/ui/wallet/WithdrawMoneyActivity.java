package com.greenlightvietnam.greenlight.ui.wallet;

import android.content.Intent;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.bank.UserBankModel;
import com.greenlightvietnam.greenlight.data.model.request.WithdrawRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityWithdrawMoneyBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.profile.bank.AddBankAccountActivity;
import com.greenlightvietnam.greenlight.ui.profile.bank.adapter.BankAccountAdapter;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Objects;
import java.util.UUID;

public final class WithdrawMoneyActivity extends BaseActivity<ActivityWithdrawMoneyBinding> {
    private final ActivityResultLauncher<Intent> addBankAccount = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data != null && data.getIntExtra("code", 0) == Defaults.FINISH_ACTIVITY_RELOAD) loadBanks();
            });
    private final BankAccountAdapter adapter = new BankAccountAdapter(false, true);
    private UserBankModel.Data bank;
    private WithdrawRequestModel pendingRequest;
    private boolean sending;

    public WithdrawMoneyActivity() {
        super(ActivityWithdrawMoneyBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Rút tiền mô phỏng");
        adapter.setRecyclerView(binding.rvBankAccount, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> {
            bank = item;
            updateButton();
        });
        TextInputListeners.afterTextChanged(binding.edtMoney, input -> {
            updateButton();
        });
        binding.btnWithdrawMoney.setOnClickListener(view -> {
            UserBankModel.Data selectedBank = bank;
            int amount = validAmount();
            if (BuildConfig.SHARED_SERVER && amount > 0 && !sending) {
                sendWithdrawal(null, amount);
                return;
            }
            if (selectedBank != null && amount > 0) {
                ApprovedKyc.require(this, repository, () -> {
                    if (!sending) sendWithdrawal(selectedBank.id, amount);
                });
            }
        });
        binding.btnAddBankAccount.setOnClickListener(view -> ApprovedKyc.require(this, repository,
                () -> addBankAccount.launch(new Intent(this, AddBankAccountActivity.class))));
        if (BuildConfig.SHARED_SERVER) {
            binding.tvDescription.setText("Chỉ trừ số dư VNĐ mô phỏng trong ứng dụng.");
            binding.btnWithdrawMoney.setText("Rút mô phỏng");
            binding.btnAddBankAccount.setVisibility(View.GONE);
            binding.rvBankAccount.setVisibility(View.GONE);
        } else {
            loadBanks();
        }
        updateButton();
    }

    private int validAmount() {
        try {
            return Integer.parseInt(binding.edtMoney.getText());
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    private void updateButton() {
        boolean enabled = !sending && (BuildConfig.SHARED_SERVER || bank != null) && validAmount() > 0;
        binding.btnWithdrawMoney.setEnabled(enabled);
        binding.btnWithdrawMoney.setBackgroundResource(enabled ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private void sendWithdrawal(String bankId, int amount) {
        if (pendingRequest == null || !Objects.equals(pendingRequest.id, bankId) || pendingRequest.total != amount) {
            pendingRequest = new WithdrawRequestModel(bankId, "", "", "", amount, UUID.randomUUID().toString());
        }
        sending = true;
        updateButton();
        LifecycleRequests.subscribeUntilDestroy(repository.onAddWithdraw(pendingRequest), this, LoadingType.SHOW_SHADOW,
                observer -> {
                    observer.onNext(response -> {
                        new AlertDialog.Builder(this).setTitle("Đã rút tiền mô phỏng")
                                .setMessage("Số dư Ví VNĐ đã cập nhật.")
                                .setPositiveButton("Đóng", (dialog, button) -> finish())
                                .setOnCancelListener(dialog -> finish()).show();
                    });
                    observer.onError((message, code, type) -> {
                        sending = false;
                        updateButton();
                    });
                });
    }

    private void loadBanks() {
        LifecycleRequests.subscribeUntilDestroy(repository.onBank(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                bank = null;
                adapter.setItems(response.data, 0);
                updateButton();
            });
        });
    }
}
