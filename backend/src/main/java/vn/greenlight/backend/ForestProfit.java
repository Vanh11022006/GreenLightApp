package vn.greenlight.backend;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

final class ForestProfit {
    static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final long MAX_DAYS = 1825;

    record Detail(Long paidAmount, String completedOn, Long days, Long amount) {}
    record Summary(String asOf, long total, int countedOrders, int missingCompletionOrders, int missingPaymentOrders) {}

    private ForestProfit() {}

    static Detail calculate(Orders.ForestOrder order, LocalDate today) {
        LocalDate completed = order.completedOn();
        if (completed == null) return new Detail(order.paidAmount(), null, null, null);
        long days = Math.min(MAX_DAYS, Math.max(0, ChronoUnit.DAYS.between(completed, today)));
        Long profit = order.paidAmount() == null ? null : BigDecimal.valueOf(order.paidAmount())
                .multiply(BigDecimal.valueOf(8 * days))
                .divide(BigDecimal.valueOf(36_500), 0, RoundingMode.HALF_UP).longValueExact();
        return new Detail(order.paidAmount(), completed.toString(), days, profit);
    }

    static Map<String, Object> forest(List<Orders.ForestOrder> orders, LocalDate today) {
        long totalCost = 0;
        long trees = 0;
        long totalProfit = 0;
        int counted = 0;
        int missingCompletion = 0;
        int missingPayment = 0;
        var history = new java.util.ArrayList<Map<String, Object>>();
        for (var order : orders) {
            trees += order.count();
            Detail detail = calculate(order, today);
            if (!order.receivedGift() && order.seedCost() == null) {
                totalCost += order.total();
                if (detail.completedOn() == null) {
                    missingCompletion++;
                } else if (detail.amount() == null) {
                    missingPayment++;
                } else {
                    totalProfit += detail.amount();
                    counted++;
                }
            }
            history.add(Map.of("id", order.id(), "count_tree", order.count(), "project", order.project(),
                    "project_id", order.projectId(),
                    "packs", order.packs(), "certification", MobilePayloads.certificatePath(order.id()),
                    "received_gift", order.receivedGift(), "seed_cost", order.seedCost() == null ? 0 : order.seedCost(),
                    "profit", detail));
        }
        var summary = new Summary(today.toString(), totalProfit, counted, missingCompletion, missingPayment);
        return MobilePayloads.ok(Map.of("data", Map.of("statis", List.of(
                MobilePayloads.stat("Tổng tiền trồng cây", totalCost), MobilePayloads.stat("Số cây đã trồng", trees),
                MobilePayloads.stat("Diện tích ước tính", trees / 1000.0)), "profit", summary), "list_history", history));
    }
}
