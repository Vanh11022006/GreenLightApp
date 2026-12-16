package com.greenlightvietnam.greenlight.ui.home.notification;

import android.content.Intent;
import android.view.View;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.data.model.notification.NotificationModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityNotificationDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.OrderFeedbackPanel;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.DigitalCertificateActivity;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class NotificationDetailActivity extends BaseActivity<ActivityNotificationDetailBinding> {
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    public NotificationDetailActivity() {
        super(ActivityNotificationDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Thông báo");
        String registrationId = getIntent().getStringExtra("registrationId");
        if (hasText(registrationId)) {
            showRegistration(registrationId);
            return;
        }
        NotificationModel.Data notice;
        try {
            notice = new Gson().fromJson(getIntent().getStringExtra("item"), NotificationModel.Data.class);
        } catch (JsonParseException error) {
            notice = null;
        }
        if (notice == null) {
            finish();
            return;
        }
        binding.tvNoticeTitle.setText(notice.title);
        binding.tvNoticeTime.setText(displayTime(notice.created_at));
        binding.tvContent.setText(notice.content);
        if (hasText(notice.registration_id)) {
            String text = notice.content.startsWith(notice.title) ? notice.content.substring(notice.title.length()) : notice.content;
            binding.tvContent.setText(text.trim());
            binding.tvContent.setVisibility(hasText(text) ? View.VISIBLE : View.GONE);
            showRegistration(notice.registration_id);
        }
    }

    private void showRegistration(String id) {
        initViewTopBar("Chi tiết đăng ký");
        loadRegistration(id);
    }

    private void loadRegistration(String id) {
        binding.btnNoticeRetry.setVisibility(View.GONE);
        binding.tvNoticeOrder.setVisibility(View.VISIBLE);
        binding.tvNoticeOrder.setText("Đang tải chi tiết đăng ký…");
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onRegistrationDetail(id), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        renderOrder(id, response.data);
                    });
                    observer.onError((message, code, type) -> {
                        binding.tvNoticeOrder.setText(hasText(message) ? message : "Không tải được chi tiết đăng ký.");
                        binding.btnNoticeRetry.setVisibility(View.VISIBLE);
                        binding.btnNoticeRetry.setOnClickListener(view -> loadRegistration(id));
                    });
                });
    }

    private void renderOrder(String id, ContractModel.Data order) {
        String orderCode = id.substring(0, Math.min(8, id.length())).toUpperCase(Locale.ROOT);
        String text = "Dự án · " + order.project_title + "\nMã đơn · #" + orderCode
                + "\nGói cây · " + order.package_title + "\nSố cây · " + order.count_tree
                + "\n" + orderAmount(order) + "\nTrạng thái hiện tại · " + order.registration_status;
        if (hasText(order.rejection_reason)) {
            binding.tvContent.setVisibility(View.GONE);
            text += "\nLý do từ chối · " + order.rejection_reason;
        }
        binding.tvNoticeOrder.setText(text);
        if (!order.received_gift) {
            new OrderFeedbackPanel(this, repository, binding.orderFeedback, id).refresh();
        }
        binding.btnNoticeCertificate.setVisibility(hasText(order.certification_url) ? View.VISIBLE : View.GONE);
        binding.btnNoticeCertificate.setOnClickListener(view -> startActivity(new Intent(this, DigitalCertificateActivity.class)
                .putExtra("certification", order.certification_url)
                .putExtra("projectName", order.project_title)
                .putExtra("isView", true)));
    }

    private String orderAmount(ContractModel.Data order) {
        if (order.seed_cost > 0) return "Đổi quà · " + numbers.format(order.seed_cost) + " Seed";
        return (order.received_gift ? "Quà đã nhận · " : "Số tiền · ") + numbers.format(order.total) + " đ";
    }

    private String displayTime(String raw) {
        if (raw == null) return "";
        try {
            return DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy").withZone(ZoneId.systemDefault()).format(Instant.parse(raw));
        } catch (DateTimeParseException ignored) {
            return raw;
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
