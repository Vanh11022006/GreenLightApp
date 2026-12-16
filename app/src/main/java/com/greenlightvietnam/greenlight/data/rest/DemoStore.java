package com.greenlightvietnam.greenlight.data.rest;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.util.Patterns;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class DemoStore {
    public static final String OTP = "123456";
    private static final long OPENING_BALANCE = 10_000_000;
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Gson GSON = new Gson();
    private static final Map<String, Long> codes = new LinkedHashMap<>();
    private static Context context;
    private static State state;

    private DemoStore() {
    }

    public enum Status {
        UNPAID("Chờ thanh toán"), PENDING("Chờ duyệt"), APPROVED("Đã duyệt"),
        REJECTED("Đã từ chối"), COMPLETED("Hoàn tất");

        public final String label;

        Status(String label) {
            this.label = label;
        }
    }

    public static final List<Species> species = Collections.unmodifiableList(Arrays.asList(
            new Species("lim", "Lim xanh", 100_000, "Cây gỗ bản địa, góp phần phục hồi thảm rừng."),
            new Species("sao", "Sao đen", 120_000, "Cây gỗ lớn tạo tán che phủ cho rừng."),
            new Species("go", "Gõ đỏ", 150_000, "Loài cây gỗ bản địa có giá trị bảo tồn.")
    ));

    public static final class Account {
        public final String phone;
        public String name;
        public String password;
        public String email;
        public String address;
        public final String role;
        public final String token;
        public final String businessName;
        public final String taxCode;
        public Integer kycStatus;
        public com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel kycApplication;

        public Account(
                String phone, String name, String password, String email, String address, String role,
                String token, String businessName, String taxCode, Integer kycStatus
        ) {
            this.phone = phone;
            this.name = name;
            this.password = password;
            this.email = email;
            this.address = address;
            this.role = role;
            this.token = token;
            this.businessName = businessName;
            this.taxCode = taxCode;
            this.kycStatus = kycStatus;
        }

        private Account copy(String phone, String password) {
            return new Account(phone, name, password, email, address, role, token, businessName, taxCode, kycStatus);
        }
    }

    public static final class Project {
        public final String id;
        public final String title;
        public final String address;
        public final String description;
        public final String image;
        public final int area;
        public final double lat;
        public final double lng;
        public final boolean hidden;

        public Project(
                String id, String title, String address, String description, String image, int area, double lat,
                double lng, boolean hidden
        ) {
            this.id = id;
            this.title = title;
            this.address = address;
            this.description = description;
            this.image = image;
            this.area = area;
            this.lat = lat;
            this.lng = lng;
            this.hidden = hidden;
        }

        public Project(String title, String address, String description) {
            this(newId(), title, address, description, "image_home_banner_1", 50, 11.56, 108.42, false);
        }

        public Project withDetails(String title, String address, String description, int area) {
            return new Project(id, title, address, description, image, area, lat, lng, hidden);
        }

        public Project withHidden(boolean value) {
            return new Project(id, title, address, description, image, area, lat, lng, value);
        }
    }

    public static final class Pack {
        public final String id;
        public final String title;
        public final int trees;
        public final int sale;
        public final int max;
        public final boolean hidden;
        public final String projectId;

        public Pack(String id, String title, int trees, int sale, int max, boolean hidden, String projectId) {
            this.id = id;
            this.title = title;
            this.trees = trees;
            this.sale = sale;
            this.max = max;
            this.hidden = hidden;
            this.projectId = projectId;
        }

        public Pack(String title, int trees, int sale, int max, String projectId) {
            this(newId(), title, trees, sale, max, false, projectId);
        }

        public Pack withDetails(String title, int trees, int sale, int max, String projectId) {
            return new Pack(id, title, trees, sale, max, hidden, projectId);
        }

        public Pack withHidden(boolean value) {
            return new Pack(id, title, trees, sale, max, value, projectId);
        }
    }

    public static final class Species {
        public final String id;
        public final String name;
        public final int price;
        public final String description;

        public Species(String id, String name, int price, String description) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.description = description;
        }

    }

    public static final class Registration {
        public final String id;
        public final String owner;
        public final String project;
        public final String projectId;
        public final String tree;
        public final String packs;
        public final int packageCount;
        public final int count;
        public final long total;
        public final String created;
        public Status status;
        public boolean signed;
        public String rejectionReason;
        public final Gift gift;
        public final Integer seedCost;

        public Registration(
                String id, String owner, String project, String projectId, String tree, String packs,
                int packageCount, int count, long total, String created, Status status, boolean signed,
                String rejectionReason, Gift gift, Integer seedCost
        ) {
            this.id = id;
            this.owner = owner;
            this.project = project;
            this.projectId = projectId;
            this.tree = tree;
            this.packs = packs;
            this.packageCount = packageCount;
            this.count = count;
            this.total = total;
            this.created = created;
            this.status = status;
            this.signed = signed;
            this.rejectionReason = rejectionReason;
            this.gift = gift;
            this.seedCost = seedCost;
        }

        public boolean getPaid() {
            return status != Status.UNPAID;
        }

        private Registration copy(String owner, String project) {
            return new Registration(id, owner, project, projectId, tree, packs, packageCount, count, total,
                    created, status, signed, rejectionReason, gift, seedCost);
        }
    }

    public static final class Gift {
        public final String recipient;
        public final String message;
        public final String sendAt;
        public boolean opened;

        public Gift(String recipient, String message, String sendAt, boolean opened) {
            this.recipient = recipient;
            this.message = message;
            this.sendAt = sendAt;
            this.opened = opened;
        }

    }

    public static final class Ledger {
        public final String id;
        public final String owner;
        public final String title;
        public final String description;
        public final long amount;
        public final long balance;
        public final String date;
        public final String registrationId;

        public Ledger(
                String id, String owner, String title, String description, long amount, long balance,
                String date, String registrationId
        ) {
            this.id = id;
            this.owner = owner;
            this.title = title;
            this.description = description;
            this.amount = amount;
            this.balance = balance;
            this.date = date;
            this.registrationId = registrationId;
        }

    }

    public static final class Notice {
        public final String id;
        public final String registrationId;
        public final String owner;
        public final Status status;
        public final String reason;
        public final String date;
        public boolean read;

        public Notice(
                String id, String registrationId, String owner, Status status, String reason, String date,
                boolean read
        ) {
            this.id = id;
            this.registrationId = registrationId;
            this.owner = owner;
            this.status = status;
            this.reason = reason;
            this.date = date;
            this.read = read;
        }

    }

    private static final class State {
        List<Account> accounts = new ArrayList<>();
        List<Account> pending = new ArrayList<>();
        List<Project> projects = new ArrayList<>();
        List<Pack> packs = new ArrayList<>();
        List<Registration> registrations = new ArrayList<>();
        List<Ledger> ledger = new ArrayList<>();
        List<Notice> notices = new ArrayList<>();
        Map<String, List<RegistrationAuditEntry>> registrationAudit = new LinkedHashMap<>();
        Map<String, Set<String>> favorites = new LinkedHashMap<>();
        Map<String, List<OrderFeedback>> feedback = new LinkedHashMap<>();
    }

    public static synchronized void initialize(Context application) {
        context = application.getApplicationContext();
        Account admin = demoAccount("0944088601", "Admin Test", "admin@greenlight.vn", "admin");
        Account user = demoAccount("0346578599", "Người dùng mẫu", "", "user");
        String saved = preferences().getString("state", null);
        state = saved == null ? defaultState(admin, user) : GSON.fromJson(saved, State.class);
        if (state.notices == null) state.notices = new ArrayList<>();
        if (state.registrationAudit == null) state.registrationAudit = new LinkedHashMap<>();
        if (state.favorites == null) state.favorites = new LinkedHashMap<>();
        if (state.feedback == null) state.feedback = new LinkedHashMap<>();
        boolean adminRepaired = repairDemoAccount(admin, "0989470520");
        boolean userRepaired = repairDemoAccount(user, "0901234567");
        List<Pack> shared = state.packs.stream().filter(pack -> pack.projectId == null).collect(Collectors.toList());
        if (!shared.isEmpty()) {
            state.packs.removeAll(shared);
            for (Project project : state.projects) {
                for (Pack pack : shared) {
                    state.packs.add(new Pack(project.id + ":" + pack.id, pack.title, pack.trees,
                            pack.sale, pack.max, pack.hidden, project.id));
                }
            }
        }
        if (saved == null || adminRepaired || userRepaired || !shared.isEmpty()) save();
    }

    private static State defaultState(Account admin, Account user) {
        State result = new State();
        Collections.addAll(result.accounts, admin, user);
        Collections.addAll(result.projects,
                new Project("lam-dong", "Phục hồi rừng Lâm Đồng", "Lâm Đồng", "Phục hồi độ che phủ bằng các loài cây bản địa.",
                        "image_home_banner_1", 50, 11.56, 108.42, false),
                new Project("dong-nai", "Trồng rừng Đồng Nai", "Đồng Nai", "Bổ sung cây bản địa và phục hồi sinh cảnh.",
                        "image_home_banner_2", 70, 11.35, 107.50, false),
                new Project("quang-nam", "Rừng xanh Quảng Nam", "Quảng Nam", "Góp phần giữ đất và bảo vệ nguồn nước.",
                        "image_home_banner_3", 90, 15.54, 108.02, false));
        Collections.addAll(result.packs,
                new Pack("one", "Gói 1 cây", 1, 0, 100, false, null),
                new Pack("five", "Gói 5 cây", 5, 5, 100, false, null),
                new Pack("ten", "Gói 10 cây", 10, 10, 100, false, null));
        return result;
    }

    private static Account demoAccount(String phone, String name, String email, String role) {
        return new Account(phone, name, hash(phone, OTP), email, "", role, newId(), null, null, null);
    }

    private static boolean repairDemoAccount(Account sample, String oldPhone) {
        String oldHash = hash(oldPhone, OTP);
        Account current = find(state.accounts, entry -> entry.phone.equals(sample.phone));
        if (current != null) {
            if (!current.role.equals(sample.role) || !current.password.equals(oldHash)
                    || current.password.equals(sample.password)) return false;
            current.password = sample.password;
            return true;
        }
        Account previous = find(state.accounts, entry -> entry.role.equals(sample.role) && entry.password.equals(oldHash)
                && (entry.phone.equals(oldPhone) || entry.phone.equals(sample.role)));
        if (previous == null || find(state.pending, entry -> entry.phone.equals(sample.phone)) != null) return false;
        state.accounts.set(state.accounts.indexOf(previous), previous.copy(sample.phone, sample.password));
        state.registrations.replaceAll(order -> order.owner.equals(previous.phone) ? order.copy(sample.phone, order.project) : order);
        state.ledger.replaceAll(entry -> entry.owner.equals(previous.phone)
                ? new Ledger(entry.id, sample.phone, entry.title, entry.description, entry.amount,
                        entry.balance, entry.date, entry.registrationId) : entry);
        return true;
    }

    private static SharedPreferences preferences() {
        return context.getSharedPreferences("greenlight_simulation", Context.MODE_PRIVATE);
    }

    private static void save() {
        preferences().edit().putString("state", GSON.toJson(state)).apply();
    }

    private static String hash(String phone, String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest((phone + ":" + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value));
            return hex.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }

    private static <T> T find(List<T> entries, Predicate<T> matches) {
        for (T item : entries) if (matches.test(item)) return item;
        return null;
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }

    private static <T> T require(T value, String message) {
        check(value != null, message);
        return value;
    }

    private static String value(String text) {
        return text == null ? "" : text;
    }

    private static <T> List<T> latestFirst(List<T> entries) {
        List<T> result = new ArrayList<>(entries);
        Collections.reverse(result);
        return result;
    }


    public static synchronized Account account(String token) {
        Account entry = find(state.accounts, item -> item.token.equals(token));
        return entry == null ? null : entry.copy(entry.phone, entry.password);
    }

    public static synchronized Account login(String phone, String password) {
        String digest = hash(phone, password);
        Account entry = find(state.accounts, item -> item.phone.equals(phone) && item.password.equals(digest));
        return entry == null ? null : entry.copy(entry.phone, entry.password);
    }

    public static synchronized void register(String phone, String name, String password, String businessName, String taxCode) {
        check(phone.matches("[0-9]{9,12}") && !name.trim().isEmpty() && password.length() >= 6,
                "Vui lòng kiểm tra số điện thoại, họ tên và mật khẩu.");
        check(find(state.accounts, item -> item.phone.equals(phone)) == null, "Số điện thoại đã được đăng ký.");
        state.pending.removeIf(item -> item.phone.equals(phone));
        state.pending.add(new Account(phone, name, hash(phone, password), "", "", "user", newId(),
                businessName, taxCode, null));
        issueCode(phone, "register");
        save();
    }

    public static synchronized Account confirmRegistration(String phone, String otp) {
        checkCode(phone, "register", otp);
        Account entry = require(find(state.pending, item -> item.phone.equals(phone)), "Vui lòng đăng ký lại.");
        state.pending.remove(entry);
        state.accounts.add(entry);
        codes.remove(codeKey(phone, "register"));
        save();
        return entry.copy(entry.phone, entry.password);
    }

    public static synchronized void forgot(String phone) {
        check(find(state.accounts, item -> item.phone.equals(phone)) != null, "Số điện thoại chưa đăng ký.");
        issueCode(phone, "reset");
    }

    private static String codeKey(String phone, String purpose) {
        return phone + ":" + purpose;
    }

    private static void issueCode(String phone, String purpose) {
        codes.put(codeKey(phone, purpose), System.currentTimeMillis() + 300_000);
    }

    public static synchronized void checkCode(String phone, String purpose, String otp) {
        check(OTP.equals(otp) && codes.getOrDefault(codeKey(phone, purpose), 0L) >= System.currentTimeMillis(),
                "Mã OTP sai hoặc đã hết hạn. Vui lòng thử lại.");
    }

    public static synchronized void resetPassword(String phone, String otp, String password) {
        checkCode(phone, "reset", otp);
        check(password.length() >= 6, "Mật khẩu cần ít nhất 6 ký tự.");
        require(find(state.accounts, item -> item.phone.equals(phone)), "Số điện thoại chưa đăng ký.").password = hash(phone, password);
        codes.remove(codeKey(phone, "reset"));
        save();
    }

    public static synchronized void changePassword(String token, String oldPassword, String newPassword) {
        Account entry = requireAccount(token);
        check(entry.password.equals(hash(entry.phone, oldPassword)), "Mật khẩu hiện tại không đúng.");
        check(newPassword.length() >= 6, "Mật khẩu cần ít nhất 6 ký tự.");
        entry.password = hash(entry.phone, newPassword);
        save();
    }

    public static synchronized void updateProfile(String token, String name, String email, String address) {
        Account entry = requireAccount(token);
        check(!name.trim().isEmpty(), "Vui lòng nhập họ tên.");
        check(email.trim().isEmpty() || Patterns.EMAIL_ADDRESS.matcher(email).matches(), "Email không hợp lệ.");
        entry.name = name;
        entry.email = email;
        entry.address = address;
        save();
    }

    private static Account requireAccount(String token) {
        return require(find(state.accounts, item -> item.token.equals(token)), "Vui lòng đăng nhập lại.");
    }

    private static void requireAdmin(String token) {
        check("admin".equals(requireAccount(token).role), "Bạn không có quyền quản trị.");
    }

    public static synchronized void requestKyc(String token) {
        Account entry = requireAccount(token);
        if (entry.kycStatus == null || entry.kycStatus == -1) {
            entry.kycStatus = 0;
            save();
        }
    }

    public static synchronized void submitKyc(String token,
            com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel form) {
        Account entry = requireAccount(token);
        check("user".equals(entry.role) && !Integer.valueOf(1).equals(entry.kycStatus),
                "Hồ sơ KYC đã được xác minh hoặc tài khoản không hợp lệ.");
        entry.kycApplication = form;
        entry.kycStatus = 0;
        save();
    }

    public static synchronized List<AdminKycRequests.Request> pendingKyc(String token) {
        requireAdmin(token);
        return state.accounts.stream().filter(item -> "user".equals(item.role) && Integer.valueOf(0).equals(item.kycStatus))
                .map(item -> new AdminKycRequests.Request(item.phone,
                        item.kycApplication == null ? item.name : item.kycApplication.name)).collect(Collectors.toList());
    }

    public static synchronized void approveKyc(String token, String phone) {
        requireAdmin(token);
        Account entry = require(find(state.accounts, item -> item.phone.equals(phone) && "user".equals(item.role)),
                "Không tìm thấy tài khoản.");
        check(Integer.valueOf(0).equals(entry.kycStatus) || Integer.valueOf(1).equals(entry.kycStatus),
                "Tài khoản chưa gửi yêu cầu xác minh KYC.");
        if (Integer.valueOf(1).equals(entry.kycStatus)) return;
        if (entry.kycApplication != null) {
            entry.name = entry.kycApplication.name;
            entry.email = entry.kycApplication.email;
            entry.address = entry.kycApplication.address;
        }
        entry.kycStatus = 1;
        save();
    }

    private static Account verifiedAccount(String token) {
        Account entry = requireAccount(token);
        check(Integer.valueOf(1).equals(entry.kycStatus), "Bạn cần được duyệt KYC trước khi sử dụng chức năng này.");
        return entry;
    }

    public static synchronized List<Project> projects() {
        return state.projects.stream().filter(project -> !project.hidden).collect(Collectors.toList());
    }

    static synchronized Project projectDetails(String id) {
        return find(state.projects, project -> project.id.equals(id));
    }

    public static synchronized List<Project> favorites(String token) {
        Set<String> ids = state.favorites.getOrDefault(requireAccount(token).phone, Collections.emptySet());
        List<Project> matches = new ArrayList<>();
        for (String id : latestFirst(new ArrayList<>(ids))) {
            Project project = find(state.projects, entry -> entry.id.equals(id));
            if (project != null) matches.add(project);
        }
        return matches;
    }

    public static synchronized FavoriteState favorite(String token, String id, Boolean saved) {
        String owner = requireAccount(token).phone;
        if (saved == null) return new FavoriteState(state.favorites.getOrDefault(owner, Collections.emptySet()).contains(id));
        if (saved) check(find(state.projects, item -> item.id.equals(id) && !item.hidden) != null,
                "Dự án đang ngừng nhận đăng ký.");
        Set<String> ids = state.favorites.computeIfAbsent(owner, ignored -> new LinkedHashSet<>());
        if (saved ? ids.add(id) : ids.remove(id)) save();
        return new FavoriteState(saved);
    }

    public static synchronized List<OrderFeedback> feedback(String token, String id, boolean admin) {
        if (admin) {
            requireAdmin(token);
            requireOrder(id);
        } else {
            registration(token, id);
        }
        return latestFirst(state.feedback.getOrDefault(id, Collections.emptyList()));
    }

    public static synchronized OrderFeedback sendFeedback(String token, String id, String raw) {
        registration(token, id);
        String content = validateFeedback(raw);
        OrderFeedback entry = new OrderFeedback(newId(), content, "Chờ trả lời");
        state.feedback.computeIfAbsent(id, ignored -> new ArrayList<>()).add(entry);
        save();
        return entry;
    }

    public static synchronized OrderFeedback replyFeedback(String token, String id, String entryId, String raw) {
        requireAdmin(token);
        List<OrderFeedback> entries = require(state.feedback.get(id), "Không tìm thấy phản hồi.");
        OrderFeedback entry = require(find(entries, item -> item.id.equals(entryId)), "Không tìm thấy phản hồi.");
        String reply = validateFeedback(raw);
        if (reply.equals(entry.reply)) return entry;
        check(entry.reply == null, "Phản hồi này đã được trả lời.");
        OrderFeedback updated = new OrderFeedback(entry.id, entry.content, "Đã trả lời", reply);
        entries.set(entries.indexOf(entry), updated);
        save();
        return updated;
    }

    private static String validateFeedback(String raw) {
        String content = raw.trim();
        check(!content.isEmpty() && content.length() <= 2000, "Nội dung phải có từ 1 đến 2.000 ký tự.");
        return content;
    }

    public static synchronized List<Pack> packs(String projectId) {
        if (find(state.projects, item -> item.id.equals(projectId) && !item.hidden) == null) return Collections.emptyList();
        return state.packs.stream().filter(pack -> Objects.equals(pack.projectId, projectId) && !pack.hidden)
                .collect(Collectors.toList());
    }

    public static synchronized List<Project> adminProjects(String token) {
        requireAdmin(token);
        return new ArrayList<>(state.projects);
    }

    public static synchronized List<Pack> adminPacks(String token) {
        requireAdmin(token);
        return new ArrayList<>(state.packs);
    }

    public static synchronized void saveProject(String token, Project project) {
        requireAdmin(token);
        check(!project.title.trim().isEmpty() && !project.address.trim().isEmpty() && !project.description.trim().isEmpty()
                && project.area > 0, "Vui lòng nhập tên, địa chỉ, mô tả và diện tích hợp lệ.");
        Project previous = find(state.projects, item -> item.id.equals(project.id));
        if (previous == null) state.projects.add(project);
        else state.projects.set(state.projects.indexOf(previous), project);
        save();
    }

    public static synchronized void savePack(String token, Pack pack) {
        requireAdmin(token);
        check(find(state.projects, project -> project.id.equals(pack.projectId)) != null, "Không tìm thấy dự án.");
        check(!pack.title.trim().isEmpty() && pack.trees >= 1 && pack.trees <= 100 && pack.sale >= 0 && pack.sale <= 99
                && pack.max >= 1 && pack.max <= 100, "Kiểm tra tên, số cây (1–100), giảm giá (0–99%) và giới hạn (1–100).");
        Pack previous = find(state.packs, entry -> entry.id.equals(pack.id));
        check(previous == null || Objects.equals(previous.projectId, pack.projectId), "Gói cây thuộc dự án khác.");
        if (previous == null) state.packs.add(pack);
        else state.packs.set(state.packs.indexOf(previous), pack);
        save();
    }

    public static synchronized Registration create(String token, String projectId, String treeId,
            Map<String, Integer> quantities, long expectedTotal, TransactionTreeRequestModel.InfoSend recipient) {
        Account owner = verifiedAccount(token);
        Gift gift = recipient == null ? null : gift(owner, recipient);
        Project project = require(find(projects(), item -> item.id.equals(projectId)), "Dự án đã ngừng nhận đăng ký.");
        Species tree = require(find(species, item -> item.id.equals(treeId)), "Loài cây không hợp lệ.");
        check(!quantities.isEmpty(), "Vui lòng chọn gói cây.");
        List<Pack> available = packs(projectId);
        List<String> labels = new ArrayList<>();
        int count = 0;
        long total = 0;
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            Pack pack = require(find(available, item -> item.id.equals(entry.getKey())), "Gói cây không còn khả dụng trong dự án này.");
            int quantity = entry.getValue();
            check(quantity >= 1 && quantity <= pack.max, "Số lượng gói vượt giới hạn.");
            int trees = pack.trees * quantity;
            count += trees;
            total += TreePackPricing.discountedTreePackPrice(tree.price, trees, pack.sale);
            labels.add(pack.title + " × " + quantity);
        }
        check(total == expectedTotal && total <= Integer.MAX_VALUE, "Giá gói đã thay đổi hoặc tổng tiền vượt giới hạn.");
        Registration order = new Registration(newId(), owner.phone, project.title, project.id, tree.name,
                String.join(", ", labels), quantities.size(), count, total, Instant.now().toString(),
                Status.UNPAID, false, null, gift, null);
        state.registrations.add(order);
        recordAudit(order.id, RegistrationAuditEntry.created(owner.name, order.created));
        save();
        return order.copy(order.owner, order.project);
    }

    private static Gift gift(Account owner, TransactionTreeRequestModel.InfoSend recipient) {
        String phone = value(recipient.phone).trim();
        String message = value(recipient.message).trim();
        check(phone.matches("0[0-9]{9}"), "Số điện thoại người nhận không hợp lệ.");
        check(!phone.equals(owner.phone), "Số điện thoại người nhận phải khác số của bạn.");
        check(find(state.accounts, account -> account.phone.equals(phone) && "user".equals(account.role)) != null,
                "Người nhận chưa có tài khoản GreenLight.");
        check(message.codePointCount(0, message.length()) <= 2000, "Lời nhắn tối đa 2.000 ký tự.");
        String sendAt = null;
        if (!value(recipient.timer).trim().isEmpty()) {
            try {
                DateTimeFormatter format = DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);
                sendAt = LocalDateTime.parse(recipient.timer, format).atZone(VIETNAM).toInstant().toString();
            } catch (java.time.DateTimeException error) {
                throw new IllegalArgumentException("Thời gian gửi quà không hợp lệ.", error);
            }
        }
        return new Gift(phone, message, sendAt, false);
    }

    public static synchronized Registration registration(String token, String id) {
        String owner = requireAccount(token).phone;
        Registration order = require(find(state.registrations, item -> item.id.equals(id) && item.owner.equals(owner)),
                "Không tìm thấy đăng ký.");
        return order.copy(order.owner, order.project);
    }

    private static Registration requireOrder(String id) {
        return require(find(state.registrations, item -> item.id.equals(id)), "Không tìm thấy đăng ký.");
    }


    public static synchronized Registration pay(String token, String id) {
        Account payer = verifiedAccount(token);
        Registration order = registration(token, id);
        if (order.getPaid()) {
            check(order.status != Status.REJECTED, "Đăng ký đã bị từ chối và hoàn tiền.");
            return order;
        }
        check(balance(order.owner) >= order.total, "Số dư ví mô phỏng không đủ.");
        certificate(order);
        Registration saved = requireOrder(id);
        saved.status = Status.PENDING;
        Ledger payment = addLedger(saved, "Thanh toán trồng cây", -saved.total);
        recordAudit(id, RegistrationAuditEntry.walletEntry(RegistrationEvent.PAID, payer.name, saved.status,
                payment.id, saved.total, payment.date));
        save();
        return saved.copy(saved.owner, saved.project);
    }

    public static synchronized List<Registration> adminRegistrations(String token) {
        requireAdmin(token);
        return state.registrations.stream().filter(Registration::getPaid)
                .sorted(Comparator.comparing((Registration order) -> Instant.parse(order.created)).reversed())
                .map(order -> order.copy(order.owner, order.project)).collect(Collectors.toList());
    }

    public static synchronized Map<String, String> adminMemberNames(String token) {
        requireAdmin(token);
        Map<String, String> names = new LinkedHashMap<>();
        for (Account account : state.accounts) names.put(account.phone, account.name);
        return names;
    }

    public static synchronized void updateStatus(String token, String id, Status status, String rejectionReason) {
        requireAdmin(token);
        Registration order = requireOrder(id);
        if (order.status == status
                && (status == Status.APPROVED || status == Status.REJECTED || status == Status.COMPLETED)) return;
        check((order.status == Status.PENDING && (status == Status.APPROVED || status == Status.REJECTED))
                || (order.status == Status.APPROVED && status == Status.COMPLETED), "Đăng ký đã được xử lý.");
        Ledger refund = null;
        if (status == Status.REJECTED) {
            String reason = value(rejectionReason).trim();
            check(!reason.isEmpty() && reason.length() <= 1000, "Vui lòng nhập lý do từ chối hợp lệ.");
            order.rejectionReason = reason;
            refund = addLedger(order, "Hoàn tiền đăng ký", order.total);
        }
        order.status = status;
        Account admin = requireAccount(token);
        recordAudit(id, new RegistrationAuditEntry(RegistrationEvent.valueOf(status.name()), admin.name, status, order.rejectionReason));
        if (refund != null) {
            recordAudit(id, RegistrationAuditEntry.walletEntry(RegistrationEvent.REFUNDED, "Hệ thống", null,
                    refund.id, refund.amount, Instant.now().toString()));
        }
        state.notices.add(new Notice(newId(), id, order.owner, status, order.rejectionReason, Instant.now().toString(), false));
        save();
    }

    public static synchronized AdminRegistrationAudit registrationAudit(String token, String id) {
        requireAdmin(token);
        Registration order = requireOrder(id);
        List<RegistrationAuditEntry> events = latestFirst(state.registrationAudit.getOrDefault(id, Collections.emptyList()));
        String paidOn = null;
        if (order.status == Status.COMPLETED && find(events, event -> event.event == RegistrationEvent.COMPLETED
                || event.event == RegistrationEvent.COMPLETION_DATE_ADDED) == null) {
            Ledger debit = find(state.ledger, item -> id.equals(item.registrationId) && item.amount < 0);
            if (debit != null) paidOn = Instant.parse(debit.date).atZone(VIETNAM).toLocalDate().toString();
        }
        return new AdminRegistrationAudit(events, paidOn);
    }

    public static synchronized AdminRegistrationAudit addCompletionDate(String token, String id, LocalDate date, String source) {
        String minimum = require(registrationAudit(token, id).completionDateMin,
                "Chỉ bổ sung ngày cho đơn đã hoàn tất, có giao dịch thanh toán và còn thiếu ngày hoàn tất.");
        check(!date.isBefore(LocalDate.parse(minimum)) && !date.isAfter(LocalDate.now(VIETNAM)),
                "Ngày hoàn tất phải nằm từ ngày thanh toán đến hôm nay theo giờ Việt Nam.");
        check(!source.trim().isEmpty() && source.length() <= 1000, "Vui lòng ghi nguồn xác nhận ngày hoàn tất.");
        recordAudit(id, RegistrationAuditEntry.completionDate(requireAccount(token).name, date.toString(), source.trim()));
        save();
        return registrationAudit(token, id);
    }

    private static void recordAudit(String id, RegistrationAuditEntry entry) {
        state.registrationAudit.computeIfAbsent(id, ignored -> new ArrayList<>()).add(entry);
    }

    public static synchronized List<Notice> notifications(String token) {
        String owner = requireAccount(token).phone;
        return latestFirst(state.notices).stream().filter(notice -> notice.owner.equals(owner))
                .map(notice -> new Notice(notice.id, notice.registrationId, notice.owner, notice.status,
                        notice.reason, notice.date, notice.read)).collect(Collectors.toList());
    }

    public static synchronized void readNotification(String token, String id) {
        String owner = requireAccount(token).phone;
        Notice notice = require(find(state.notices, item -> item.id.equals(id) && item.owner.equals(owner)),
                "Không tìm thấy thông báo.");
        if (!notice.read) {
            notice.read = true;
            save();
        }
    }

    public static synchronized void sign(String token, String id) {
        Registration order = registration(token, id);
        check(order.getPaid() && order.status != Status.REJECTED, "Đăng ký không còn hiệu lực.");
        requireOrder(id).signed = true;
        save();
    }

    public static synchronized List<Registration> registrations(String token) {
        String owner = requireAccount(token).phone;
        return latestFirst(state.registrations).stream().filter(order -> order.owner.equals(owner) && order.getPaid())
                .map(order -> order.copy(order.owner, order.project)).collect(Collectors.toList());
    }

    public static synchronized List<Registration> visibleRegistrations(String token) {
        String viewer = requireAccount(token).phone;
        return latestFirst(state.registrations).stream().filter(order -> order.getPaid() &&
                (order.owner.equals(viewer) || (order.gift != null && order.gift.recipient.equals(viewer)
                        && order.gift.opened && canReceiveGift(order)))).collect(Collectors.toList());
    }

    public static synchronized List<Registration> growingFor(String token) {
        String viewer = requireAccount(token).phone;
        return visibleRegistrations(token).stream()
                .filter(order -> canReceiveGift(order) && (!order.owner.equals(viewer) || order.gift == null))
                .collect(Collectors.toList());
    }

    public static synchronized CheckGiftModel.User nextGift(String token) {
        String recipient = requireAccount(token).phone;
        Registration order = find(state.registrations, item -> item.gift != null
                && item.gift.recipient.equals(recipient) && !item.gift.opened && canReceiveGift(item) && due(item.gift));
        return order == null ? null : giftDetails(order);
    }

    public static synchronized List<CheckGiftModel.User> giftInbox(String token) {
        String recipient = requireAccount(token).phone;
        return latestFirst(state.registrations).stream()
                .filter(order -> order.gift != null && order.gift.recipient.equals(recipient) && canReceiveGift(order) && due(order.gift))
                .map(DemoStore::giftDetails).collect(Collectors.toList());
    }

    private static CheckGiftModel.User giftDetails(Registration order) {
        Gift gift = order.gift;
        Account sender = require(find(state.accounts, account -> account.phone.equals(order.owner)), "Không tìm thấy người gửi.");
        return new CheckGiftModel.User(order.count, order.id, gift.message, sender.name, order.project,
                image("image_home_banner_1"), order.total, gift.opened);
    }

    public static synchronized void openGift(String token, String id) {
        String recipient = requireAccount(token).phone;
        Registration order = find(state.registrations, item -> item.id.equals(id));
        check(order != null && order.gift != null && order.gift.recipient.equals(recipient)
                && canReceiveGift(order) && due(order.gift), "Không tìm thấy quà tặng có thể mở.");
        if (!order.gift.opened) {
            order.gift.opened = true;
            save();
        }
    }

    private static boolean canReceiveGift(Registration order) {
        return order.status == Status.APPROVED || order.status == Status.COMPLETED;
    }

    private static boolean due(Gift gift) {
        return gift.sendAt == null || !Instant.parse(gift.sendAt).isAfter(Instant.now());
    }

    static final class ForestEntry {
        final Registration order;
        final ForestModel.ProfitDetail profit;

        ForestEntry(Registration order, ForestModel.ProfitDetail profit) {
            this.order = order;
            this.profit = profit;
        }
    }

    static final class WalletSnapshot {
        final long balance;
        final List<Ledger> ledger;

        WalletSnapshot(long balance, List<Ledger> ledger) {
            this.balance = balance;
            this.ledger = ledger;
        }
    }

    static synchronized List<ForestEntry> forestOrders(String token, LocalDate today) {
        List<ForestEntry> result = new ArrayList<>();
        for (Registration order : growingFor(token)) {
            if (order.status != Status.COMPLETED && order.gift == null) continue;
            List<RegistrationAuditEntry> entries = state.registrationAudit.getOrDefault(order.id, Collections.emptyList());
            RegistrationAuditEntry completedEvent = find(entries, entry -> entry.event == RegistrationEvent.COMPLETED);
            LocalDate completed = null;
            if (completedEvent != null) {
                completed = Instant.parse(completedEvent.createdAt).atZone(VIETNAM).toLocalDate();
            } else {
                RegistrationAuditEntry correction = find(entries, entry -> entry.completedOn != null);
                if (correction != null) completed = LocalDate.parse(correction.completedOn);
            }
            Long days = completed == null ? null : Math.max(0L, Math.min(1825L, ChronoUnit.DAYS.between(completed, today)));
            Long paid = order.gift == null ? order.total : null;
            Long profit = days != null && paid != null ? (paid * 8 * days + 18_250) / 36_500 : null;
            Project current = find(state.projects, project -> project.id.equals(order.projectId));
            Registration snapshot = order.copy(order.owner, current == null ? order.project : current.title);
            result.add(new ForestEntry(snapshot, new ForestModel.ProfitDetail(paid,
                    completed == null ? null : completed.toString(), days, profit)));
        }
        return result;
    }

    static synchronized WalletSnapshot wallet(String token) {
        String owner = requireAccount(token).phone;
        List<Ledger> ledger = latestFirst(state.ledger).stream().filter(entry -> entry.owner.equals(owner)).collect(Collectors.toList());
        return new WalletSnapshot(balance(owner), ledger);
    }

    private static long balance(String owner) {
        for (int index = state.ledger.size() - 1; index >= 0; index--) {
            Ledger entry = state.ledger.get(index);
            if (entry.owner.equals(owner)) return entry.balance;
        }
        return OPENING_BALANCE;
    }

    private static Ledger addLedger(Registration order, String title, long amount) {
        Ledger entry = new Ledger(newId(), order.owner, title, order.project, amount, balance(order.owner) + amount,
                Instant.now().toString(), order.id);
        state.ledger.add(entry);
        return entry;
    }

    public static String image(String name) {
        return "android.resource://" + BuildConfig.APPLICATION_ID + "/drawable/" + name;
    }

    public static synchronized String certificate(Registration order) {
        File file = new File(context.getFilesDir(), "certificate-" + order.id + ".png");
        if (file.exists()) return Uri.fromFile(file).toString();
        Bitmap bitmap = Bitmap.createBitmap(1000, 700, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(Color.rgb(247, 251, 244));
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.rgb(61, 171, 37));
            paint.setStrokeWidth(10);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(24, 24, 976, 676, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            drawLine(canvas, paint, "GREEN LIGHT", 130, 35, true);
            drawLine(canvas, paint, "CHỨNG CHỈ TRỒNG CÂY", 246, 56, true);
            paint.setColor(Color.rgb(30, 41, 59));
            String phone = order.gift == null ? order.owner : order.gift.recipient;
            Account recipient = require(find(state.accounts, account -> account.phone.equals(phone)), "Không tìm thấy người nhận.");
            drawLine(canvas, paint, recipient.name, 345, 42, true);
            drawLine(canvas, paint, order.count + " cây " + order.tree + "  •  " + order.project, 410, 30, false);
            drawLine(canvas, paint, "Mã đăng ký " + order.id.substring(0, 8).toUpperCase(Locale.ROOT), 497, 28, false);
            drawLine(canvas, paint, "Chứng chỉ mẫu • Thanh toán mô phỏng", 597, 25, false);
            try (FileOutputStream output = new FileOutputStream(file)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) throw new IOException("PNG encoding failed");
            }
        } catch (IOException error) {
            throw new IllegalStateException("Không lưu được chứng chỉ.", error);
        } finally {
            bitmap.recycle();
        }
        return Uri.fromFile(file).toString();
    }

    private static void drawLine(Canvas canvas, Paint paint, String text, float y, float size, boolean bold) {
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        paint.setTextSize(size);
        float width = paint.measureText(text);
        if (width > 860) paint.setTextSize(size * 860 / width);
        canvas.drawText(text, 500, y, paint);
    }
}
