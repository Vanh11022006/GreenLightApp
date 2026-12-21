package com.greenlightvietnam.greenlight.ui.demo;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.widget.TextViewCompat;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.AdminCatalog;
import com.greenlightvietnam.greenlight.data.rest.AdminCompletionDate;
import com.greenlightvietnam.greenlight.data.rest.AdminDecision;
import com.greenlightvietnam.greenlight.data.rest.AdminRegistrationAudit;
import com.greenlightvietnam.greenlight.data.rest.AdminRegistrations;
import com.greenlightvietnam.greenlight.data.rest.AdminRemoteApi;
import com.greenlightvietnam.greenlight.data.rest.DemoStore;
import com.greenlightvietnam.greenlight.data.rest.DemoStore.Pack;
import com.greenlightvietnam.greenlight.data.rest.DemoStore.Project;
import com.greenlightvietnam.greenlight.data.rest.DemoStore.Registration;
import com.greenlightvietnam.greenlight.data.rest.DemoStore.Status;
import com.greenlightvietnam.greenlight.data.rest.RegistrationAuditEntry;
import com.greenlightvietnam.greenlight.data.rest.RegistrationEvent;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.databinding.DialogAdminAccountBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.login.LogoutConfirmation;
import com.greenlightvietnam.greenlight.ui.profile.AccountInformationActivity;
import com.greenlightvietnam.greenlight.ui.profile.OrderFeedbackPanel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.greenlightvietnam.greenlight.data.rest.AdminRemoteApi.backendValue;
import static com.greenlightvietnam.greenlight.data.rest.TreePackPricing.discountedTreePackPrice;

public class AdminActivity extends DemoFormActivity {
    private static final int GREEN_TEXT = 0xFF24641B;
    private static final int GREEN_LINE = 0xFFACCAA6;
    private static final int HERO_BACKGROUND = 0xFFDDEFD7;
    private static final int INFO_BACKGROUND = 0xFFF0F4F8;
    private static final int DANGER_BACKGROUND = 0xFFFFF0F1;
    private static final int DANGER_TEXT = 0xFFA62830;
    private static final int DANGER_LINE = 0xFFF3CCD0;
    private enum ActionStyle { PRIMARY, OUTLINE, SOFT, DANGER, TEXT }

    private enum Tab {
        OVERVIEW("Tổng quan"), REGISTRATIONS("Đăng ký"), CATALOG("Danh mục"), KYC("KYC");
        final String title;
        Tab(String title) { this.title = title; }
    }

    private static final class TreePrice {
        final String id;
        final String name;
        final long price;

        TreePrice(String id, String name, long price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }
    }

    private static final class CatalogSnapshot {
        final AdminCatalog catalog;
        final List<TreePrice> prices;

        CatalogSnapshot(AdminCatalog catalog, List<TreePrice> prices) {
            this.catalog = catalog;
            this.prices = prices;
        }
    }

    private static final class Tone {
        final int background;
        final int text;

        Tone(int background, int text) {
            this.background = background;
            this.text = text;
        }
    }

    private final List<Status> filters = Arrays.asList(null, Status.PENDING, Status.APPROVED,
            Status.COMPLETED, Status.REJECTED);
    private final NumberFormat money = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    private final ZoneId vietnam = ZoneId.of("Asia/Ho_Chi_Minh");
    private final DateTimeFormatter auditTime = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy").withZone(vietnam);
    private final DateTimeFormatter completionDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Tab tab = Tab.OVERVIEW;
    private Status filter;
    private String query = "";
    private String detailId;
    private String catalogProjectId;
    private Runnable goBack;
    private AdminRegistrations orderData = new AdminRegistrations(Collections.emptyList(), Collections.emptyMap());
    private AdminCatalog catalogData = new AdminCatalog(Collections.emptyList(), Collections.emptyList());
    private List<TreePrice> treePrices = Collections.emptyList();
    private Disposable request;
    private Disposable auditRequest;
    private AdminRemoteApi remote;
    private final androidx.activity.result.ActivityResultLauncher<Intent> kycReview = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && tab == Tab.KYC) showTab();
            });
    private int ink, muted, primary, border, white, paleGreen;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state != null && state.containsKey("adminTab") ? state : null);
    }

    @Override
    public void onCreate() {
        if (!"admin".equals(AppLayerManager.getInstance().profileUser.user.account_role)) {
            finish();
            return;
        }
        tab = getIntent().getBooleanExtra("registrations", false) ? Tab.REGISTRATIONS : Tab.OVERVIEW;
        if (savedInstanceState != null) {
            String savedTab = savedInstanceState.getString("adminTab");
            if (savedTab != null) tab = Tab.valueOf(savedTab);
            String savedFilter = savedInstanceState.getString("filter");
            if (savedFilter != null) filter = Status.valueOf(savedFilter);
            query = savedInstanceState.getString("query", "");
            detailId = savedInstanceState.getString("detailId");
            catalogProjectId = savedInstanceState.getString("catalogProjectId");
        }
        setupChrome();
        binding.adminAccount.setOnClickListener(view -> showAccount());
        Tab[] tabs = Tab.values();
        for (Tab item : tabs) {
            TextView caption = text(item.title, 14, muted, false);
            caption.setGravity(Gravity.CENTER);
            caption.setSingleLine(true);
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(caption, 11, 14, 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
            binding.adminTabs.addTab(binding.adminTabs.newTab().setText(item.title).setCustomView(caption));
        }
        binding.adminTabs.selectTab(binding.adminTabs.getTabAt(tab.ordinal()));
        styleTab(binding.adminTabs.getTabAt(tab.ordinal()), true);
        binding.adminTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab selected) {
                styleTab(selected, true);
                tab = tabs[selected.getPosition()];
                refreshTab();
            }
            @Override public void onTabUnselected(TabLayout.Tab item) { styleTab(item, false); }
            @Override public void onTabReselected(TabLayout.Tab item) {}
        });
        refreshTab(detailId, catalogProjectId);
    }

    private void refreshTab() {
        refreshTab(null, null);
    }

    private void refreshTab(String orderId, String projectId) {
        if (tab == Tab.KYC) {
            showTab();
            return;
        }
        screen("Quản trị", null);
        if (RestAPI.serverMode) label("Đang tải dữ liệu…");
        Consumer<Throwable> error = failure -> {
            screen("Quản trị", null);
            label(message(failure, "Không tải được dữ liệu."));
            action("Thử lại", () -> refreshTab(orderId, projectId));
        };
        if (tab == Tab.CATALOG) {
            fetch(this::loadCatalog, result -> {
                catalogData = result.catalog;
                treePrices = result.prices;
                Project project = catalogData.projects.stream().filter(item -> item.id.equals(projectId))
                        .findFirst().orElse(null);
                if (project == null) showTab(); else showPacks(project);
            }, error);
        } else {
            fetch(() -> RestAPI.serverMode ? backendValue(adminApi().registrations(getToken()))
                    : new AdminRegistrations(DemoStore.adminRegistrations(getToken()),
                    DemoStore.adminMemberNames(getToken())), result -> {
                orderData = result;
                Registration order = result.registrations.stream().filter(item -> item.id.equals(orderId))
                        .findFirst().orElse(null);
                if (order == null) showTab(); else showRegistration(order);
            }, error);
        }
    }

    private AdminRemoteApi adminApi() {
        if (remote == null) remote = RestAPI.getAdminAPI();
        return remote;
    }

    private CatalogSnapshot loadCatalog() throws Exception {
        String token = getToken();
        List<TreePrice> prices = new ArrayList<>();
        AdminCatalog catalog;
        if (RestAPI.serverMode) {
            catalog = backendValue(adminApi().catalog(token));
            try {
                var result = backendValue(adminApi().trees(token));
                if (!result.error) {
                    for (var tree : result.data) prices.add(new TreePrice(tree.id, tree.name, tree.price));
                }
            } catch (Exception ignored) {
                // Projects remain available if the optional species prices fail to load.
            }
        } else {
            catalog = new AdminCatalog(DemoStore.adminProjects(token), DemoStore.adminPacks(token));
            for (DemoStore.Species species : DemoStore.species) prices.add(new TreePrice(null, species.name, species.price));
        }
        prices.sort(Comparator.comparingLong(tree -> tree.price));
        return new CatalogSnapshot(catalog, prices);
    }

    private <T> void fetch(Callable<T> operation, Consumer<T> done) {
        fetch(operation, done, error -> toast(message(error, "Yêu cầu thất bại.")));
    }

    private <T> void fetch(Callable<T> operation, Consumer<T> done, Consumer<Throwable> error) {
        if (request != null) request.dispose();
        if (RestAPI.serverMode) {
            request = Single.fromCallable(operation).subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread()).subscribe(done::accept, error::accept);
        } else {
            try {
                done.accept(operation.call());
            } catch (Exception failure) {
                error.accept(failure);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (request != null) request.dispose();
        if (auditRequest != null) auditRequest.dispose();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString("adminTab", tab.name());
        state.putString("filter", filter == null ? null : filter.name());
        state.putString("query", query);
        state.putString("detailId", detailId);
        state.putString("catalogProjectId", catalogProjectId);
        super.onSaveInstanceState(state);
    }

    @Override
    public void onBackPressed() {
        if (goBack == null) super.onBackPressed(); else goBack.run();
    }

    private void setupChrome() {
        ink = 0xFF1C283A;
        muted = 0xFF47576D;
        primary = getColor(R.color.colorPrimary);
        border = 0xFFDDE5EF;
        white = getColor(R.color.white);
        paleGreen = 0xFFE5F1E2;
        binding.getRoot().setBackgroundColor(white);
        binding.adminAccount.setTextColor(GREEN_TEXT);
        binding.adminAccount.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        binding.adminAccount.setBackgroundTintList(ColorStateList.valueOf(android.graphics.Color.TRANSPARENT));
        binding.adminAccount.setLetterSpacing(0);
        TextView title = findViewById(R.id.tvCategory);
        title.setTextColor(ink);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        ImageView back = findViewById(R.id.btnBack);
        back.setImageTintList(ColorStateList.valueOf(ink));
        LayerDrawable tabBackground = new LayerDrawable(new GradientDrawable[]{
                rounded(white, 0, null), rounded(border, 0, null)});
        tabBackground.setLayerHeight(1, unit(1));
        tabBackground.setLayerGravity(1, Gravity.BOTTOM);
        binding.adminTabs.setBackground(tabBackground);
        binding.adminTabs.setTabIndicatorFullWidth(false);
        binding.adminTabs.setSelectedTabIndicatorColor(primary);
        binding.adminTabs.setTabRippleColor(ColorStateList.valueOf(paleGreen));
        getWindow().setStatusBarColor(white);
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    }

    private void styleTab(TabLayout.Tab tab, boolean active) {
        if (tab != null && tab.getCustomView() instanceof TextView caption) {
            caption.setTextColor(active ? GREEN_TEXT : muted);
            caption.setTypeface(Typeface.DEFAULT, active ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void screen(String title, Runnable back) {
        if (auditRequest != null) auditRequest.dispose();
        render(title);
        goBack = back;
        View backButton = findViewById(R.id.btnBack);
        backButton.setVisibility(back == null ? View.GONE : View.VISIBLE);
        if (back != null) backButton.setOnClickListener(view -> back.run());
        binding.adminAccount.setVisibility(back == null ? View.VISIBLE : View.GONE);
        binding.adminTabs.setVisibility(back == null ? View.VISIBLE : View.GONE);
        binding.demoFormScroll.scrollTo(0, 0);
    }

    private void showTab() {
        detailId = null;
        catalogProjectId = null;
        screen("Quản trị", null);
        switch (tab) {
            case OVERVIEW -> showOverview();
            case REGISTRATIONS -> showRegistrations();
            case CATALOG -> showProjects();
            case KYC -> showKycRequests();
        }
    }

    private void openRegistrations(Status status) {
        filter = status;
        query = "";
        binding.adminTabs.selectTab(binding.adminTabs.getTabAt(Tab.REGISTRATIONS.ordinal()));
    }

    private void showOverview() {
        var registrations = orderData.registrations;
        var counts = registrations.stream().collect(Collectors.groupingBy(item -> item.status, Collectors.counting()));
        long pending = counts.getOrDefault(Status.PENDING, 0L);
        LinearLayout hero = panel(null, getContent(), 18);
        hero.setBackground(rounded(HERO_BACKGROUND, 22, null));
        hero.addView(text("Quản trị Greenlight", 22, GREEN_TEXT, true));
        hero.addView(text(pending == 0 ? "Không có đơn trồng cây chờ duyệt"
                : pending + " đơn trồng cây đang chờ duyệt", 14, GREEN_TEXT, false), topMargin(-1, 7));
        MaterialButton entry = adminButton(pending == 0 ? "Xem lịch sử" : "Xử lý yêu cầu",
                ActionStyle.OUTLINE, () -> openRegistrations(pending == 0 ? null : Status.PENDING));
        hero.addView(entry, topMargin(-2, 12));
        LinearLayout counters = new LinearLayout(this);
        append(getContent(), counters, 20);
        for (Status status : new Status[]{Status.PENDING, Status.APPROVED, Status.COMPLETED}) {
            long count = counts.getOrDefault(status, 0L);
            Tone tone = tone(status);
            LinearLayout counter = column();
            counter.setGravity(Gravity.CENTER);
            counter.setBackground(ripple(tone.background, 16, null));
            counter.setPadding(unit(3), unit(11), unit(3), unit(11));
            counter.setMinimumHeight(unit(74));
            counter.setContentDescription(status.label + ": " + count);
            counter.setFocusable(true);
            counter.setOnClickListener(view -> openRegistrations(status));
            TextView number = text(String.valueOf(count), 24, tone.text, true);
            number.setGravity(Gravity.CENTER);
            counter.addView(number);
            TextView caption = text(status.label, 13, tone.text, true);
            caption.setGravity(Gravity.CENTER);
            counter.addView(caption);
            var params = new LinearLayout.LayoutParams(0, -1, 1);
            if (status != Status.PENDING) params.setMarginStart(unit(8));
            counters.addView(counter, params);
        }
        append(getContent(), text("Đơn trồng cây mới nhất", 20, ink, true), 10);
        if (registrations.isEmpty()) {
            panel("Chưa có đăng ký", getContent(), 14)
                    .addView(text("Đăng ký đã thanh toán sẽ xuất hiện tại đây.", 14, muted, false));
        }
        registrations.stream().limit(3).forEach(item -> registrationCard(item, getContent()));
    }

    private void showRegistrations() {
        EditText search = input("Tìm theo mã đăng ký hoặc tên người dùng", query);
        search.setSingleLine(true);
        Spinner picker = new Spinner(this);
        List<String> choices = new ArrayList<>();
        for (Status status : filters) {
            choices.add(status == null ? "Tất cả trạng thái" : status == Status.REJECTED ? "Từ chối" : status.label);
        }
        picker.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, choices));
        picker.setContentDescription("Lọc trạng thái đăng ký");
        picker.setSelection(filters.indexOf(filter), false);
        getContent().addView(picker, new LinearLayout.LayoutParams(-1, unit(48)));
        LinearLayout rows = column();
        getContent().addView(rows);
        Runnable refresh = () -> renderRegistrations(rows);
        picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filter = filters.get(position);
                refresh.run();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        afterChange(search, () -> {
            query = search.getText().toString();
            refresh.run();
        });
        refresh.run();
    }

    private void renderRegistrations(LinearLayout rows) {
        rows.removeAllViews();
        String keyword = normalize(query.trim().replaceFirst("^#", ""));
        for (Registration item : orderData.registrations) {
            if ((filter == null || item.status == filter) && (normalize(item.id).contains(keyword)
                    || normalize(orderData.names.getOrDefault(item.owner, "")).contains(keyword))) {
                registrationCard(item, rows);
            }
        }
        if (rows.getChildCount() == 0) label("Không tìm thấy đăng ký.", rows);
    }

    private void registrationCard(Registration item, LinearLayout parent) {
        LinearLayout card = panel(null, parent, 14);
        card.setBackground(ripple(white, 16, border));
        card.setFocusable(true);
        card.setOnClickListener(view -> showRegistration(item));
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text(orderCode(item), 18, ink, true), new LinearLayout.LayoutParams(0, -2, 1));
        Tone colors = tone(item.status);
        top.addView(badge(item.status.label, colors.background, colors.text));
        card.addView(top);
        card.addView(text(orderData.names.getOrDefault(item.owner, item.owner), 15, ink, true), topMargin(-1, 8));
        card.addView(text(item.project + " · " + item.count + " cây", 14, muted, false), topMargin(-1, 3));
    }

    private void showKycRequests() {
        append(getContent(), text("Yêu cầu xác minh", 22, ink, true), 5);
        append(getContent(), text("Tài khoản đang chờ duyệt hồ sơ", 15, muted, false), 18);
        LinearLayout rows = column();
        getContent().addView(rows);
        label("Đang tải yêu cầu…", rows);
        fetch(() -> RestAPI.serverMode ? backendValue(adminApi().pendingKyc(getToken())).data
                : DemoStore.pendingKyc(getToken()), requests -> {
            if (rows.getParent() != getContent()) return;
            rows.removeAllViews();
            if (requests.isEmpty()) label("Không có yêu cầu KYC chờ duyệt.", rows);
            for (var item : requests) {
                LinearLayout card = panel(null, rows, 14);
                LinearLayout identity = new LinearLayout(this);
                identity.setGravity(Gravity.CENTER_VERTICAL);
                ImageView avatar = new ImageView(this);
                avatar.setImageResource(R.drawable.ic_user);
                avatar.setImageTintList(ColorStateList.valueOf(GREEN_TEXT));
                avatar.setBackground(rounded(paleGreen, 24, null));
                avatar.setPadding(unit(11), unit(11), unit(11), unit(11));
                avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                identity.addView(avatar, new LinearLayout.LayoutParams(unit(44), unit(44)));
                LinearLayout names = column();
                LinearLayout.LayoutParams identityParams = new LinearLayout.LayoutParams(0, -2, 1);
                identityParams.setMarginStart(unit(12));
                identity.addView(names, identityParams);
                names.addView(text(item.name, 17, ink, true));
                names.addView(text(maskedPhone(item.phone), 14, muted, false), topMargin(-1, 3));
                append(card, identity, 12);
                if (BuildConfig.SHARED_SERVER) {
                    adminAction(card, "Xem hồ sơ KYC", ActionStyle.OUTLINE,
                            () -> kycReview.launch(new Intent(this, AccountInformationActivity.class)
                            .putExtra(AccountInformationActivity.REVIEW_PHONE, item.phone)));
                    continue;
                }
                adminAction(card, "Duyệt KYC", ActionStyle.OUTLINE, () -> new AlertDialog.Builder(this)
                        .setTitle("Duyệt KYC mô phỏng").setMessage(item.name + " · " + item.phone)
                        .setNegativeButton("Hủy", null).setPositiveButton("Xác nhận", (dialog, which) ->
                                fetch(() -> {
                                    if (RestAPI.serverMode) backendValue(adminApi().approveKyc(getToken(), item.phone));
                                    else DemoStore.approveKyc(getToken(), item.phone);
                                    return true;
                                }, ignored -> {
                                    if (rows.getParent() == getContent()) showTab();
                                })).show());
            }
        }, error -> {
            if (rows.getParent() != getContent()) return;
            rows.removeAllViews();
            label(message(error, "Không tải được yêu cầu KYC."), rows);
            action("Thử lại", rows, this::showTab);
        });
    }

    private void showRegistration(Registration item) {
        detailId = item.id;
        screen("Chi tiết đăng ký", this::showTab);
        LinearLayout summary = panel(null, getContent(), 16);
        summary.setBackground(rounded(INFO_BACKGROUND, 18, null));
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text(orderCode(item), 23, ink, true), new LinearLayout.LayoutParams(0, -2, 1));
        Tone status = tone(item.status);
        heading.addView(badge(item.status.label, status.background, status.text));
        append(summary, heading, 10);
        detailRow(summary, "Người dùng", orderData.names.getOrDefault(item.owner, item.owner));
        detailRow(summary, "Dự án", item.project);
        detailRow(summary, "Loài cây", item.tree);
        detailRow(summary, "Gói cây", item.packs);
        detailRow(summary, "Số cây", item.count + " cây");
        detailRow(summary, item.seedCost == null ? "Số tiền mô phỏng" : "Điểm đổi quà",
                item.seedCost == null ? money.format(item.total) + " ₫" : money.format(item.seedCost) + " Seed");
        if (item.rejectionReason != null && !item.rejectionReason.trim().isEmpty()) {
            section("Lý do từ chối", item.rejectionReason);
        }
        switch (item.status) {
            case PENDING -> {
                adminAction(getContent(), "Duyệt đăng ký", ActionStyle.PRIMARY,
                        () -> changeStatus(item, Status.APPROVED));
                adminAction(getContent(), item.seedCost == null ? "Từ chối và hoàn tiền" : "Từ chối và hoàn Seed",
                        ActionStyle.DANGER, () -> reject(item));
            }
            case APPROVED -> adminAction(getContent(), "Đánh dấu hoàn tất", ActionStyle.PRIMARY,
                    () -> changeStatus(item, Status.COMPLETED));
            default -> { }
        }
        LinearLayout entries = column();
        getContent().addView(text("Nhật ký xử lý", 20, ink, true), topMargin(-1, 12));
        append(getContent(), entries, 12);
        loadAudit(item, entries);
        new OrderFeedbackPanel(this, repository, panel(null, getContent(), 14), item.id, true).refresh();
    }

    private void loadAudit(Registration item, LinearLayout rows) {
        rows.removeAllViews();
        if (!RestAPI.serverMode) {
            showAudit(item, rows, DemoStore.registrationAudit(getToken(), item.id), false);
            return;
        }
        append(rows, text("Đang tải nhật ký…", 14, muted, false), 0);
        auditRequest = Single.fromCallable(() -> backendValue(adminApi().registrationAudit(getToken(), item.id)))
                .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe(audit -> showAudit(item, rows, audit, false), error -> {
                    rows.removeAllViews();
                    append(rows, text("Không tải được nhật ký xử lý.", 14, muted, false), 5);
                    action("Thử lại", rows, false, () -> loadAudit(item, rows));
                });
    }

    private void showAudit(Registration item, LinearLayout rows, AdminRegistrationAudit audit, boolean expanded) {
        rows.removeAllViews();
        List<RegistrationAuditEntry> events = audit.data;
        if (item.status == Status.COMPLETED && events.stream().noneMatch(entry ->
                entry.event == RegistrationEvent.COMPLETED || entry.event == RegistrationEvent.COMPLETION_DATE_ADDED)) {
            append(rows, text("Chưa có ngày hoàn tất để tính", 14, muted, false), 5);
            if (audit.completionDateMin != null) {
                action("Bổ sung ngày hoàn tất", rows, false,
                        () -> showCompletionDialog(item, rows, LocalDate.parse(audit.completionDateMin)));
            }
        }
        if (events.isEmpty()) {
            append(rows, text("Chưa có nhật ký xử lý cho đơn này", 14, muted, false), 0);
            return;
        }
        int visible = expanded ? events.size() : Math.min(3, events.size());
        for (int i = 0; i < visible; i++) {
            append(rows, auditRow(item, events.get(i), i == 0, i == visible - 1), 0);
        }
        if (events.size() > 3) {
            action(expanded ? "Thu gọn" : "Xem toàn bộ (" + events.size() + ")", rows, false,
                    () -> showAudit(item, rows, audit, !expanded));
        }
    }

    private FrameLayout auditRow(Registration item, RegistrationAuditEntry entry, boolean first, boolean last) {
        boolean seed = entry.event == RegistrationEvent.SEED_REDEEMED || entry.event == RegistrationEvent.SEED_REFUNDED;
        String title = entry.event.title;
        if (entry.amount != null) title += " " + money.format(entry.amount) + (seed ? " Seed" : " ₫");
        String time;
        try {
            time = auditTime.format(Instant.parse(entry.createdAt));
        } catch (RuntimeException failure) {
            time = entry.createdAt;
        }
        List<String> details = new ArrayList<>();
        details.add((entry.completedOn == null ? "" : "Bổ sung lúc ") + time + " · " + entry.actorName);
        if (entry.completedOn != null) details.add("Hoàn tất ngày " + LocalDate.parse(entry.completedOn).format(completionDate));
        if (entry.completionSource != null) details.add("Nguồn xác nhận: " + entry.completionSource);
        if (entry.status != null) details.add("Trạng thái: " + entry.status.label);
        if (entry.event == RegistrationEvent.CREATED) details.add(item.packs + " · " + item.tree);
        if (entry.reason != null) details.add("Lý do: " + entry.reason);
        if (entry.walletEntryId != null) details.add("Mã giao dịch ví: " + entry.walletEntryId);
        FrameLayout row = new FrameLayout(this);
        LinearLayout content = column();
        content.setPadding(unit(27), unit(7), 0, unit(last ? 8 : 16));
        append(content, text(title, 15, ink, true), 3);
        TextView summary = text(String.join("\n", details), 13, muted, false);
        if (entry.walletEntryId != null) summary.setTextIsSelectable(true);
        content.addView(summary);
        row.addView(content, new FrameLayout.LayoutParams(-1, -2));
        if (!first || !last) {
            View line = new View(this);
            line.setBackgroundColor(GREEN_LINE);
            FrameLayout.LayoutParams lineParams = new FrameLayout.LayoutParams(unit(2), last ? unit(14) : -1);
            lineParams.setMarginStart(unit(8));
            if (first) lineParams.topMargin = unit(14);
            row.addView(line, lineParams);
        }
        View dot = new View(this);
        dot.setBackground(rounded(primary, 6, null));
        FrameLayout.LayoutParams dotParams = new FrameLayout.LayoutParams(unit(10), unit(10));
        dotParams.setMarginStart(unit(4));
        dotParams.topMargin = unit(9);
        row.addView(dot, dotParams);
        return row;
    }

    private void showCompletionDialog(Registration item, LinearLayout rows, LocalDate paidOn) {
        LocalDate today = LocalDate.now(vietnam);
        LinearLayout fields = column();
        fields.setPadding(unit(24), unit(8), unit(24), 0);
        append(fields, text("Từ " + paidOn.format(completionDate) + " đến "
                + today.format(completionDate) + " (giờ Việt Nam)", 14, muted, false), 8);
        MaterialButton dateButton = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        dateButton.setText("Chọn ngày hoàn tất");
        LocalDate[] selected = {null};
        dateButton.setOnClickListener(view -> {
            LocalDate start = selected[0] == null ? today : selected[0];
            DatePickerDialog picker = new DatePickerDialog(this, (input, year, month, day) -> {
                selected[0] = LocalDate.of(year, month + 1, day);
                dateButton.setText(selected[0].format(completionDate));
            }, start.getYear(), start.getMonthValue() - 1, start.getDayOfMonth());
            ZoneId local = ZoneId.systemDefault();
            picker.getDatePicker().setMinDate(paidOn.atStartOfDay(local).toInstant().toEpochMilli());
            picker.getDatePicker().setMaxDate(today.atStartOfDay(local).toInstant().toEpochMilli());
            picker.show();
        });
        append(fields, dateButton, 8);
        EditText source = multiline("Nguồn xác nhận (ví dụ: biên bản hoàn tất)");
        append(fields, source, 8);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Bổ sung ngày hoàn tất")
                .setView(fields).setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).show();
        View save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        View cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        save.setOnClickListener(view -> {
            LocalDate date = selected[0];
            String reference = value(source);
            if (date == null) toast("Vui lòng chọn ngày hoàn tất.");
            else if (reference.isEmpty()) source.setError("Vui lòng ghi nguồn xác nhận.");
            else {
                save.setEnabled(false);
                cancel.setEnabled(false);
                dialog.setCancelable(false);
                fetch(() -> RestAPI.serverMode
                        ? backendValue(adminApi().addCompletionDate(getToken(), item.id,
                                new AdminCompletionDate(date.toString(), reference)))
                        : DemoStore.addCompletionDate(getToken(), item.id, date, reference), updated -> {
                    dialog.dismiss();
                    showAudit(item, rows, updated, false);
                }, error -> {
                    save.setEnabled(true);
                    cancel.setEnabled(true);
                    dialog.setCancelable(true);
                    toast(message(error, "Không lưu được ngày hoàn tất."));
                });
            }
        });
    }

    private void changeStatus(Registration item, Status status) {
        new AlertDialog.Builder(this).setTitle(status.label).setMessage(item.project)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xác nhận", (dialog, which) -> updateRegistration(item, status, null)).show();
    }

    private void reject(Registration item) {
        EditText reason = multiline("Lý do từ chối");
        String refund = item.seedCost == null ? "Số tiền sẽ hoàn vào Ví mô phỏng: " + money.format(item.total) + " ₫"
                : "Số điểm sẽ hoàn: " + money.format(item.seedCost) + " Seed";
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(item.seedCost == null ? "Từ chối và hoàn tiền" : "Từ chối và hoàn Seed")
                .setMessage(refund).setView(reason).setNegativeButton("Hủy", null).setPositiveButton("Xác nhận", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            if (value(reason).isEmpty()) reason.setError("Vui lòng nhập lý do từ chối.");
            else {
                dialog.dismiss();
                updateRegistration(item, Status.REJECTED, value(reason));
            }
        });
    }

    private void updateRegistration(Registration item, Status status, String reason) {
        fetch(() -> {
            if (RestAPI.serverMode) return backendValue(adminApi().decide(getToken(), item.id, new AdminDecision(status, reason)));
            DemoStore.updateStatus(getToken(), item.id, status, reason);
            return DemoStore.adminRegistrations(getToken()).stream()
                    .filter(order -> order.id.equals(item.id)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("Không tìm thấy đăng ký sau khi cập nhật."));
        }, updated -> {
            List<Registration> orders = new ArrayList<>(orderData.registrations);
            orders.replaceAll(order -> order.id.equals(updated.id) ? updated : order);
            orderData = new AdminRegistrations(orders, orderData.names);
            showRegistration(updated);
        });
    }

    private void showProjects() {
        append(getContent(), text("Dự án trồng cây", 22, ink, true), 10);
        adminAction(getContent(), "Thêm dự án", ActionStyle.PRIMARY, () -> editProject(null));
        if (BuildConfig.SHARED_SERVER) {
            adminAction(getContent(), "Quản lý giá loài cây", ActionStyle.OUTLINE, this::showTreePrices);
        }
        LinearLayout projects = column();
        getContent().addView(projects, topMargin(-1, 10));
        if (catalogData.projects.isEmpty()) label("Chưa có dự án trồng cây.", projects);
        var counts = catalogData.packs.stream().collect(Collectors.groupingBy(pack -> pack.projectId, Collectors.counting()));
        for (Project project : catalogData.projects) {
            String state = project.hidden ? "Đã ẩn" : "Đang mở";
            LinearLayout card = panel(null, projects, 15);
            append(card, text(project.title, 18, ink, true), 7);
            append(card, text(project.address + " · " + counts.getOrDefault(project.id, 0L) + " gói cây",
                    14, muted, false), 0);
            card.addView(badge(state, project.hidden ? INFO_BACKGROUND : paleGreen,
                    project.hidden ? muted : GREEN_TEXT), topMargin(-2, 9));
            View space = new View(this);
            card.addView(space, new LinearLayout.LayoutParams(-1, unit(12)));
            adminAction(card, "Sửa dự án", ActionStyle.OUTLINE, () -> editProject(project));
            adminAction(card, "Quản lý gói cây", ActionStyle.SOFT, () -> showPacks(project));
            adminAction(card, project.hidden ? "Hiện dự án" : "Ẩn dự án", ActionStyle.TEXT,
                    () -> saveProject(project.withHidden(!project.hidden)));
        }
    }

    private void addTree() {
        screen("Thêm loài cây", this::showTreePrices);
        EditText name = input("Tên loài", "");
        EditText description = input("Mô tả", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText price = input("Đơn giá mỗi cây (VNĐ mô phỏng)", "", InputType.TYPE_CLASS_NUMBER);
        action("Lưu loài cây", () -> fetch(
                adminApi().createTree(getToken(), value(name), value(description), number(price, 0)), ignored -> refreshTab()));
    }

    private void showTreePrices() {
        screen("Giá loài cây", this::showTab);
        if (BuildConfig.SHARED_SERVER) {
            adminAction(getContent(), "Thêm loài cây", ActionStyle.PRIMARY, this::addTree);
        }
        if (treePrices.isEmpty()) label("Chưa có dữ liệu giá loài cây.");
        for (TreePrice tree : treePrices) {
            LinearLayout card = section(tree.name, tree.price > 0 ? money.format(tree.price) + " ₫/cây" : "Chưa có đơn giá");
            action("Sửa đơn giá", card, false, () -> {
                screen(tree.name, this::showTreePrices);
                EditText price = input("Đơn giá mỗi cây (VNĐ mô phỏng)",
                        tree.price > 0 ? Long.toString(tree.price) : "", InputType.TYPE_CLASS_NUMBER);
                action("Lưu đơn giá", () -> fetch(
                        adminApi().updateTreePrice(getToken(), tree.id, number(price, 0)), ignored -> refreshTab()));
            });
        }
    }

    private void editProject(Project project) {
        screen(project == null ? "Thêm dự án" : "Sửa dự án", this::showTab);
        EditText title = input("Tên dự án", project == null ? "" : project.title);
        EditText address = input("Địa chỉ", project == null ? "" : project.address);
        EditText description = input("Mô tả dự án", project == null ? "" : project.description,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText area = input("Diện tích (ha)", project == null ? "" : String.valueOf(project.area), InputType.TYPE_CLASS_NUMBER);
        action("Lưu dự án", () -> {
            Project current = project == null ? new Project("", "", "") : project;
            saveProject(current.withDetails(value(title), value(address), value(description), number(area, 0)));
        });
    }

    private void showPacks(Project project) {
        catalogProjectId = project.id;
        screen("Gói cây", this::showTab);
        label(project.title, true);
        action("Thêm gói cây", () -> editPack(project, null));
        List<Pack> packs = catalogData.packs.stream().filter(pack -> project.id.equals(pack.projectId))
                .collect(Collectors.toList());
        if (packs.isEmpty()) label("Dự án chưa có gói cây.");
        else if (treePrices.isEmpty()) {
            label("Không tải được giá theo loài.");
            action("Tải lại giá", false, () -> refreshTab(null, project.id));
        }
        for (Pack pack : packs) {
            LinearLayout card = section(pack.title + " · " + (pack.hidden ? "Đã ẩn" : "Đang mở"),
                    pack.trees + " cây/gói · Giảm " + pack.sale + "%");
            if (!treePrices.isEmpty()) addPackPrices(card, pack);
            action("Sửa gói cây", card, false, () -> editPack(project, pack));
            action(pack.hidden ? "Hiện gói cây" : "Ẩn gói cây", card, false, () -> {
                if (pack.hidden) savePack(project, pack.withHidden(false));
                else new AlertDialog.Builder(this).setTitle("Ẩn gói cây")
                        .setMessage("User sẽ không chọn được gói cho đơn mới. Đơn cũ vẫn giữ giá đã chốt.")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Ẩn gói", (dialog, which) -> savePack(project, pack.withHidden(true))).show();
            });
        }
    }

    private void addPackPrices(LinearLayout card, Pack pack) {
        label(priceRange(pack.trees, pack.sale), card);
        LinearLayout table = column();
        table.setVisibility(View.GONE);
        TextView toggle = text("Xem giá theo loài ▾", 14, primary, true);
        toggle.setPadding(0, unit(10), 0, unit(10));
        toggle.setFocusable(true);
        toggle.setOnClickListener(view -> {
            boolean expanded = table.getVisibility() != View.VISIBLE;
            table.setVisibility(expanded ? View.VISIBLE : View.GONE);
            toggle.setText(expanded ? "Ẩn giá theo loài ▴" : "Xem giá theo loài ▾");
        });
        card.addView(toggle);
        card.addView(table);
        renderPriceTable(table, pack.trees, pack.sale);
    }

    private void editPack(Project project, Pack pack) {
        screen(pack == null ? "Thêm gói cây" : "Sửa gói cây", () -> showPacks(project));
        EditText title = input("Tên gói", pack == null ? "" : pack.title);
        EditText trees = input("Số cây mỗi gói", pack == null ? "" : String.valueOf(pack.trees), InputType.TYPE_CLASS_NUMBER);
        EditText sale = input("Giảm giá (%)", String.valueOf(pack == null ? 0 : pack.sale), InputType.TYPE_CLASS_NUMBER);
        EditText max = input("Số gói tối đa mỗi lượt", String.valueOf(pack == null ? 100 : pack.max), InputType.TYPE_CLASS_NUMBER);
        LinearLayout preview = section("Xem trước giá");
        TextView summary = text("", 15, ink, true);
        LinearLayout table = column();
        preview.addView(summary);
        preview.addView(table);
        Runnable update = () -> {
            int count = number(trees, 0);
            int discount = number(sale, -1);
            table.setVisibility(View.GONE);
            if (count < 1 || count > 100 || discount < 0 || discount > 99) {
                summary.setText("Nhập số cây từ 1–100 và mức giảm từ 0–99%.");
            } else if (treePrices.isEmpty()) summary.setText("Không tải được giá theo loài.");
            else {
                renderPriceTable(table, count, discount);
                table.setVisibility(View.VISIBLE);
                summary.setText(priceRange(count, discount));
            }
        };
        afterChange(trees, update);
        afterChange(sale, update);
        update.run();
        action("Lưu gói cây", () -> {
            Pack current = pack == null ? new Pack("", 1, 0, 100, project.id) : pack;
            savePack(project, current.withDetails(value(title), number(trees, 0),
                    number(sale, -1), number(max, 0), project.id));
        });
    }

    private String priceRange(int trees, int discount) {
        var priced = treePrices.stream().filter(tree -> tree.price > 0).collect(Collectors.toList());
        String price = "Chưa có đơn giá VNĐ";
        if (!priced.isEmpty()) {
            long min = discountedTreePackPrice(priced.get(0).price, trees, discount);
            long max = discountedTreePackPrice(priced.get(priced.size() - 1).price, trees, discount);
            price = "Giá sau giảm: " + money.format(min) + (min == max ? "" : "–" + money.format(max)) + " ₫/gói";
        }
        return BuildConfig.SHARED_SERVER
                ? price + "\n" + money.format(discountedTreePackPrice(100, trees, discount)) + " Seed/gói" : price;
    }

    private void renderPriceTable(LinearLayout table, int trees, int discount) {
        table.removeAllViews();
        priceRow(table, true, "Loài cây", "Đơn giá mỗi cây", "Giá sau giảm / gói");
        for (TreePrice tree : treePrices) {
            if (tree.price <= 0) continue;
            long total = discountedTreePackPrice(tree.price, trees, discount);
            priceRow(table, false, tree.name, money.format(tree.price) + " ₫", money.format(total) + " ₫");
        }
    }

    private void priceRow(LinearLayout table, boolean header, String... cells) {
        LinearLayout row = new LinearLayout(this);
        if (header) row.setBackgroundColor(paleGreen);
        row.setPadding(unit(6), unit(6), unit(6), unit(6));
        for (int index = 0; index < cells.length; index++) {
            TextView view = text(cells[index], 13, header ? ink : muted, header);
            if (index > 0) view.setGravity(Gravity.END);
            row.addView(view, new LinearLayout.LayoutParams(0, -2, index == 2 ? 1.2f : 1));
        }
        table.addView(row);
    }

    private void saveProject(Project project) {
        fetch(() -> {
            if (RestAPI.serverMode) backendValue(adminApi().saveProject(getToken(), project));
            else DemoStore.saveProject(getToken(), project);
            return true;
        }, ignored -> refreshTab());
    }

    private void savePack(Project project, Pack pack) {
        fetch(() -> {
            if (RestAPI.serverMode) backendValue(adminApi().savePack(getToken(), pack));
            else DemoStore.savePack(getToken(), pack);
            return true;
        }, ignored -> refreshTab(null, project.id));
    }

    private void showAccount() {
        var user = AppLayerManager.getInstance().profileUser.user;
        var content = DialogAdminAccountBinding.inflate(getLayoutInflater());
        content.adminAccountName.setText(user.name == null || user.name.isBlank()
                ? getString(R.string.admin_account_role) : user.name);
        content.adminAccountPhone.setText(user.phone);
        content.adminAccountPhone.setVisibility(user.phone == null || user.phone.isBlank() ? View.GONE : View.VISIBLE);

        var dialog = new MaterialAlertDialogBuilder(this)
                .setBackground(rounded(white, 24, null))
                .setView(content.getRoot())
                .create();
        content.adminAccountClose.setOnClickListener(view -> dialog.dismiss());
        if (BuildConfig.SHARED_SERVER) {
            content.adminAccountCreateUser.setVisibility(View.VISIBLE);
            content.adminAccountCreateUser.setOnClickListener(view -> {
                dialog.dismiss();
                addMember();
            });
        }
        content.adminAccountDetails.setOnClickListener(view -> {
            dialog.dismiss();
            startActivity(new Intent(this, EditProfileActivity.class));
        });
        content.adminAccountLogout.setOnClickListener(view -> {
            dialog.dismiss();
            LogoutConfirmation.show(this);
        });
        dialog.show();
    }

    private void addMember() {
        screen("Tạo tài khoản thành viên", this::showTab);
        EditText phone = input("Số điện thoại", "", InputType.TYPE_CLASS_PHONE);
        EditText name = input("Họ và tên", "");
        EditText password = input("Mật khẩu ban đầu (ít nhất 16 ký tự)", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        action("Tạo tài khoản", () -> fetch(adminApi().createAccount(getToken(), value(phone), value(name),
                password.getText().toString()), ignored -> {
            toast("Đã tạo tài khoản. Thành viên có thể đăng nhập và đổi mật khẩu trong app.");
            showTab();
        }));
    }

    private Tone tone(Status status) {
        return switch (status) {
            case PENDING -> new Tone(0xFFFFF1D8, 0xFF805314);
            case APPROVED -> new Tone(0xFFEAF0FC, 0xFF304A7D);
            case COMPLETED -> new Tone(paleGreen, GREEN_TEXT);
            case REJECTED -> new Tone(0xFFFBE9E7, 0xFF8A3832);
            case UNPAID -> new Tone(getColor(R.color.backgroundEdt), muted);
        };
    }

    private static String maskedPhone(String phone) {
        if (phone == null || phone.length() < 4) return "••••";
        return phone.substring(0, 2) + "•• ••• ••" + phone.charAt(phone.length() - 1);
    }

    private TextView badge(String label, int background, int foreground) {
        TextView badge = text(label, 12, foreground, true);
        badge.setBackground(rounded(background, 18, null));
        badge.setPadding(unit(10), unit(5), unit(10), unit(5));
        return badge;
    }

    private void detailRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView key = text(label, 14, muted, false);
        key.setPadding(0, 0, unit(8), 0);
        row.addView(key, new LinearLayout.LayoutParams(0, -2, 2));
        TextView detail = text(value, 14, ink, true);
        detail.setGravity(Gravity.END);
        row.addView(detail, new LinearLayout.LayoutParams(0, -2, 3));
        parent.addView(row, topMargin(-1, 6));
    }

    private void adminAction(LinearLayout parent, String label, ActionStyle style, Runnable onClick) {
        append(parent, adminButton(label, style, onClick), style == ActionStyle.TEXT ? 0 : 8);
    }

    private MaterialButton adminButton(String label, ActionStyle style, Runnable onClick) {
        MaterialButton button = new MaterialButton(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setLetterSpacing(0);
        button.setTextSize(16);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setCornerRadius(unit(14));
        button.setMinHeight(unit(48));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setElevation(0);
        button.setStateListAnimator(null);
        button.setPadding(unit(12), unit(8), unit(12), unit(8));
        int background = switch (style) {
            case PRIMARY -> primary;
            case SOFT -> paleGreen;
            case DANGER -> DANGER_BACKGROUND;
            case TEXT -> android.graphics.Color.TRANSPARENT;
            case OUTLINE -> white;
        };
        button.setBackgroundTintList(ColorStateList.valueOf(background));
        button.setTextColor(style == ActionStyle.DANGER ? DANGER_TEXT : style == ActionStyle.PRIMARY ? 0xFF152B12 : GREEN_TEXT);
        if (style == ActionStyle.OUTLINE || style == ActionStyle.DANGER) {
            button.setStrokeWidth(unit(1));
            button.setStrokeColor(ColorStateList.valueOf(style == ActionStyle.DANGER ? DANGER_LINE : GREEN_LINE));
        }
        button.setOnClickListener(view -> onClick.run());
        return button;
    }

    private LinearLayout panel(String title, LinearLayout parent, int padding) {
        LinearLayout panel = column();
        panel.setBackground(rounded(white, 16, border));
        panel.setPadding(unit(padding), unit(padding), unit(padding), unit(padding));
        if (title != null) append(panel, text(title, 16, ink, true), 5);
        append(parent, panel, 10);
        return panel;
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private TextView text(String value, int size, int color, boolean strong) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (strong) text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return text;
    }

    private void append(LinearLayout parent, View child, int gap) {
        var params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = unit(gap);
        parent.addView(child, params);
    }

    private LinearLayout.LayoutParams topMargin(int width, int gap) {
        var params = new LinearLayout.LayoutParams(width, -2);
        params.topMargin = unit(gap);
        return params;
    }

    private GradientDrawable rounded(int color, int radius, Integer stroke) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(unit(radius));
        if (stroke != null) background.setStroke(unit(1), stroke);
        return background;
    }

    private RippleDrawable ripple(int color, int radius, Integer stroke) {
        return new RippleDrawable(ColorStateList.valueOf(getColor(R.color.transparentClick)),
                rounded(color, radius, stroke), null);
    }

    private EditText multiline(String hint) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1000)});
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        return field;
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private int unit(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private static String value(EditText field) {
        return field.getText().toString().trim();
    }

    private static int number(EditText field, int fallback) {
        try {
            return Integer.parseInt(value(field));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static String normalize(String input) {
        return Normalizer.normalize(input.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    private static String orderCode(Registration order) {
        return "#" + order.id.substring(0, Math.min(8, order.id.length())).toUpperCase(Locale.ROOT);
    }

    private static String message(Throwable error, String fallback) {
        return error.getMessage() == null ? fallback : error.getMessage();
    }

    private static void afterChange(EditText field, Runnable listener) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence input, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence input, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable input) { listener.run(); }
        });
    }
}
