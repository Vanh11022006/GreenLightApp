package vn.greenlight.backend;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile")
class SeedApi {
    record Redemption(String projectId, String packId, String treeId, int points, UUID requestId) {}

    private final Accounts accounts;
    private final SeedRewards seeds;
    private final Orders orders;

    SeedApi(Accounts accounts, SeedRewards seeds, Orders orders) {
        this.accounts = accounts;
        this.seeds = seeds;
        this.orders = orders;
    }

    @GetMapping("/seed")
    Map<String, Object> status(@RequestHeader(value = "token", required = false) String token) {
        return data(seeds.status(accounts.user(token).phone()));
    }

    @PostMapping("/seed/check-in")
    Map<String, Object> checkIn(@RequestHeader(value = "token", required = false) String token) {
        return data(seeds.checkIn(accounts.user(token)));
    }

    @GetMapping("/seed/offers")
    Map<String, Object> offers(@RequestHeader(value = "token", required = false) String token) {
        accounts.user(token);
        return data(seeds.offers());
    }

    @PostMapping("/seed/redeem")
    Map<String, Object> redeem(@RequestHeader(value = "token", required = false) String token,
                              @RequestBody Redemption request) {
        var user = accounts.verifiedUser(token);
        ApiFailure.require(request.projectId() != null && request.packId() != null && request.treeId() != null,
                "Vui lòng chọn gói và loài cây.");
        var order = orders.redeem(user, request.projectId(), request.packId(), request.treeId(),
                request.points(), request.requestId());
        return data(Map.of("registrationId", order.id()));
    }

    @GetMapping("/user/history_seed")
    Map<String, Object> history(@RequestHeader(value = "token", required = false) String token,
            @RequestParam(defaultValue = "0") int index, @RequestParam(name = "start_time", defaultValue = "") String start,
            @RequestParam(name = "start_end", defaultValue = "") String end) {
        var owner = accounts.user(token).phone();
        var rows = index > 1 ? List.of() : seeds.history(owner).stream().filter(entry -> {
            String date = entry.created().atZoneSameInstant(ForestProfit.VIETNAM).toLocalDate().toString();
            return (start.isEmpty() || date.compareTo(start) >= 0) && (end.isEmpty() || date.compareTo(end) <= 0);
        }).map(entry -> {
            String title = switch (entry.kind()) {
                case "REDEMPTION" -> "Đổi gói cây";
                case "REFUND" -> "Hoàn điểm đổi quà";
                default -> "Điểm danh hằng ngày";
            };
            var result = new java.util.HashMap<String, Object>(Map.of(
                    "id", entry.id(), "kind", entry.kind(), "title", title, "description", "",
                    "created_at", Orders.time(entry.created()), "diff", entry.amount(), "cash_on_time", entry.balance()));
            if (entry.registrationId() != null) result.put("registration_id", entry.registrationId());
            return result;
        }).toList();
        return MobilePayloads.ok(Map.of("list", rows, "index", 0));
    }

    private static Map<String, Object> data(Object value) {
        return MobilePayloads.ok(Map.of("data", value));
    }
}
