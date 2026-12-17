package com.greenlightvietnam.greenlight.ui.wallet;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.DialogWalletDepositBinding;
import com.greenlightvietnam.greenlight.databinding.FragmentWalletBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.profile.bank.BankLinkActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.custom.PaperAdapter;
import com.greenlightvietnam.greenlight.utils.ext.WebviewExt;
import androidx.appcompat.app.AlertDialog;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.util.UUID;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public final class WalletFragment extends BaseFragment<FragmentWalletBinding> {
    public WalletFragment() {
        super(FragmentWalletBinding::inflate);
    }

    @Override
    public void onCreate() {
        EventBus events = EventBus.getDefault();
        if (!events.isRegistered(this)) events.register(this);
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        PaperAdapter adapter = new PaperAdapter(getChildFragmentManager());
        adapter.addTab(new TransactionHistoryTabFragment(WalletTypeEnum.SEED_POINT), getString(R.string.tab_seed_point_history));
        adapter.addTab(new TransactionHistoryTabFragment(WalletTypeEnum.MONEY), getString(R.string.tab_transaction_history));

        binding.vpManager.setAdapter(adapter);
        binding.tlManager.setupWithViewPager(binding.vpManager);
        binding.vpManager.setOffscreenPageLimit(3);
        binding.vpManager.setCurrentItem(BuildConfig.SHARED_SERVER ? 0 : 1);
        binding.btnVNDWallet.setOnClickListener(button -> showWalletInfo());
        binding.btnSeedPointWallet.setOnClickListener(button -> SeedNavigation.open(this, SeedRewardsActivity.class));
        binding.btnDepositMoney.setOnClickListener(button -> openWalletAction(this::showDeposit));
        binding.btnWithdrawMoney.setOnClickListener(button -> openWalletAction(
                () -> startActivity(new Intent(requireContext(), WithdrawMoneyActivity.class))));
        binding.btnManageBankAccounts.setOnClickListener(button -> openWalletAction(
                () -> startActivity(new Intent(requireContext(), BankLinkActivity.class))));
        if (BuildConfig.SHARED_SERVER) {
            binding.btnManageBankAccounts.setVisibility(View.GONE);
        }
    }

    private void openWalletAction(Runnable action) {
        ApprovedKyc.require((AppCompatActivity) requireActivity(), repository, () -> {
            if (RestAPI.serverMode) {
                action.run();
            } else {
                new AlertDialog.Builder(requireContext()).setTitle("Cần kết nối máy chủ")
                        .setMessage("Chức năng này sử dụng Ví VNĐ mô phỏng trên máy chủ GreenLight.")
                        .setPositiveButton("Đóng", null).show();
            }
        });
    }

    private void showDeposit() {
        var form = DialogWalletDepositBinding.inflate(getLayoutInflater());
        if (BuildConfig.SHARED_SERVER) form.depositRecipient.setVisibility(View.GONE);
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        dialog.setContentView(form.getRoot());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        form.btnCancelDeposit.setOnClickListener(button -> dialog.dismiss());
        DepositAttempt attempt = new DepositAttempt();
        form.btnConfirmDeposit.setOnClickListener(button -> {
            int amount;
            try {
                amount = Integer.parseInt(String.valueOf(form.edtDepositAmount.getText()));
            } catch (NumberFormatException ignored) {
                amount = 0;
            }
            if (amount <= 0) {
                form.depositAmountField.setError(getString(R.string.wallet_demo_deposit_invalid_amount));
            } else {
                form.depositAmountField.setError(null);
                deposit(amount, attempt.idFor(amount), dialog, form);
            }
        });
        dialog.show();
    }

    private void deposit(int amount, String requestId, BottomSheetDialog dialog, DialogWalletDepositBinding form) {
        setDepositEditable(dialog, form, false);
        LifecycleRequests.subscribeUntilDestroy(repository.onDepositDemo(amount, requestId), requireContext(), LoadingType.NOT,
                observer -> {
                    observer.onNext(response -> {
                        dialog.dismiss();
                        loadBalance();
                    });
                    observer.onError((message, code, type) -> {
                        setDepositEditable(dialog, form, true);
                    });
                });
    }

    private void setDepositEditable(BottomSheetDialog dialog, DialogWalletDepositBinding form, boolean enabled) {
        form.btnConfirmDeposit.setEnabled(enabled);
        form.btnConfirmDeposit.setText(enabled ? R.string.wallet_demo_deposit_confirm : R.string.wallet_demo_deposit_loading);
        form.btnCancelDeposit.setEnabled(enabled);
        form.depositAmountField.setEnabled(enabled);
        dialog.setCancelable(enabled);
    }

    private static final class DepositAttempt {
        private int amount;
        private String requestId;

        String idFor(int newAmount) {
            if (amount != newAmount) {
                requestId = UUID.randomUUID().toString();
                amount = newAmount;
            }
            return requestId;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBalance();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) loadBalance();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventNotify(String event) {
        if (Defaults.NOTIFY_RECEIVE_MONEY.equals(event) || Defaults.NOTIFY_WITHDRAW_MONEY.equals(event)) {
            loadBalance();
        }
    }

    private void loadBalance() {
        if (getView() == null || !isAdded()) return;
        EventBus.getDefault().post(Defaults.RELOAD_HISTORY);
        LifecycleRequests.subscribeUntilDestroy(repository.onWalletBalance(), requireContext(), LoadingType.NOT,
                observer -> {
                    observer.onNext(response -> {
                        if (getView() != null) {
                            binding.tvMoney.setText(DisplayFormats.formatGroupedNumber(response.data.vnd, ".") + " VNĐ");
                            binding.tvMoneySeedPoint.setText(DisplayFormats.formatGroupedNumber(response.data.seed, "."));
                        }
                    });
                });
    }

    private void showWalletInfo() {
        LifecycleRequests.subscribeUntilDestroy(repository.onPointContent(WalletTypeEnum.MONEY), requireContext(),
                LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        if (isAdded() && getView() != null) showWalletDescription(response.data);
                    });
                });
    }

    private void showWalletDescription(String description) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_point_wallet, null, false);
        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setView(view).create();
        TextView name = view.findViewById(R.id.tvWalletName);
        name.setText("Ví VNĐ");
        WebView content = view.findViewById(R.id.webDescription);
        WebviewExt.setContentHtml(content, description);
        view.findViewById(R.id.btnClose).setOnClickListener(button -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
