package com.greenlightvietnam.greenlight.ui.profile;

import android.graphics.Typeface;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.EngagementResponse;
import com.greenlightvietnam.greenlight.data.rest.OrderFeedback;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import io.reactivex.rxjava3.core.Single;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class OrderFeedbackPanel {
    private final BaseActivity<?> host;
    private final Repository repository;
    private final LinearLayout rows;
    private final String orderId;
    private final boolean admin;
    private List<OrderFeedback> entries = Collections.emptyList();

    public OrderFeedbackPanel(BaseActivity<?> host, Repository repository, LinearLayout rows, String orderId) {
        this(host, repository, rows, orderId, false);
    }

    public OrderFeedbackPanel(
            BaseActivity<?> host, Repository repository, LinearLayout rows, String orderId, boolean admin
    ) {
        this.host = host;
        this.repository = repository;
        this.rows = rows;
        this.orderId = orderId;
        this.admin = admin;
    }

    public void refresh() {
        clearRows();
        text("Đang tải phản hồi…");
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.orderFeedback(orderId, admin),
                host, LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        entries = response.data;
                        render();
                    });
                    observer.onError((message, status, type) -> {
                        clearRows();
                        text("Không tải được phản hồi.");
                        button("Thử lại", this::refresh);
                    });
                });
    }

    private void clearRows() {
        rows.removeAllViews();
        String shortId = orderId.substring(0, Math.min(8, orderId.length())).toUpperCase(Locale.ROOT);
        text("Phản hồi về đơn #" + shortId, true);
    }

    private void render() {
        clearRows();
        if (entries.isEmpty()) {
            text("Chưa có phản hồi cho đơn này.");
        }
        for (OrderFeedback entry : entries) {
            text(entry.statusLabel, true);
            text(entry.content);
            if (entry.reply != null && !entry.reply.trim().isEmpty()) {
                text("Admin trả lời");
                text(entry.reply);
            } else if (admin) {
                button("Trả lời", () -> compose(entry));
            }
        }
        if (!admin) {
            button("Gửi phản hồi", () -> compose(null));
        }
    }

    private void compose(@Nullable OrderFeedback entry) {
        EditText input = new EditText(host);
        input.setHint(entry == null ? "Nội dung phản hồi" : "Nội dung trả lời");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2000)});
        input.setMinLines(3);
        AlertDialog dialog = new AlertDialog.Builder(host)
                .setTitle(input.getHint())
                .setView(input)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Gửi", null)
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String content = input.getText().toString().trim();
            if (content.isEmpty()) {
                input.setError("Vui lòng nhập nội dung.");
            } else {
                send(entry, content, dialog, input);
            }
        });
    }

    private void send(@Nullable OrderFeedback entry, String content, AlertDialog dialog, EditText input) {
        setDialogEnabled(dialog, false);
        Single<EngagementResponse<OrderFeedback>> request = entry == null
                ? repository.sendFeedback(orderId, content)
                : repository.replyToFeedback(orderId, entry.id, content);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(request, host, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                dialog.dismiss();
                List<OrderFeedback> updated = new ArrayList<>();
                OrderFeedback saved = response.data;
                if (entry == null) {
                    updated.add(saved);
                }
                for (OrderFeedback existing : entries) {
                    updated.add(existing.id.equals(saved.id) ? saved : existing);
                }
                entries = updated;
                render();
            });
            observer.onError((message, status, type) -> {
                setDialogEnabled(dialog, true);
                input.setError(message.trim().isEmpty() ? "Không gửi được. Vui lòng thử lại." : message);
            });
        });
    }

    private void setDialogEnabled(AlertDialog dialog, boolean enabled) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(enabled);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(enabled);
        dialog.setCancelable(enabled);
    }

    private void text(String value) {
        text(value, false);
    }

    private void text(String value, boolean heading) {
        TextView label = new TextView(host);
        label.setText(value);
        label.setTextSize(heading ? 16f : 14f);
        label.setTextColor(host.getColor(R.color.textBlack));
        if (heading) {
            label.setTypeface(label.getTypeface(), Typeface.BOLD);
        }
        label.setPadding(0, (int) (8 * host.getResources().getDisplayMetrics().density), 0, 0);
        rows.addView(label);
    }

    private void button(String title, Runnable onClick) {
        MaterialButton button = new MaterialButton(host);
        button.setText(title);
        button.setAllCaps(false);
        button.setOnClickListener(view -> onClick.run());
        rows.addView(button, new LinearLayout.LayoutParams(-2, -2));
    }
}
