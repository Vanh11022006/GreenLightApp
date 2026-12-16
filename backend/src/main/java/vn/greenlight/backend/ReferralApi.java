package vn.greenlight.backend;

import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/share")
class ReferralApi {
    private static final String OWN_REFERRALS = " FROM account WHERE referred_by=?";
    private static final String PROGRESS_FIELDS = """
            SELECT a.phone,a.name,a.created_at,a.kyc_status,
                (reward.id IS NOT NULL) AS rewarded,
                (reward.id IS NOT NULL OR EXISTS (SELECT 1 %s)) AS paid
            FROM account a LEFT JOIN wallet_entry reward
                ON reward.referred_phone=a.phone AND reward.owner=a.referred_by AND reward.kind='REFERRAL_SUCCESS'
            WHERE a.referred_by=?
            """.formatted(ReferralRewards.SELF_FUNDED_PAYMENTS);
    private static final int PAGE_SIZE = 20;
    private final Accounts accounts;
    private final JdbcClient db;

    ReferralApi(Accounts accounts, JdbcClient db) {
        this.accounts = accounts;
        this.db = db;
    }

    @GetMapping("/info")
    Map<String, Object> info(@RequestHeader(value = "token", required = false) String token) {
        String owner = accounts.user(token).phone();
        String code = db.sql("SELECT referral_code FROM account WHERE phone=?").param(owner).query(String.class).single();
        return MobilePayloads.ok(Map.of("data", Map.of("id", owner, "code", code, "link", code, "url", "")));
    }

    @GetMapping("/sum")
    Map<String, Object> total(@RequestHeader(value = "token", required = false) String token) {
        String owner = accounts.user(token).phone();
        long count = db.sql("SELECT count(*)" + OWN_REFERRALS).param(owner).query(Long.class).single();
        return MobilePayloads.ok(Map.of("data", Map.of("count_people", count, "total", 0, "count_tree", 0, "balance_seed", 0)));
    }

    @GetMapping("/list")
    Map<String, Object> list(@RequestHeader(value = "token", required = false) String token,
                             @RequestParam(defaultValue = "0") int index) {
        String owner = accounts.user(token).phone();
        ApiFailure.require(index >= 0, "Số trang không hợp lệ.");
        var rows = db.sql(PROGRESS_FIELDS + " ORDER BY a.created_at DESC NULLS LAST,a.phone LIMIT ? OFFSET ?")
                .param(owner).param(PAGE_SIZE + 1).param((long) index * PAGE_SIZE)
                .query((rs, row) -> {
                    var date = rs.getObject("created_at", OffsetDateTime.class);
                    return Map.of("id", rs.getString("phone"), "name", rs.getString("name"),
                            "phone", rs.getString("phone"), "email", "", "position", "", "avatar", "",
                            "time_create", date == null ? "" : Orders.time(date),
                            "revenue", Map.of("count_tree", 0, "total", 0),
                            "rewarded", rs.getBoolean("rewarded"));
                }).list();
        return MobilePayloads.ok(Map.of("list", rows.stream().limit(PAGE_SIZE).toList(),
                "page_count", rows.size() > PAGE_SIZE ? (long) index + 1 : 0));
    }

    @GetMapping("/member/{phone}")
    Map<String, Object> progress(@RequestHeader(value = "token", required = false) String token,
                                 @PathVariable String phone) {
        String owner = accounts.user(token).phone();
        var details = db.sql(PROGRESS_FIELDS + " AND a.phone=?").param(owner).param(phone)
                .query((rs, row) -> Map.of("name", rs.getString("name"), "kyc_status", rs.getInt("kyc_status"),
                        "paid", rs.getBoolean("paid"), "rewarded", rs.getBoolean("rewarded"))).optional()
                .orElseThrow(() -> ApiFailure.missing("Không tìm thấy lượt giới thiệu."));
        return MobilePayloads.ok(Map.of("data", details));
    }
}
