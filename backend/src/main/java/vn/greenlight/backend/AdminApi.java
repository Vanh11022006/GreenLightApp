package vn.greenlight.backend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
class AdminApi {
    record Decision(Orders.Status status, String reason) {}
    record Reply(String reply) {}
    record NewAccount(String phone, String name, String password) {}
    record NewTree(String name, String description, int price) {}
    record TreePrice(int price) {}
    record CompletionDate(LocalDate completedOn, String source) {}
    record AuditResult(List<RegistrationAudit.Entry> data, LocalDate completionDateMin) {}
    private final Accounts accounts;
    private final Orders orders;
    private final Catalog catalog;
    private final OrderFeedback feedback;
    private final RegistrationAudit audit;
    private final JdbcClient db;

    AdminApi(Accounts accounts, Orders orders, Catalog catalog, OrderFeedback feedback, RegistrationAudit audit, JdbcClient db) {
        this.accounts = accounts;
        this.orders = orders;
        this.catalog = catalog;
        this.feedback = feedback;
        this.audit = audit;
        this.db = db;
    }

    @PostMapping("/accounts")
    Map<String, Object> createAccount(@RequestHeader(value = "token", required = false) String token,
                                      @RequestBody NewAccount request) {
        accounts.provisionSharedUser(token, request.phone(), request.name(), request.password());
        return MobilePayloads.ok(Map.of());
    }

    @PostMapping("/trees")
    Catalog.Tree addTree(@RequestHeader(value = "token", required = false) String token, @RequestBody NewTree request) {
        accounts.sharedAdmin(token);
        return catalog.addSharedTree(request.name(), request.description(), request.price());
    }

    @PutMapping("/trees/{id}/price")
    Catalog.Tree updateTreePrice(@RequestHeader(value = "token", required = false) String token,
                                 @PathVariable String id, @RequestBody TreePrice request) {
        accounts.sharedAdmin(token);
        return catalog.updateTreePrice(id, request.price());
    }

    @GetMapping("/registrations")
    Map<String, Object> registrations(@RequestHeader(value = "token", required = false) String token) {
        accounts.admin(token);
        var items = orders.adminList();
        var names = db.sql("""
                SELECT a.phone,a.name FROM account a WHERE EXISTS
                (SELECT 1 FROM registration r WHERE r.owner=a.phone AND r.status<>'UNPAID')
                """).query((rs, row) -> Map.entry(rs.getString("phone"), rs.getString("name"))).list();
        var byPhone = new java.util.HashMap<String, String>();
        names.forEach(entry -> byPhone.put(entry.getKey(), entry.getValue()));
        return Map.of("registrations", items, "names", byPhone);
    }

    @PostMapping("/registrations/{id}/status")
    Orders.Registration change(@RequestHeader(value = "token", required = false) String token, @PathVariable String id,
                               @RequestBody Decision decision) {
        var admin = accounts.admin(token);
        return orders.change(id, decision.status(), decision.reason(), admin);
    }

    @GetMapping("/registrations/{id}/audit")
    AuditResult audit(@RequestHeader(value = "token", required = false) String token, @PathVariable String id) {
        accounts.admin(token);
        var order = orders.adminDetail(id);
        return new AuditResult(audit.list(order.id()), orders.paymentDateForCompletion(order));
    }

    @PostMapping("/registrations/{id}/completion-date")
    AuditResult addCompletionDate(@RequestHeader(value = "token", required = false) String token, @PathVariable String id,
                                  @RequestBody CompletionDate request) {
        var admin = accounts.admin(token);
        orders.addCompletionDate(id, request.completedOn(), request.source(), admin);
        return new AuditResult(audit.list(id), null);
    }

    @GetMapping("/registrations/{id}/feedback")
    Map<String, Object> feedback(@RequestHeader(value = "token", required = false) String token, @PathVariable String id) {
        accounts.admin(token);
        var order = orders.adminDetail(id);
        return Map.of("data", feedback.list(order.id()).stream().map(EngagementPayloads::feedback).toList());
    }

    @PutMapping("/registrations/{id}/feedback/{feedbackId}/reply")
    Map<String, Object> reply(@RequestHeader(value = "token", required = false) String token, @PathVariable String id,
                              @PathVariable UUID feedbackId, @RequestBody Reply request) {
        var admin = accounts.admin(token);
        var entry = feedback.reply(id, feedbackId, admin.phone(), request.reply());
        return Map.of("data", EngagementPayloads.feedback(entry));
    }

    @GetMapping("/catalog")
    Map<String, Object> catalog(@RequestHeader(value = "token", required = false) String token) {
        accounts.admin(token);
        return Map.of("projects", catalog.projects(true), "packs", catalog.packs("", true));
    }

    @GetMapping("/kyc")
    Map<String, Object> pendingKyc(@RequestHeader(value = "token", required = false) String token) {
        accounts.admin(token);
        return Map.of("data", accounts.pendingKyc());
    }

    @PostMapping("/kyc/{phone}/approve")
    Map<String, Object> approveKyc(@RequestHeader(value = "token", required = false) String token, @PathVariable String phone) {
        accounts.admin(token);
        accounts.approveKyc(phone);
        return MobilePayloads.ok(Map.of());
    }

    @GetMapping("/kyc/{phone}")
    org.springframework.http.ResponseEntity<Map<String, Object>> reviewKyc(
            @RequestHeader(value = "token", required = false) String token, @PathVariable String phone) {
        accounts.admin(token);
        return org.springframework.http.ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                .body(MobilePayloads.ok(Map.of("info", accounts.reviewKyc(phone))));
    }

    @PutMapping("/projects")
    Catalog.Project saveProject(@RequestHeader(value = "token", required = false) String token, @RequestBody Catalog.Project project) {
        accounts.admin(token);
        return catalog.saveProject(project);
    }

    @PutMapping("/packs")
    Catalog.Pack savePack(@RequestHeader(value = "token", required = false) String token, @RequestBody Catalog.Pack pack) {
        accounts.admin(token);
        return catalog.savePack(pack);
    }
}
