package vn.greenlight.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

import static vn.greenlight.backend.ApiFailure.require;

@RestController
@RequestMapping("/api")
class MobileApi {
    private static final int MAX_PROFIT_TREE_COUNT = 1_000_000;
    private final Accounts accounts;
    private final Catalog catalog;
    private final Orders orders;
    private final JdbcClient db;
    private final ObjectMapper json;

    MobileApi(Accounts accounts, Catalog catalog, Orders orders, JdbcClient db, ObjectMapper json) {
        this.accounts = accounts;
        this.catalog = catalog;
        this.orders = orders;
        this.db = db;
        this.json = json;
    }

    @GetMapping("/health")
    Map<String, Object> health() {
        return ok("database", db.sql("SELECT 1").query(Integer.class).single() == 1);
    }

    @PostMapping("/mobile/account/login")
    Map<String, Object> login(@RequestBody JsonNode body) {
        return MobilePayloads.ok(accounts.login(s(body, "account"), s(body, "password")));
    }

    @PostMapping("/mobile/account/checktoken")
    Map<String, Object> session(@RequestHeader(value = "token", required = false) String token) {
        return MobilePayloads.ok(accounts.session(token));
    }

    @PostMapping("/mobile/refresh_token")
    Map<String, Object> refresh(@RequestBody JsonNode body) {
        return session(s(body, "refresh_token"));
    }

    @PostMapping("/mobile/account/logout")
    Map<String, Object> logout(@RequestHeader(value = "token", required = false) String token) {
        accounts.logout(token);
        return ok();
    }

    @PostMapping("/mobile/account/registry")
    Map<String, Object> register(@RequestBody JsonNode body) {
        boolean enterprise = body.path("enterprise").asBoolean();
        String company = enterprise ? s(body, "company") : null;
        String tax = enterprise ? s(body, "tax_code") : null;
        require(!enterprise || (!company.isBlank() && tax.matches("[0-9]{10,13}")
                && !s(body, "business_certificate").isBlank()), "Thông tin doanh nghiệp không hợp lệ.");
        accounts.register(s(body, "account"), s(body, "name"), s(body, "password"), company, tax, s(body, "code_ref"), s(body, "email"));
        return ok();
    }

    @PostMapping("/mobile/account/verify_otp")
    Map<String, Object> confirm(@RequestBody JsonNode body) {
        return MobilePayloads.ok(accounts.confirm(s(body, "account"), s(body, "otp")));
    }

    @PostMapping("/mobile/account/forgotpassword")
    Map<String, Object> forgot(@RequestBody JsonNode body) {
        accounts.forgot(s(body, "account"));
        var result = ok();
        result.put("msg", "Nếu tài khoản có email đã xác minh, mã sẽ được gửi đến email đó.");
        return result;
    }

    @PostMapping("/mobile/account/verify_otp_forgotpassword")
    Map<String, Object> checkOtp(@RequestBody JsonNode body) {
        String token = accounts.verifyResetOtp(s(body, "account"), s(body, "otp"));
        return token == null ? ok() : ok("reset_token", token);
    }

    @PostMapping("/mobile/account/changePasswordForgot")
    Map<String, Object> reset(@RequestBody JsonNode body) {
        accounts.reset(s(body, "account"), s(body, "otp"), s(body, "reset_token"), s(body, "password"));
        return ok();
    }

    @GetMapping("/mobile/user/verified-email")
    Map<String, Object> verifiedEmail(@RequestHeader(value = "token", required = false) String token) {
        return ok("verified_email", maskEmail(accounts.verifiedEmail(token)));
    }

    @PostMapping("/mobile/user/verified-email/request")
    Map<String, Object> requestEmail(@RequestHeader(value = "token", required = false) String token,
                                     @RequestBody JsonNode body) {
        accounts.sendEmailVerification(token, s(body, "email"), s(body, "password"));
        return ok();
    }

    @PostMapping("/mobile/user/verified-email/confirm")
    Map<String, Object> confirmEmail(@RequestHeader(value = "token", required = false) String token,
                                     @RequestBody JsonNode body) {
        accounts.confirmEmail(token, s(body, "otp"));
        return ok();
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        return at < 1 ? "" : email.substring(0, 1) + "•••" + email.substring(at);
    }

    @PostMapping("/mobile/account/change_password")
    Map<String, Object> changePassword(@RequestHeader(value = "token", required = false) String token,
                                       @RequestBody JsonNode body) {
        accounts.changePassword(token, s(body, "password"), s(body, "password_new"));
        return ok();
    }

    @GetMapping("/mobile/user/kyc")
    Map<String, Object> profile(@RequestHeader(value = "token", required = false) String token,
                                @RequestParam(defaultValue = "false") boolean details,
                                @RequestParam(defaultValue = "false") boolean images) {
        var owner = accounts.user(token);
        return ok("info", details ? accounts.kycDetails(owner, images) : owner.mobile());
    }

    @PostMapping("/mobile/user/kyc/application")
    Map<String, Object> submitKyc(@RequestHeader(value = "token", required = false) String token,
                                  @RequestBody JsonNode body) {
        int sex = switch (s(body, "sex")) {
            case "0" -> 0;
            case "1" -> 1;
            default -> -1;
        };
        accounts.submitKyc(token, new Accounts.KycApplication(s(body, "name"), s(body, "email"),
                s(body, "address"), s(body, "citizen_id"), s(body, "dateOfBird"), s(body, "issueBy"),
                sex, s(body, "citizenCard_front_url_original"),
                s(body, "citizenCard_back_url_origina")));
        return ok();
    }

    @PostMapping("/mobile/user/kyc")
    Map<String, Object> updateProfile(@RequestHeader(value = "token", required = false) String token,
                                       @RequestBody JsonNode body) {
        accounts.updateProfile(token, s(body, "name"), s(body, "email"), s(body, "address"));
        return ok();
    }

    @PostMapping("/mobile/user/kyc/request")
    Map<String, Object> requestKyc(@RequestHeader(value = "token", required = false) String token) {
        accounts.requestKyc(accounts.user(token).phone());
        return ok();
    }

    @GetMapping("/mobile/config/projects")
    Map<String, Object> projects() {
        return data(catalog.projects(false).stream().map(MobilePayloads::project).toList());
    }

    @GetMapping("/mobile/config/project_dettail")
    Map<String, Object> project(@RequestParam String id) {
        return data(MobilePayloads.project(catalog.project(id, false)));
    }

    @GetMapping("/mobile/config/get_package")
    Map<String, Object> packs(@RequestParam("project_id") String project) {
        require(!project.isBlank(), "Vui lòng chọn dự án.");
        return data(catalog.packs(project, false).stream().map(MobilePayloads::pack).toList());
    }

    @GetMapping("/mobile/config/tree")
    Map<String, Object> trees() {
        return data(catalog.trees().stream().map(MobilePayloads::tree).toList());
    }

    @GetMapping("/mobile/config/tree_dettail")
    Map<String, Object> tree(@RequestParam String id) {
        return data(MobilePayloads.tree(catalog.tree(id)));
    }

    @GetMapping("/mobile/config/get_package_invest")
    Map<String, Object> investment() {
        return data(List.of(MobilePayloads.investment("climate", "Doanh nhân khí hậu", 1),
                MobilePayloads.investment("accumulation", "Tích lũy", 2)));
    }

    @PostMapping("/mobile/transaction/add")
    Map<String, Object> create(@RequestHeader(value = "token", required = false) String token,
                               @RequestBody JsonNode body) {
        var owner = accounts.verifiedUser(token);
        accounts.requireSimulatedPayments();
        JsonNode quantitiesNode = body.path("package_quantities");
        require(quantitiesNode.isObject(), "Vui lòng chọn gói cây.");
        quantitiesNode.elements().forEachRemaining(value ->
                require(value.isIntegralNumber() && value.canConvertToInt(), "Số lượng gói phải là số nguyên."));
        Map<String, Integer> quantities = json.convertValue(quantitiesNode, new TypeReference<>() {});
        JsonNode total = body.path("total");
        require(total.isMissingNode() || (total.isIntegralNumber() && total.canConvertToLong()),
                "Tổng tiền không hợp lệ.");
        var gift = giftDraft(body);
        var item = orders.create(owner, s(body, "project_id"), s(body, "tree_id"), quantities,
                total.isMissingNode() ? null : total.longValue(), gift);
        return ok("transaction", Map.of("id", item.id(), "bank", "Ví mô phỏng", "account_number", "—",
                "owner_account", "Green Light", "content_pay", "GL-" + item.id().substring(0, 8).toUpperCase(java.util.Locale.ROOT),
                "qr", MobilePayloads.image("ic_logo"), "gift_recorded", gift != null));
    }

    @GetMapping("/mobile/transaction/check_status_transaction")
    Map<String, Object> status(@RequestHeader(value = "token", required = false) String token, @RequestParam String id) {
        return MobilePayloads.payment(orders.own(accounts.user(token).phone(), id));
    }

    @PostMapping("/mobile/transaction/confirm_demo_payment")
    Map<String, Object> pay(@RequestHeader(value = "token", required = false) String token, @RequestParam String id) {
        var owner = accounts.verifiedUser(token);
        accounts.requireSimulatedPayments();
        return MobilePayloads.payment(orders.pay(owner, id));
    }

    @GetMapping("/mobile/user/history_invest")
    Map<String, Object> history(@RequestHeader(value = "token", required = false) String token,
                                @RequestParam(defaultValue = "0") int page) {
        String viewer = accounts.user(token).phone();
        var items = orders.historyForViewer(viewer);
        return MobilePayloads.ok(Map.of("list", page <= 1 ? items.stream().map(item -> MobilePayloads.history(item, viewer)).toList() : List.of(),
                "page", 0, "total", items.size(), "total_unsigned",
                items.stream().filter(item -> item.owner().equals(viewer) && !item.signed() && item.hasCertificate()).count()));
    }

    @PostMapping("/mobile/econtract/create")
    Map<String, Object> sign(@RequestHeader(value = "token", required = false) String token, @RequestBody JsonNode body) {
        orders.sign(accounts.user(token).phone(), s(body, "id"));
        return ok();
    }

    @GetMapping("/mobile/transaction/sum")
    Map<String, Object> summary(@RequestHeader(value = "token", required = false) String token) {
        var items = orders.growingFor(accounts.user(token).phone());
        long count = items.stream().mapToLong(Orders.Registration::count).sum();
        return MobilePayloads.ok(Map.of("count_tree", count, "co2", count * 0.02,
                "count_project", items.stream().map(Orders.Registration::projectId).distinct().count(), "count_cer", items.size()));
    }

    @GetMapping("/mobile/transaction/sum2")
    Map<String, Object> forest(@RequestHeader(value = "token", required = false) String token) {
        var items = orders.forestOrders(accounts.user(token).phone());
        return ForestProfit.forest(items, java.time.LocalDate.now(ForestProfit.VIETNAM));
    }

    @GetMapping("/mobile/config/estimate")
    Map<String, Object> estimate(@RequestParam("tree_id") String tree, @RequestParam("count") String count) {
        require(count.matches("[0-9]+") && count.chars().anyMatch(digit -> digit != '0'),
                "Số cây phải là số nguyên từ 1 trở lên.");
        String digits = count.replaceFirst("^0+", "");
        require(digits.length() <= Integer.toString(MAX_PROFIT_TREE_COUNT).length()
                        && Integer.parseInt(digits) <= MAX_PROFIT_TREE_COUNT,
                "Số cây tối đa là 1.000.000.");
        long capital = (long) catalog.tree(tree).price() * Integer.parseInt(digits);
        var estimates = java.util.stream.IntStream.rangeClosed(1, 5)
                .mapToObj(year -> Map.of("label", "Năm " + year, "total", capital * 8 * year / 100.0))
                .toList();
        return data(Map.of("total", estimates.getLast().get("total"), "estimate", estimates));
    }

    @GetMapping("/mobile/user/certification")
    Map<String, Object> certificates(@RequestHeader(value = "token", required = false) String token) {
        var rows = orders.historyForViewer(accounts.user(token).phone()).stream().filter(Orders.Registration::hasCertificate)
                .map(item -> Map.of("id", item.id(), "image", MobilePayloads.certificate(item), "nameFile", item.project())).toList();
        return MobilePayloads.ok(Map.of("list", rows, "page", 0));
    }

    @GetMapping(value = "/mobile/certificates/{id}", produces = "image/png")
    org.springframework.http.ResponseEntity<byte[]> certificate(
            @RequestHeader(value = "token", required = false) String token, @PathVariable String id) {
        var user = accounts.user(token);
        var item = orders.view(user.phone(), id);
        if (!item.hasCertificate()) throw ApiFailure.missing("Chứng chỉ chưa có.");
        String name = db.sql("""
                SELECT name FROM account WHERE phone=COALESCE(
                    (SELECT recipient FROM registration_gift WHERE registration_id=?), ?)
                """).param(id).param(item.owner()).query(String.class).single();
        return org.springframework.http.ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore()).body(MobilePayloads.certificateImage(item, name));
    }

    @GetMapping("/mobile/user/wallet")
    Map<String, Object> wallet(@RequestHeader(value = "token", required = false) String token) {
        return data(db.sql("SELECT balance,seed_balance FROM account WHERE phone=?").param(accounts.user(token).phone())
                .query((rs, row) -> Map.of("vnd", rs.getLong("balance"), "green", 500, "seed", rs.getLong("seed_balance"))).single());
    }

    @GetMapping("/mobile/user/history_vn")
    Map<String, Object> walletHistory(@RequestHeader(value = "token", required = false) String token,
            @RequestParam(defaultValue = "0") int index, @RequestParam(name = "start_time", defaultValue = "") String start,
            @RequestParam(name = "start_end", defaultValue = "") String end) {
        var rows = orders.wallet(accounts.user(token).phone()).stream().filter(entry -> {
            String date = Orders.time(entry.created()).substring(0, 10);
            return (start.isEmpty() || start.compareTo(date) <= 0) && (end.isEmpty() || end.compareTo(date) >= 0);
        }).map(entry -> {
            String title = switch (entry.kind()) {
                case "REFUND" -> "Hoàn tiền đăng ký";
                case "REFERRAL_SIGNUP" -> "Thưởng đăng ký qua mã giới thiệu";
                case "REFERRAL_SUCCESS" -> "Thưởng giới thiệu thành công";
                case "DEPOSIT" -> "Nạp tiền mô phỏng";
                case "WITHDRAWAL" -> "Rút tiền mô phỏng";
                default -> "Thanh toán trồng cây";
            };
            var item = new java.util.HashMap<String, Object>(Map.of("id", entry.id(), "created_at", Orders.time(entry.created()),
                "title", title,
                "description", entry.project(), "cash_on_time", entry.balance(), "diff", entry.amount(),
                "kind", entry.kind()));
            if (entry.registrationId() != null) item.put("registration_id", entry.registrationId());
            return item;
        }).toList();
        return MobilePayloads.ok(Map.of("list", index <= 1 ? rows : List.of(), "index", 0));
    }

    @GetMapping("/mobile/config/ads")
    Map<String, Object> ads() {
        return data(List.of(MobilePayloads.image("image_home_banner_1"), MobilePayloads.image("image_home_banner_2"),
                MobilePayloads.image("image_home_banner_3")));
    }

    @GetMapping({"/mobile/config/qa", "/mobile/config/news"})
    Map<String, Object> emptyData() { return data(List.of()); }

    @GetMapping("/mobile/user/history_green")
    Map<String, Object> emptyLists() { return MobilePayloads.ok(Map.of("list", List.of(), "data", List.of(), "index", 0)); }

    @GetMapping({"/mobile/user/content_green", "/mobile/user/content_seed", "/mobile/user/content_vn"})
    Map<String, Object> pointContent() { return data("Số dư và giao dịch mô phỏng."); }

    @GetMapping("/article/detail")
    Map<String, Object> article() { return data(Map.of("content", "<p>Green Light • bản mô phỏng trồng cây.</p>")); }

    @GetMapping("/mobile/user/contact")
    Map<String, Object> contact() {
        return data(Map.of("title", "Green Light", "phone", "", "email", "", "time", "", "website", "", "address", ""));
    }

    @GetMapping("/mobile/transaction/check_give")
    Map<String, Object> gift(@RequestHeader(value = "token", required = false) String token) {
        return orders.nextGift(accounts.user(token).phone()).map(item -> MobilePayloads.ok(Map.of(
                "gift", true, "user", giftPayload(item)))).orElseGet(() -> ok("gift", false));
    }

    @GetMapping("/mobile/user/gifts")
    Map<String, Object> gifts(@RequestHeader(value = "token", required = false) String token) {
        return data(orders.inbox(accounts.user(token).phone()).stream().map(MobileApi::giftPayload).toList());
    }

    private static Map<String, Object> giftPayload(Orders.Gift item) {
        return Map.of("id", item.id(), "name", item.name(), "project_title", item.projectTitle(),
                "count_tree", item.countTree(), "total", item.total(), "message", item.message(),
                "tree_image", MobilePayloads.image("image_home_banner_1"), "opened", item.opened());
    }

    @PostMapping("/mobile/transaction/update_gift")
    Map<String, Object> openGift(@RequestHeader(value = "token", required = false) String token, @RequestBody JsonNode body) {
        orders.openGift(accounts.user(token).phone(), s(body, "id"));
        return ok();
    }

    private static Orders.GiftDraft giftDraft(JsonNode body) {
        var recipient = body.path("info_send");
        if (!body.path("give").asBoolean() && !recipient.isObject()) return null;
        String phone = s(recipient, "phone");
        String message = s(recipient, "message");
        require(phone.matches("0[0-9]{9}"), "Số điện thoại người nhận không hợp lệ.");
        require(message.codePointCount(0, message.length()) <= 2000, "Lời nhắn tối đa 2.000 ký tự.");
        String timer = s(recipient, "timer");
        java.time.OffsetDateTime sendAt = null;
        if (!timer.isEmpty()) {
            try {
                var format = java.time.format.DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm:ss")
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
                sendAt = java.time.LocalDateTime.parse(timer, format).atZone(ForestProfit.VIETNAM).toOffsetDateTime();
            } catch (java.time.format.DateTimeParseException ex) {
                throw new ApiFailure(org.springframework.http.HttpStatus.BAD_REQUEST, "Thời gian gửi quà không hợp lệ.");
            }
        }
        return new Orders.GiftDraft(phone, message, sendAt);
    }

    private static Map<String, Object> data(Object payload) { return ok("data", payload); }
    private static Map<String, Object> ok() { return MobilePayloads.ok(Map.of()); }
    private static Map<String, Object> ok(String key, Object value) { return MobilePayloads.ok(Map.of(key, value)); }

    private static String s(JsonNode body, String key) {
        String value = body.path(key).asText("");
        return key.startsWith("password") ? value : value.strip();
    }
}

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ApiFailure.class)
    org.springframework.http.ResponseEntity<Map<String, Object>> handle(ApiFailure error, HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean legacy = path.startsWith("/api/mobile/") && !path.startsWith("/api/mobile/certificates/");
        return org.springframework.http.ResponseEntity.status(legacy ? 200 : error.status.value())
                .body(Map.of("error", true, "msg", error.getMessage(), "code", String.valueOf(error.status.value())));
    }
}
