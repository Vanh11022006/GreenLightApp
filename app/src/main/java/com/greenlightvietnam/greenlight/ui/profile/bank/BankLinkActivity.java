package com.greenlightvietnam.greenlight.ui.profile.bank;

import android.content.Intent;
import android.view.Gravity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.bank.UserBankModel;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityBankLinkBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.profile.bank.adapter.BankAccountAdapter;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import androidx.recyclerview.widget.RecyclerView;
import io.reactivex.rxjava3.core.Single;

public final class BankLinkActivity extends BaseActivity<ActivityBankLinkBinding> {
    private BankAccountAdapter adapter;
    private final ActivityResultLauncher<Intent> addBankAccount = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data != null && data.getIntExtra("code", 0) == Defaults.FINISH_ACTIVITY_RELOAD) {
                    onBank();
                }
            });

    public BankLinkActivity() {
        super(ActivityBankLinkBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Tài khoản ngân hàng");
        adapter = new BankAccountAdapter(true, false);
        adapter.setRecyclerView(binding.rvBankAccount, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, account, position) -> {
            if (action == 1) {
                confirmDeletion(account.id);
            } else if (!account.is_default) {
                confirmDefault(account);
            }
        });
        binding.btnAddBankAcount.setOnClickListener(view -> ApprovedKyc.require(this, repository,
                () -> addBankAccount.launch(new Intent(this, AddBankAccountActivity.class))));
        onBank();
    }

    public void onBank() {
        LifecycleRequests.subscribeUntilDestroy(repository.onBank(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(model -> {
                adapter.setItems(model.data, 0);
                binding.tvDescription.setText(model.data.isEmpty() ? "Chưa có tài khoản ngân hàng" : "Danh sách tài khoản");
            });
        });
    }

    private void confirmDefault(UserBankModel.Data account) {
        new AlertDialog.Builder(this)
                .setTitle(account.bank_name + " " + account.formatBankAccount())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đặt mặc định", (dialog, button) -> update(repository.onSetDefaultBankAccount(account.id)))
                .show();
    }

    private void confirmDeletion(String id) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.notification))
                .setMessage("Bạn có muốn xoá tài khoản ngân hàng này không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, button) -> update(repository.onDeleteBankAccount(id)))
                .show();
    }

    private void update(Single<ResponseBase> request) {
        LifecycleRequests.subscribeUntilDestroy(request, this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                onBank();
            });
        });
    }
}
