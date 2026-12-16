package com.greenlightvietnam.greenlight.data.rest;

import android.text.TextUtils;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import java.net.URL;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
final class MockApi {
    private final Gson gson = new Gson();

    String respond(URL url, JavaHttpService.Request request) {
        String encoded = url.getPath();
        String path = encoded.startsWith("/api/") ? encoded.substring(5) : encoded;
        JsonObject arguments = new JsonObject();
        if (request.body() != null && encoded.startsWith("/api/")) {
            JsonElement body = gson.toJsonTree(request.body());
            if (body.isJsonObject()) arguments = body.getAsJsonObject();
        }
        Input input = new Input(url, request, arguments);
        Map<String, Object> result = success("Thành công");
        try {
            result.putAll(payload(path, input));
        } catch (IllegalArgumentException error) {
            result.putAll(failure(error.getMessage() == null ? "Dữ liệu không hợp lệ." : error.getMessage()));
        }
        return gson.toJson(result);
    }

    private Map<String, Object> payload(String path, Input input) {
        String token = input.request.header("token");
        String account = input.value("account").trim();
        String id = input.query("id");
        return switch (path) {
            case "mobile/account/login" -> profile(require(DemoStore.login(account, input.value("password")),
                    "Số điện thoại hoặc mật khẩu không đúng."));
            case "mobile/account/checktoken" -> session(token);
            case "mobile/refresh_token" -> session(input.value("refresh_token"));
            case "mobile/account/registry" -> {
                boolean enterprise = Boolean.parseBoolean(input.value("enterprise"));
                String company = enterprise ? input.value("company").trim() : null;
                String taxCode = enterprise ? input.value("tax_code").trim() : null;
                if (enterprise && (company.isEmpty() || !taxCode.matches("[0-9]{10,13}")
                        || input.value("business_certificate").trim().isEmpty())) {
                    throw new IllegalArgumentException("Vui lòng nhập thông tin doanh nghiệp và chọn giấy chứng nhận.");
                }
                DemoStore.register(account, input.value("name").trim(), input.value("password"), company, taxCode);
                yield Collections.emptyMap();
            }
            case "mobile/account/verify_otp" -> profile(DemoStore.confirmRegistration(account, input.value("otp")));
            case "mobile/account/forgotpassword" -> {
                DemoStore.forgot(account);
                yield Collections.emptyMap();
            }
            case "mobile/account/verify_otp_forgotpassword" -> {
                DemoStore.checkCode(account, "reset", input.value("otp"));
                yield Collections.emptyMap();
            }
            case "mobile/account/changePasswordForgot" -> {
                DemoStore.resetPassword(account, input.value("otp"), input.value("password"));
                yield success("Đã đặt lại mật khẩu.");
            }
            case "mobile/account/change_password" -> {
                DemoStore.changePassword(token, input.value("password"), input.value("password_new"));
                yield success("Đã đổi mật khẩu.");
            }
            case "mobile/user/kyc" -> {
                if ("GET".equals(input.request.method())) {
                    var owner = require(DemoStore.account(token), "Vui lòng đăng nhập lại.");
                    Map<String, Object> info = user(owner);
                    var form = owner.kycApplication;
                    boolean includeImages = "true".equals(input.query("images"));
                    if ("true".equals(input.query("details")) && form != null
                            && (includeImages || Integer.valueOf(1).equals(owner.kycStatus))) {
                        info.putAll(fields("has_kyc_application", true, "name", form.name, "email", form.email,
                                "address", form.address, "cccd", form.citizen_id, "birthday", form.dateOfBird,
                                "issueBy", form.issueBy, "sex", form.sex));
                        if (includeImages) {
                            info.put("citizenCard_front_url_original", form.citizenCard_front_url_original);
                            info.put("citizenCard_back_url_origina", form.citizenCard_back_url_origina);
                        }
                    }
                    yield fields("info", info);
                }
                DemoStore.updateProfile(token, input.value("name"), input.value("email"), input.value("address"));
                yield success("Đã cập nhật thông tin.");
            }
            case "mobile/user/kyc/application" -> {
                DemoStore.submitKyc(token, gson.fromJson(input.arguments,
                        com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel.class));
                yield success("Đã gửi hồ sơ xác minh.");
            }
            case "mobile/user/kyc/request" -> {
                DemoStore.requestKyc(token);
                yield Collections.emptyMap();
            }
            case "article/detail" -> data(fields("content", "<p>Green Light • bản mô phỏng trồng cây trên thiết bị.</p>"));
            case "mobile/config/projects" -> data(DemoStore.projects().stream().map(this::project).collect(Collectors.toList()));
            case "mobile/user/favorites" -> data(DemoStore.favorites(token).stream().map(this::project).collect(Collectors.toList()));
            case "mobile/config/project_dettail" -> {
                DemoStore.Project project = require(DemoStore.projectDetails(id), "Không tìm thấy dự án.");
                yield data(fields("id", project.id, "title", project.title, "address", project.address,
                        "area", project.area, "description", project.description, "content", TextUtils.htmlEncode(project.description),
                        "count_tree", 0, "occupancy", 0, "status", project.hidden ? 0 : 1,
                        "images", Collections.singletonList(DemoStore.image(project.image))));
            }
            case "mobile/config/tree" -> data(DemoStore.species.stream().map(this::tree).collect(Collectors.toList()));
            case "mobile/config/tree_dettail" -> data(tree(species(id)));
            case "mobile/config/get_package_invest" -> data(Arrays.asList(
                    investment("climate", "Doanh nhân khí hậu", 1, "image_home_banner_1"),
                    investment("accumulation", "Tích lũy", 2, "image_home_banner_2")));
            case "mobile/config/get_package" -> data(DemoStore.packs(input.query("project_id")).stream().map(pack ->
                    fields("_id", pack.id, "title", pack.title, "description", pack.trees + " cây mỗi gói",
                            "green", 0, "price", 0, "tree", pack.trees, "max", pack.max, "sale", pack.sale, "sort", 0,
                            "type", Collections.singletonList("person"), "image", DemoStore.image("ic_logo"), "updated_at", ""))
                    .collect(Collectors.toList()));
            case "mobile/transaction/add" -> createOrder(token, input);
            case "mobile/transaction/confirm_demo_payment" -> payment(DemoStore.pay(token, id));
            case "mobile/transaction/check_status_transaction" -> payment(DemoStore.registration(token, id));
            case "mobile/transaction/sum" -> {
                List<DemoStore.Registration> items = DemoStore.growingFor(token);
                int count = items.stream().mapToInt(item -> item.count).sum();
                yield fields("count_tree", count, "co2", count * 0.02,
                        "count_project", items.stream().map(item -> item.projectId).distinct().count(), "count_cer", items.size());
            }
            case "mobile/transaction/sum2" -> forest(token);
            case "mobile/config/estimate" -> estimate(input);
            case "mobile/user/history_invest" -> orders(token, integer(input.query("page")));
            case "mobile/econtract/create" -> {
                DemoStore.sign(token, input.value("id"));
                yield Collections.emptyMap();
            }
            case "mobile/user/certification" -> fields("page", 0, "list", DemoStore.visibleRegistrations(token).stream()
                    .filter(item -> item.status != DemoStore.Status.REJECTED)
                    .map(item -> fields("id", item.id, "image", DemoStore.certificate(item), "nameFile", item.project))
                    .collect(Collectors.toList()));
            case "mobile/user/wallet" -> data(fields("vnd", DemoStore.wallet(token).balance, "green", 500, "seed", 0));
            case "mobile/user/history_vn" -> wallet(token, input);
            case "mobile/user/notification" -> notifications(token, integer(input.request.header("index")));
            case "mobile/user/readNotification" -> {
                DemoStore.readNotification(token, input.value("id"));
                yield Collections.emptyMap();
            }
            case "mobile/user/history_green", "mobile/user/history_seed" ->
                    fields("index", 0, "list", Collections.emptyList(), "data", Collections.emptyList());
            case "mobile/config/ads" -> data(Arrays.asList(DemoStore.image("image_home_banner_1"),
                    DemoStore.image("image_home_banner_2"), DemoStore.image("image_home_banner_3")));
            case "mobile/config/qa", "mobile/config/news" -> data(Collections.emptyList());
            case "mobile/transaction/check_give" -> {
                var gift = DemoStore.nextGift(token);
                yield gift == null ? fields("gift", false) : fields("gift", true, "user", gift);
            }
            case "mobile/user/gifts" -> data(DemoStore.giftInbox(token));
            case "mobile/transaction/update_gift" -> {
                DemoStore.openGift(token, input.value("id"));
                yield Collections.emptyMap();
            }
            case "mobile/user/contact" -> data(fields("title", "Green Light", "phone", "", "email", "",
                    "time", "", "website", "", "address", ""));
            case "mobile/user/content_green", "mobile/user/content_seed", "mobile/user/content_vn" ->
                    data("Số dư và giao dịch mô phỏng trên thiết bị.");
            case "mobile/user/bank", "config/banks" -> fields("list", Collections.emptyList(), "data", Collections.emptyList());
            default -> resource(path, token, input);
        };
    }

    private Map<String, Object> createOrder(String token, Input input) {
        Map<String, Integer> quantities = new LinkedHashMap<>();
        JsonObject selected = input.arguments.getAsJsonObject("package_quantities");
        if (selected != null) selected.entrySet().forEach(entry -> quantities.put(entry.getKey(), entry.getValue().getAsInt()));
        JsonElement gift = input.arguments.get("info_send");
        TransactionTreeRequestModel.InfoSend recipient = gift != null && gift.isJsonObject()
                ? gson.fromJson(gift, TransactionTreeRequestModel.InfoSend.class) : null;
        if (recipient == null && Boolean.parseBoolean(input.value("give"))) {
            throw new IllegalArgumentException("Cần nhập người nhận quà.");
        }
        DemoStore.Registration order = DemoStore.create(token, input.value("project_id"), input.value("tree_id"), quantities,
                Long.parseLong(input.value("total")), recipient);
        return fields("transaction", fields("id", order.id, "bank", "Ví mô phỏng", "account_number", "—",
                "owner_account", "Green Light", "content_pay", "GL-" + shortId(order.id),
                "qr", DemoStore.image("ic_logo"), "gift_recorded", order.gift != null));
    }

    private Map<String, Object> forest(String token) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        long paid = 0, profit = 0;
        int trees = 0, counted = 0, missing = 0;
        List<Map<String, Object>> history = new ArrayList<>();
        for (var item : DemoStore.forestOrders(token, today)) {
            var order = item.order;
            var detail = item.profit;
            paid += detail.paidAmount == null ? 0 : detail.paidAmount;
            trees += order.count;
            if (detail.amount != null) {
                profit += detail.amount;
                counted++;
            }
            if (order.gift == null && detail.completedOn == null) missing++;
            history.add(fields("id", order.id, "count_tree", order.count, "project", order.project,
                    "project_id", order.projectId, "packs", order.packs, "certification", DemoStore.certificate(order),
                    "profit", detail, "received_gift", order.gift != null));
        }
        ForestModel.ProfitSummary summary = new ForestModel.ProfitSummary(today.toString(), profit, counted, missing, 0);
        return fields("data", fields("statis", Arrays.asList(statistic("Tổng tiền trồng cây", paid),
                statistic("Số cây đã trồng", trees), statistic("Diện tích ước tính", trees / 1000.0)), "profit", summary),
                "list_history", history);
    }

    private Map<String, Object> estimate(Input input) {
        String countText = input.query("count");
        if (!countText.matches("0*[1-9][0-9]*")) throw new IllegalArgumentException("Số cây phải là số nguyên từ 1 trở lên.");
        int count = integer(countText.replaceFirst("^0+", ""));
        if (count <= 0 || count > Defaults.MAX_PROFIT_TREE_COUNT) {
            throw new IllegalArgumentException("Số cây tối đa là 1.000.000.");
        }
        long capital = (long) species(input.query("tree_id")).price * count;
        List<Map<String, Object>> estimates = new ArrayList<>();
        for (int year = 1; year <= 5; year++) {
            estimates.add(fields("label", "Năm " + year, "total", capital * 8 * year / 100.0));
        }
        return data(fields("total", capital * 40 / 100.0, "estimate", estimates));
    }

    private Map<String, Object> orders(String token, int page) {
        String viewer = viewer(token);
        List<DemoStore.Registration> items = DemoStore.visibleRegistrations(token);
        long unsigned = items.stream().filter(order -> order.owner.equals(viewer) && !order.signed
                && order.status != DemoStore.Status.REJECTED).count();
        return fields("list", page <= 1 ? items.stream().map(item -> history(item, viewer)).collect(Collectors.toList())
                : Collections.emptyList(), "page", 0, "total", items.size(), "total_unsigned", unsigned);
    }

    private Map<String, Object> wallet(String token, Input input) {
        String start = input.query("start_time");
        String end = input.query("start_end");
        List<Map<String, Object>> items = new ArrayList<>();
        if (integer(input.query("index")) <= 1) {
            for (DemoStore.Ledger entry : DemoStore.wallet(token).ledger) {
                String date = entry.date.substring(0, 10);
                if ((!start.isEmpty() && date.compareTo(start) < 0) || (!end.isEmpty() && date.compareTo(end) > 0)) continue;
                items.add(fields("id", entry.id, "created_at", entry.date, "title", entry.title, "description", entry.description,
                        "cash_on_time", entry.balance, "diff", entry.amount, "registration_id", entry.registrationId,
                        "kind", entry.amount < 0 ? "PAYMENT" : "REFUND"));
            }
        }
        return fields("index", 0, "list", items);
    }

    private Map<String, Object> notifications(String token, int requested) {
        int page = Math.max(0, requested);
        List<DemoStore.Notice> notices = DemoStore.notifications(token);
        int offset = (int) Math.min((long) page * 30, notices.size());
        int end = Math.min(offset + 30, notices.size());
        List<Map<String, Object>> items = new ArrayList<>();
        for (DemoStore.Notice notice : notices.subList(offset, end)) {
            String title = "Đăng ký #" + shortId(notice.registrationId) + " · " + notice.status.label;
            items.add(fields("id", notice.id, "registration_id", notice.registrationId, "title", title,
                    "content", notice.reason == null ? title : title + "\nLý do: " + notice.reason,
                    "isRead", notice.read, "created_at", notice.date, "type", "registration_status"));
        }
        return fields("data", items, "index", end < notices.size() ? page + 1 : 0);
    }

    private Map<String, Object> resource(String path, String token, Input input) {
        List<String> parts = JavaHttpService.pathSegments(input.url);
        String id = parts.size() > 4 ? parts.get(4) : "";
        if (path.startsWith("mobile/user/favorites/")) {
            Boolean saved = switch (input.request.method()) {
                case "PUT" -> true;
                case "DELETE" -> false;
                default -> null;
            };
            return data(DemoStore.favorite(token, id, saved));
        }
        if (path.startsWith("mobile/user/registrations/")) {
            if (path.endsWith("/feedback")) {
                return data("POST".equals(input.request.method()) ? DemoStore.sendFeedback(token, id, input.value("content"))
                        : DemoStore.feedback(token, id, false));
            }
            String viewer = viewer(token);
            DemoStore.Registration order = DemoStore.visibleRegistrations(token).stream().filter(item -> item.id.equals(id))
                    .findFirst().orElse(null);
            return data(history(order == null ? DemoStore.registration(token, id) : order, viewer));
        }
        if (path.startsWith("admin/registrations/") && parts.size() > 3) {
            if (path.endsWith("/reply") && parts.size() > 5) {
                return data(DemoStore.replyFeedback(token, parts.get(3), parts.get(5), input.value("reply")));
            }
            if (path.endsWith("/feedback")) return data(DemoStore.feedback(token, parts.get(3), true));
        }
        return failure("Tính năng này chưa có dữ liệu mô phỏng.");
    }

    private static String viewer(String token) {
        DemoStore.Account account = DemoStore.account(token);
        return account == null ? null : account.phone;
    }

    private static DemoStore.Species species(String id) {
        return require(DemoStore.species.stream().filter(item -> item.id.equals(id)).findFirst().orElse(null),
                "Vui lòng chọn loài cây.");
    }

    private static String shortId(String id) {
        return id.substring(0, Math.min(id.length(), 8)).toUpperCase(Locale.ROOT);
    }

    private static Map<String, Object> success(String message) {
        return fields("error", false, "code", "0000", "msg", message);
    }

    private static Map<String, Object> failure(String message) {
        return fields("error", true, "msg", message);
    }

    private static Map<String, Object> data(Object value) {
        return fields("data", value);
    }

    private Map<String, Object> session(String token) {
        DemoStore.Account account = DemoStore.account(token);
        return account == null ? failure("Phiên đăng nhập đã hết hạn.") : profile(account);
    }

    private Map<String, Object> profile(DemoStore.Account account) {
        return fields("access_token", account.token, "refresh_token", account.token, "user", user(account));
    }

    private Map<String, Object> user(DemoStore.Account account) {
        int status = account.kycStatus == null ? -1 : account.kycStatus;
        return fields("id", account.phone, "name", account.name, "phone", account.phone, "phone_number", account.phone,
                "email", account.email, "address", account.address, "account_role", account.role, "isVerify", status, "status", status);
    }

    private Map<String, Object> tree(DemoStore.Species tree) {
        return fields("_id", tree.id, "id", tree.id, "name", tree.name, "description", tree.description, "content", tree.description,
                "price", tree.price, "image", DemoStore.image("image_home_banner_1"), "count_planted", 0);
    }

    private Map<String, Object> project(DemoStore.Project project) {
        return fields("_id", project.id, "title", project.title, "address", project.address, "description", project.description,
                "content", project.description, "image", DemoStore.image(project.image), "lat", project.lat, "lng", project.lng,
                "status", project.hidden ? 0 : 1, "updated_at", "");
    }

    private Map<String, Object> investment(String id, String title, int flow, String image) {
        String picture = DemoStore.image(image);
        return fields("_id", id, "title", title, "type_flow", flow, "profit", 8.0, "profit_status", true,
                "description", "Chọn dự án, loài cây và gói trồng phù hợp.", "content", "Đăng ký trồng cây tại các dự án Green Light.",
                "benefit", "Theo dõi cây đã đăng ký trong khu rừng của bạn.", "image_mobile", picture, "image_mobile_invest", picture,
                "image_web", picture, "icon", DemoStore.image("ic_logo"), "type", Collections.singletonList("person"));
    }

    private Map<String, Object> payment(DemoStore.Registration order) {
        boolean paid = order.getPaid() && order.status != DemoStore.Status.REJECTED;
        return fields("status", paid ? 2 : 0, "certification", paid ? DemoStore.certificate(order) : "");
    }

    private Map<String, Object> statistic(String title, Number value) {
        return fields("title", title, "type", "", "value", value);
    }

    private Map<String, Object> history(DemoStore.Registration order, String viewer) {
        boolean gift = !Objects.equals(order.owner, viewer);
        boolean rejected = order.status == DemoStore.Status.REJECTED;
        return fields("_id", order.id, "certification_url", order.getPaid() && !rejected ? DemoStore.certificate(order) : "",
                "count_package", order.packageCount, "count_tree", order.count, "created_at", order.created,
                "package_title", order.packs, "project_title", order.project, "tree_title", order.tree, "total", order.total,
                "sign", gift || order.signed || rejected ? 1 : 0, "received_gift", gift, "image", DemoStore.image("image_home_banner_1"),
                "registration_status", order.status.label, "rejection_reason", order.rejectionReason == null ? "" : order.rejectionReason,
                "registration_status_code", order.status.name());
    }

    private static int integer(String text) {
        try { return Integer.parseInt(text); } catch (NumberFormatException invalid) { return 0; }
    }

    private static <T> T require(T value, String message) {
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    private static Map<String, Object> fields(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) result.put((String) pairs[i], pairs[i + 1]);
        return result;
    }

    private static final class Input {
        final URL url;
        final JavaHttpService.Request request;
        final JsonObject arguments;

        Input(URL url, JavaHttpService.Request request, JsonObject arguments) {
            this.url = url;
            this.request = request;
            this.arguments = arguments;
        }

        String value(String key) {
            JsonElement value = arguments.get(key);
            return value == null || value.isJsonNull() ? "" : value.getAsString();
        }

        String query(String key) {
            return JavaHttpService.queryValue(url, key);
        }
    }
}
