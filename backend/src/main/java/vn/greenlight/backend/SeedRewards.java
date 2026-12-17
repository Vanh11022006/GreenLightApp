package vn.greenlight.backend;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SeedRewards {
    private static final int VND_PER_SEED = 100;
    record CheckIn(LocalDate checkinOn, int cycleDay, int amount) {}
    record Status(long balance, boolean checkedIn, int cycleDay, Integer earnedToday) {}
    record Entry(String id, String kind, int amount, long balance, String registrationId, OffsetDateTime created) {}
    record Offer(String projectId, String project, String packId, String pack, String treeId,
                 String tree, int count, long vnd, int points) {}

    private final JdbcClient db;
    private final boolean shared;

    SeedRewards(JdbcClient db, @Value("${greenlight.shared.enabled}") boolean shared) {
        this.db = db;
        this.shared = shared;
    }

    @Transactional
    Status checkIn(Accounts.User user) {
        ApiFailure.require(user.role().equals("user"), "Điểm danh dành cho tài khoản người dùng.");
        long balance = lockBalance(user.phone());
        LocalDate today = LocalDate.now(ForestProfit.VIETNAM);
        var last = lastCheckIn(user.phone());
        if (last.isPresent() && last.get().checkinOn().equals(today)) {
            return new Status(balance, true, last.get().cycleDay(), last.get().amount());
        }
        int day = nextDay(last.orElse(null), today);
        int points = day == 7 ? ThreadLocalRandom.current().nextInt(100, 1001) : 100;
        long updated = Math.addExact(balance, points);
        db.sql("""
                INSERT INTO seed_entry(id,owner,kind,amount,balance,checkin_on,cycle_day)
                VALUES (?,?,'CHECK_IN',?,?,?,?)
                """).param(UUID.randomUUID().toString()).param(user.phone()).param(points).param(updated)
                .param(today).param(day).update();
        saveBalance(user.phone(), updated);
        return new Status(updated, true, day, points);
    }

    Status status(String phone) {
        LocalDate today = LocalDate.now(ForestProfit.VIETNAM);
        return db.sql("""
                SELECT a.seed_balance, s.checkin_on, s.cycle_day, s.amount
                FROM account a LEFT JOIN LATERAL (
                    SELECT checkin_on,cycle_day,amount FROM seed_entry
                    WHERE owner=a.phone AND kind='CHECK_IN' ORDER BY checkin_on DESC LIMIT 1
                ) s ON true WHERE a.phone=?
                """).param(phone).query((rs, index) -> {
                    long balance = rs.getLong("seed_balance");
                    var day = rs.getObject("checkin_on", LocalDate.class);
                    var last = day == null ? null : new CheckIn(day, rs.getInt("cycle_day"), rs.getInt("amount"));
                    if (today.equals(day)) return new Status(balance, true, last.cycleDay(), last.amount());
                    return new Status(balance, false, nextDay(last, today), null);
                }).single();
    }

    private Optional<CheckIn> lastCheckIn(String phone) {
        return db.sql("""
                SELECT checkin_on,cycle_day,amount FROM seed_entry
                WHERE owner=? AND kind='CHECK_IN' ORDER BY checkin_on DESC LIMIT 1
                """).param(phone).query(CheckIn.class).optional();
    }

    static int nextDay(CheckIn last, LocalDate today) {
        return last != null && today.minusDays(1).equals(last.checkinOn()) ? last.cycleDay() % 7 + 1 : 1;
    }

    static int pointsFor(long vnd) {
        return Math.toIntExact(Math.ceilDiv(vnd, VND_PER_SEED));
    }

    boolean usesInternalPrices() {
        return shared;
    }

    int packPoints(int trees, int discount, long vnd) {
        return shared ? Math.toIntExact(Orders.discountedPrice(100L * trees, discount)) : pointsFor(vnd);
    }

    List<Offer> offers() {
        return db.sql("""
                SELECT p.id AS project_id,p.title AS project,g.id AS pack_id,g.title AS pack,
                       t.id AS tree_id,t.name AS tree,g.trees,g.sale,t.price
                FROM project p JOIN tree_pack g ON g.project_id=p.id CROSS JOIN tree_species t
                WHERE NOT p.hidden AND NOT g.hidden ORDER BY p.title,g.trees,g.id,t.price,t.id
                """).query((rs, index) -> {
                    int count = rs.getInt("trees");
                    int discount = rs.getInt("sale");
                    long vnd = shared ? 0 : Orders.discountedPrice((long) count * rs.getInt("price"), discount);
                    return new Offer(rs.getString("project_id"), rs.getString("project"), rs.getString("pack_id"),
                            rs.getString("pack"), rs.getString("tree_id"), rs.getString("tree"), count, vnd,
                            packPoints(count, discount, vnd));
                }).list();
    }

    long lockBalance(String phone) {
        return db.sql("SELECT seed_balance FROM account WHERE phone=? FOR UPDATE").param(phone).query(Long.class).single();
    }

    Optional<String> redeemedOrder(String phone, String entryId) {
        return db.sql("SELECT registration_id FROM seed_entry WHERE owner=? AND id=? AND kind='REDEMPTION'")
                .param(phone).param(entryId).query(String.class).optional();
    }

    void recordRedemption(String phone, String entryId, String order, int points, long balance) {
        recordOrderMovement(phone, entryId, order, "REDEMPTION", -points, balance);
    }

    void refund(String phone, String order, int points) {
        recordOrderMovement(phone, UUID.randomUUID().toString(), order, "REFUND", points, lockBalance(phone));
    }

    private void recordOrderMovement(String phone, String entryId, String order, String kind, int points, long balance) {
        long updated = Math.addExact(balance, points);
        db.sql("INSERT INTO seed_entry(id,owner,kind,amount,balance,registration_id) VALUES (?,?,?,?,?,?)")
                .param(entryId).param(phone).param(kind).param(points).param(updated).param(order).update();
        saveBalance(phone, updated);
    }

    private void saveBalance(String phone, long balance) {
        db.sql("UPDATE account SET seed_balance=? WHERE phone=?").param(balance).param(phone).update();
    }

    List<Entry> history(String phone) {
        return db.sql("""
                SELECT id,kind,amount,balance,registration_id,created_at AS created
                FROM seed_entry WHERE owner=? ORDER BY created_at DESC,id
                """).param(phone).query(Entry.class).list();
    }
}
