package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.data.model.home.TransactionTreeModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityPaymentBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationDetailActivity;
import com.greenlightvietnam.greenlight.ui.main.MainActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import java.util.Locale;
import org.greenrobot.eventbus.EventBus;

public final class PaymentActivity extends BaseActivity<ActivityPaymentBinding> {
    private TransactionTreeModel.Transaction transaction;
    private long total;
    private String project;

    public PaymentActivity() {
        super(ActivityPaymentBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Thanh toán mô phỏng");
        Intent intent = getIntent();
        try {
            transaction = new Gson().fromJson(intent.getStringExtra("transactionTree"),
                    TransactionTreeModel.Transaction.class);
        } catch (JsonParseException error) {
            message("Không đọc được thông tin thanh toán.");
        }
        if (transaction == null) {
            finish();
            return;
        }
        if (intent.getSerializableExtra("selectProjectType") == SelectProjectTypeEnum.TREE_GIFT
                && !transaction.gift_recorded) {
            message("Đơn quà chưa có người nhận trên máy chủ. Vui lòng tạo lại đơn quà.");
            finish();
            return;
        }

        total = intent.getLongExtra("totalMoneyPayment", 0);
        project = intent.getStringExtra("projectName");
        if (project == null) project = "";
        binding.imageQrcode.setImageResource(R.drawable.ic_logo);
        binding.btnSaveQr.setVisibility(View.GONE);
        binding.viewTimeReport.setVisibility(View.GONE);
        binding.btnReport.setVisibility(View.GONE);
        binding.tvNameBank.setText(transaction.bank);
        binding.tvNameNumberBank.setText(transaction.account_number);
        binding.tvNameAccBank.setText(transaction.owner_account);
        binding.tvNoteBank.setText(transaction.content_pay);
        binding.tvTotalMoney.setText(amount());
        checkOrder(null, null);
    }

    private void checkOrder(String verifiedCertificate, String paymentError) {
        paymentButton("Đang kiểm tra trạng thái đơn…", null);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onRegistrationDetail(transaction.id),
                this, LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        showOrderStatus(response.data, paymentError);
                    });
                    observer.onError((message, code, type) -> {
                        if (verifiedCertificate != null) {
                            showPaid("", verifiedCertificate);
                        } else {
                            paymentButton("Kiểm tra lại trạng thái đơn", () -> checkOrder(null, null));
                            message("Chưa xác định được trạng thái. Hãy kiểm tra lại trước khi thanh toán.");
                        }
                    });
                });
    }

    private void showOrderStatus(ContractModel.Data order, String paymentError) {
        String status = order.registration_status_code == null ? order.registration_status : order.registration_status_code;
        if ("UNPAID".equals(status) || "Chờ thanh toán".equals(status)) {
            paymentButton("Xác nhận thanh toán mô phỏng",
                    () -> ApprovedKyc.require(this, repository, this::pay));
            message(paymentError);
        } else if ("REJECTED".equals(status) || "Đã từ chối".equals(status)) {
            paymentButton("Đơn đã bị từ chối · Xem đơn", this::openOrder);
        } else {
            showPaid(order.registration_status, order.certification_url);
        }
    }

    private void pay() {
        paymentButton("Đang xác nhận thanh toán…", null);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onConfirmDemoPayment(transaction.id),
                this, LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        checkOrder(response.certification, null);
                    });
                    observer.onError((error, code, type) -> {
                        checkOrder(null, error);
                    });
                });
    }

    private void showPaid(String status, String certificate) {
        SharePreferencesManager.getInstance().setValue(SPKeyEnum.TRANSACTION_CACHE, "");
        EventBus.getDefault().post(Defaults.NOTIFY_CONTRACT);
        EventBus.getDefault().post(Defaults.RELOAD_HISTORY);
        paymentButton("Đã thanh toán mô phỏng · Xem đơn", this::openOrder);
        String label;
        if ("Chờ duyệt".equals(status)) {
            label = "Đơn đang chờ Admin duyệt";
        } else if (status == null || status.isEmpty()) {
            label = "Xem trạng thái mới nhất trong chi tiết đơn";
        } else {
            label = "Trạng thái đơn: " + status;
        }
        String code = transaction.id.substring(0, Math.min(8, transaction.id.length())).toUpperCase(Locale.ROOT);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle("Đã thanh toán mô phỏng")
                .setMessage(label + "\nMã đơn: #" + code + "\nSố tiền đã trừ: " + amount())
                .setPositiveButton("Xem đơn", (view, button) -> openOrder())
                .setNegativeButton("Về Trang chủ", (view, button) -> openHome())
                .setOnCancelListener(view -> openHome());
        if (certificate != null && !certificate.trim().isEmpty()) {
            dialog.setNeutralButton("Xem chứng chỉ mẫu", (view, button) -> {
                Intent certificateScreen = new Intent(this, DigitalCertificateActivity.class)
                        .putExtra("certification", certificate).putExtra("projectName", project).putExtra("isView", true);
                startActivities(new Intent[]{homeIntent(), orderIntent(), certificateScreen});
            });
        }
        dialog.show().setCanceledOnTouchOutside(false);
    }

    private void paymentButton(String label, Runnable action) {
        binding.btnVerify.setText(label);
        binding.btnVerify.setOnClickListener(action == null ? null : view -> action.run());
        binding.btnVerify.setEnabled(action != null);
    }

    private String amount() {
        return DisplayFormats.formatGroupedNumber(total, ".") + " ₫";
    }

    private void openHome() {
        startActivity(homeIntent());
    }

    private void openOrder() {
        startActivities(new Intent[]{homeIntent(), orderIntent()});
    }

    private Intent homeIntent() {
        return new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    private Intent orderIntent() {
        return new Intent(this, NotificationDetailActivity.class).putExtra("registrationId", transaction.id);
    }

    private void message(String text) {
        if (text != null && !text.trim().isEmpty()) {
            Toast.makeText(this, text, Toast.LENGTH_LONG).show();
        }
    }
}
