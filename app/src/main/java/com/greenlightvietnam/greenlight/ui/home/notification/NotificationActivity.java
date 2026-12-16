package com.greenlightvietnam.greenlight.ui.home.notification;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.notification.NotificationModel;
import com.greenlightvietnam.greenlight.data.model.request.DefaultIDRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityNotificationBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.adapter.NotificationAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public final class NotificationActivity extends BaseActivity<ActivityNotificationBinding> {
    private final NotificationAdapter adapter = new NotificationAdapter();
    private final Map<String, NotificationModel.Data> notices = new LinkedHashMap<>();
    private int nextPage;
    private boolean openingNotice;

    public NotificationActivity() {
        super(ActivityNotificationBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Thông báo");
        adapter.setRecyclerView(binding.rvListNotification, binding.includeViewEmpty.viewEmpty,
                RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> openNotification(item));
        binding.btnMoreNotifications.setOnClickListener(view -> loadPage(nextPage));
        loadPage(0);
    }

    private void loadPage(int index) {
        setMoreButton(true, false, "Đang tải thông báo…");
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onNotification(index), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(page -> {
                        for (NotificationModel.Data notice : page.data) notices.put(notice.id, notice);
                        refreshRows();
                        nextPage = page.index;
                        setMoreButton(nextPage > index, true, "Xem thêm");
                    });
                    observer.onError((message, code, type) -> {
                        setMoreButton(true, true, "Thử lại");
                        showError(message);
                    });
                });
    }

    private void openNotification(NotificationModel.Data item) {
        if (openingNotice) return;
        if (item.isRead) {
            showDetail(item);
            return;
        }
        openingNotice = true;
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onReadNotification(new DefaultIDRequestModel(item.id)),
                this, LoadingType.NOT, observer -> {
                    observer.onNext(result -> {
                        openingNotice = false;
                        NotificationModel.Data read = item.withRead(true);
                        notices.put(read.id, read);
                        refreshRows();
                        showDetail(read);
                    });
                    observer.onError((message, code, type) -> {
                        openingNotice = false;
                        showError(message);
                    });
                });
    }

    private void refreshRows() {
        adapter.setItems(new ArrayList<>(notices.values()), 0);
    }

    private void setMoreButton(boolean visible, boolean enabled, String title) {
        binding.btnMoreNotifications.setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.btnMoreNotifications.setText(title);
        binding.btnMoreNotifications.setEnabled(enabled);
    }

    private void showDetail(NotificationModel.Data item) {
        startActivity(new Intent(this, NotificationDetailActivity.class).putExtra("item", new Gson().toJson(item)));
    }

    private void showError(String message) {
        String displayed = message.trim().isEmpty() ? "Không tải được thông báo. Vui lòng thử lại." : message;
        Toast.makeText(this, displayed, Toast.LENGTH_SHORT).show();
    }
}
