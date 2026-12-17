package vn.greenlight.backend;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static vn.greenlight.backend.ApiFailure.require;

@Service
class Orders {
    enum Status {
        UNPAID("Chờ thanh toán"), PENDING("Chờ duyệt"), APPROVED("Đã duyệt"),
        REJECTED("Đã từ chối"), COMPLETED("Hoàn tất");
        final String label;
        Status(String label) { this.label = label; }
    }

    record Registration(String id, String owner, String project, String projectId, String tree,
                        String packs, int packageCount, int count, long total, OffsetDateTime created,
                        Status status, boolean signed, String rejectionReason, Integer seedCost) {
        boolean hasCertificate() { return status != Status.UNPAID && status != Status.REJECTED; }
    }

    record Entry(String id, String registrationId, String project, String kind, long amount, long balance, OffsetDateTime created) {}
    record ForestOrder(String id, String projectId, String project, String packs, int count, long total,
                       Long paidAmount, LocalDate completedOn, boolean receivedGift, Integer seedCost) {}
    record GiftDraft(String recipient, String message, OffsetDateTime sendAt) {}
    record Gift(String id, String name, String projectTitle, int countTree, long total, String message, boolean opened) {}
    private record Selection(Catalog.Pack pack, int quantity) {}
    private static final String FIELDS = """
            id,owner,project,project_id,tree,packs,package_count,count,total,created_at AS created,status,signed,rejection_reason,seed_cost
            """;
    private static final String RECEIVED_GIFTS = """
            SELECT registration_id FROM registration_gift WHERE recipient=? AND opened_at IS NOT NULL
            """;
    private static final String AVAILABLE_GIFTS = """
            SELECT r.id,a.name,r.project AS project_title,r.count AS count_tree,r.total,g.message,
                   (g.opened_at IS NOT NULL) AS opened
            FROM registration_gift g JOIN registration r ON r.id=g.registration_id
            JOIN account a ON a.phone=r.owner
            WHERE g.recipient=? AND r.status IN ('APPROVED','COMPLETED')
                AND (g.send_at IS NULL OR g.send_at<=now())
            """;
    private final JdbcClient db;
    private final Catalog catalog;
    private final RegistrationNotifications notifications;
    private final RegistrationAudit audit;
    private final ReferralRewards rewards;
    private final SeedRewards seeds;

    Orders(JdbcClient db, Catalog catalog, RegistrationNotifications notifications, RegistrationAudit audit,
           ReferralRewards rewards, SeedRewards seeds) {
        this.db = db;
        this.catalog = catalog;
        this.notifications = notifications;
        this.audit = audit;
        this.rewards = rewards;
        this.seeds = seeds;
    }

    static long discountedPrice(long subtotal, int sale) {
        return subtotal - subtotal * sale / 100;
    }

    @Transactional
    Registration create(Accounts.User user, String projectId, String treeId, Map<String, Integer> quantities,
                        Long expected, GiftDraft gift) {
        return create(user, projectId, treeId, quantities, expected, gift, null);
    }

    private Registration create(Accounts.User user, String projectId, String treeId, Map<String, Integer> quantities,
                                Long expected, GiftDraft gift, Integer seedCost) {
        require(quantities != null && !quantities.isEmpty() && quantities.size() <= 100, "Vui lòng chọn gói cây.");
        if (gift != null) {
            require(!user.phone().equals(gift.recipient()), "Số điện thoại người nhận phải khác số của bạn.");
            require(db.sql("SELECT EXISTS (SELECT 1 FROM account WHERE phone=? AND role='user')")
                    .param(gift.recipient()).query(Boolean.class).single(), "Người nhận chưa có tài khoản GreenLight.");
        }
        var project = catalog.project(projectId, true);
        var tree = catalog.tree(treeId);
        require(seedCost != null || tree.price() > 0, "Loài cây chưa có giá tài trợ VNĐ.");
        var selected = new ArrayList<Selection>();
        var titles = new ArrayList<String>();
        int count = 0;
        long total = 0;
        for (var line : quantities.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            var pack = catalog.availablePack(line.getKey(), projectId);
            Integer quantity = line.getValue();
            require(quantity != null && quantity > 0 && quantity <= pack.max(), "Số lượng gói vượt giới hạn.");
            selected.add(new Selection(pack, quantity));
            titles.add(pack.title() + " × " + quantity);
            int trees = quantity * pack.trees();
            count += trees;
            if (seedCost == null) total += discountedPrice((long) trees * tree.price(), pack.sale());
        }
        require(total <= Integer.MAX_VALUE && (expected == null || expected == total),
                "Giá gói đã thay đổi hoặc tổng tiền vượt giới hạn.");
        String id = UUID.randomUUID().toString();
        Status initialStatus = seedCost == null ? Status.UNPAID : Status.PENDING;
        db.sql("""
                INSERT INTO registration(id,owner,project_id,project,tree,packs,package_count,count,total,seed_cost,status)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
                """).param(id).param(user.phone()).param(projectId).param(project.title()).param(tree.name())
                .param(String.join(", ", titles)).param(selected.size()).param(count).param(total)
                .param(seedCost).param(initialStatus.name()).update();
        if (gift != null) {
            db.sql("INSERT INTO registration_gift(registration_id,recipient,message,send_at) VALUES (?,?,?,?)")
                    .param(id).param(gift.recipient()).param(gift.message()).param(gift.sendAt()).update();
        }
        for (var selection : selected) {
            var pack = selection.pack();
            db.sql("INSERT INTO registration_pack VALUES (?,?,?,?,?,?,?)")
                    .param(id).param(pack.id()).param(pack.title()).param(selection.quantity())
                    .param(pack.trees()).param(seedCost == null ? tree.price() : 0).param(pack.sale()).update();
        }
        audit.record(id, RegistrationAudit.Event.CREATED, user.name(), initialStatus, null, null);
        return find(id, user.phone(), false);
    }

    Registration own(String owner, String id) { return find(id, owner, false); }

    Registration view(String viewer, String id) {
        return db.sql("SELECT " + FIELDS + " FROM registration WHERE id=? AND (owner=? OR "
                        + "(status IN ('APPROVED','COMPLETED') AND id IN (" + RECEIVED_GIFTS + ")))")
                .param(id).param(viewer).param(viewer).query(Registration.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Không tìm thấy đăng ký."));
    }

    java.util.Optional<Gift> nextGift(String recipient) {
        return db.sql(AVAILABLE_GIFTS + "AND g.opened_at IS NULL ORDER BY r.created_at,r.id LIMIT 1")
                .param(recipient).query(Gift.class).optional();
    }

    List<Gift> inbox(String recipient) {
        return db.sql(AVAILABLE_GIFTS + "ORDER BY g.opened_at DESC NULLS FIRST,r.created_at DESC,r.id")
                .param(recipient).query(Gift.class).list();
    }

    void openGift(String recipient, String id) {
        int changed = db.sql("""
                UPDATE registration_gift g SET opened_at=COALESCE(g.opened_at,clock_timestamp())
                FROM registration r WHERE g.registration_id=r.id AND g.registration_id=? AND g.recipient=?
                    AND r.status IN ('APPROVED','COMPLETED') AND (g.send_at IS NULL OR g.send_at<=now())
                """).param(id).param(recipient).update();
        if (changed == 0) throw ApiFailure.missing("Không tìm thấy quà tặng có thể mở.");
    }

    Registration adminDetail(String id) { return find(id, null, false); }

    @Transactional
    Registration redeem(Accounts.User user, String projectId, String packId, String treeId, int expectedPoints, UUID requestId) {
        require(requestId != null && expectedPoints > 0, "Yêu cầu đổi quà không hợp lệ.");
        long balance = seeds.lockBalance(user.phone());
        String entryId = "seed-" + user.phone() + "-" + requestId;
        var previous = seeds.redeemedOrder(user.phone(), entryId);
        if (previous.isPresent()) return own(user.phone(), previous.get());
        if (seeds.usesInternalPrices()) {
            catalog.project(projectId, true);
            var pack = catalog.availablePack(packId, projectId);
            int points = seeds.packPoints(pack.trees(), pack.sale(), 0);
            validateRedemption(expectedPoints, balance, points);
            var order = create(user, projectId, treeId, Map.of(packId, 1), null, null, points);
            return recordSeedRedemption(user, entryId, balance, order, points);
        }
        var order = create(user, projectId, treeId, Map.of(packId, 1), null, null);
        int points = SeedRewards.pointsFor(order.total());
        validateRedemption(expectedPoints, balance, points);
        db.sql("UPDATE registration SET seed_cost=?,status='PENDING' WHERE id=?")
                .param(points).param(order.id()).update();
        return recordSeedRedemption(user, entryId, balance, order, points);
    }

    private void validateRedemption(int expectedPoints, long balance, int points) {
        require(points == expectedPoints, "Giá đổi quà đã thay đổi. Vui lòng tải lại danh sách.");
        require(balance >= points, "Bạn chưa đủ điểm Seed để đổi gói cây này.");
    }

    private Registration recordSeedRedemption(Accounts.User user, String entryId, long balance, Registration order, int points) {
        seeds.recordRedemption(user.phone(), entryId, order.id(), points, balance);
        audit.record(order.id(), RegistrationAudit.Event.SEED_REDEEMED, user.name(), Status.PENDING, null, null);
        return own(user.phone(), order.id());
    }

    LocalDate paymentDateForCompletion(Registration order) {
        if (order.status() != Status.COMPLETED) return null;
        return db.sql("""
                SELECT (w.created_at AT TIME ZONE 'Asia/Ho_Chi_Minh')::date
                FROM wallet_entry w
                WHERE w.registration_id=? AND w.kind='PAYMENT' AND NOT EXISTS (
                    SELECT 1 FROM registration_audit a WHERE a.registration_id=w.registration_id
                    AND a.event IN ('COMPLETED','COMPLETION_DATE_ADDED')
                )
                """).param(order.id()).query(LocalDate.class).optional().orElse(null);
    }

    @Transactional
    void addCompletionDate(String id, LocalDate date, String source, Accounts.User admin) {
        var order = find(id, null, true);
        LocalDate paidOn = paymentDateForCompletion(order);
        require(paidOn != null, "Chỉ bổ sung ngày cho đơn đã hoàn tất, có giao dịch thanh toán và còn thiếu ngày hoàn tất.");
        LocalDate today = LocalDate.now(ForestProfit.VIETNAM);
        require(date != null && !date.isBefore(paidOn) && !date.isAfter(today),
                "Ngày hoàn tất phải nằm từ ngày thanh toán đến hôm nay theo giờ Việt Nam.");
        require(source != null && !source.isBlank() && source.strip().length() <= 1000,
                "Vui lòng ghi nguồn xác nhận ngày hoàn tất, tối đa 1.000 ký tự.");
        audit.recordCompletionDate(id, admin.name(), date, source.strip());
    }

    @Transactional
    Registration pay(Accounts.User user, String id) {
        var order = find(id, user.phone(), true);
        if (order.status() == Status.REJECTED) {
            throw new ApiFailure(HttpStatus.CONFLICT, "Đăng ký đã bị từ chối và hoàn tiền.");
        }
        if (order.status() != Status.UNPAID) return order;
        String paymentId = ledger(order, "PAYMENT", -order.total());
        update(order.id(), Status.PENDING, null);
        audit.record(id, RegistrationAudit.Event.PAID, user.name(), Status.PENDING, null, paymentId);
        rewards.creditEligible(user.phone());
        return find(id, user.phone(), false);
    }

    @Transactional
    Registration change(String id, Status next, String reason, Accounts.User admin) {
        require(next != null, "Trạng thái không hợp lệ.");
        var order = find(id, null, true);
        if (order.status() == next && next != Status.UNPAID && next != Status.PENDING) return order;
        boolean valid = (order.status() == Status.PENDING && (next == Status.APPROVED || next == Status.REJECTED))
                || (order.status() == Status.APPROVED && next == Status.COMPLETED);
        if (!valid) throw new ApiFailure(HttpStatus.CONFLICT, "Đăng ký đã được xử lý hoặc chưa thanh toán.");
        String refundId = null;
        if (next == Status.REJECTED) {
            require(reason != null && !reason.isBlank() && reason.length() <= 1000, "Vui lòng nhập lý do từ chối hợp lệ.");
            if (order.seedCost() == null) refundId = ledger(order, "REFUND", order.total());
            else seeds.refund(order.owner(), order.id(), order.seedCost());
        }
        String rejection = next == Status.REJECTED ? reason.strip() : null;
        update(id, next, rejection);
        notifications.record(id, next, rejection);
        audit.record(id, RegistrationAudit.Event.valueOf(next.name()), admin.name(), next, rejection, null);
        if (refundId != null) {
            audit.record(id, RegistrationAudit.Event.REFUNDED, "Hệ thống", null, null, refundId);
        } else if (next == Status.REJECTED && order.seedCost() != null) {
            audit.record(id, RegistrationAudit.Event.SEED_REFUNDED, "Hệ thống", null, null, null);
        }
        return find(id, null, false);
    }

    @Transactional
    void sign(String owner, String id) {
        require(find(id, owner, true).hasCertificate(), "Đăng ký không còn hiệu lực.");
        db.sql("UPDATE registration SET signed=true WHERE id=?").param(id).update();
    }

    List<Registration> history(String owner) {
        return db.sql("SELECT " + FIELDS + " FROM registration WHERE owner=? AND status<>'UNPAID' ORDER BY created_at DESC,id")
                .param(owner).query(Registration.class).list();
    }

    List<Registration> historyForViewer(String viewer) {
        return db.sql("SELECT " + FIELDS + " FROM registration WHERE (owner=? AND status<>'UNPAID') "
                        + "OR (status IN ('APPROVED','COMPLETED') AND id IN (" + RECEIVED_GIFTS + ")) "
                        + "ORDER BY created_at DESC,id")
                .param(viewer).param(viewer).query(Registration.class).list();
    }

    List<Registration> adminList() {
        return db.sql("SELECT " + FIELDS + " FROM registration WHERE status<>'UNPAID' ORDER BY created_at DESC,id")
                .query(Registration.class).list();
    }

    List<ForestOrder> forestOrders(String viewer) {
        return db.sql("""
                SELECT r.id,r.project_id,p.title AS project,r.packs,r.count,r.total,r.seed_cost,
                       CASE WHEN g.registration_id IS NULL THEN -w.amount END AS paid_amount,
                       COALESCE((a.created_at AT TIME ZONE 'Asia/Ho_Chi_Minh')::date, c.completed_on) AS completed_on,
                       (g.registration_id IS NOT NULL) AS received_gift
                FROM registration r JOIN project p ON p.id=r.project_id
                LEFT JOIN registration_audit a ON a.registration_id=r.id AND a.event='COMPLETED'
                LEFT JOIN registration_audit c ON c.registration_id=r.id AND c.event='COMPLETION_DATE_ADDED'
                LEFT JOIN wallet_entry w ON w.registration_id=r.id AND w.kind='PAYMENT'
                LEFT JOIN registration_gift g ON g.registration_id=r.id
                WHERE (r.owner=? AND g.registration_id IS NULL AND r.status='COMPLETED')
                    OR (g.recipient=? AND g.opened_at IS NOT NULL AND r.status IN ('APPROVED','COMPLETED'))
                ORDER BY r.created_at DESC,r.id
                """).param(viewer).param(viewer).query(ForestOrder.class).list();
    }

    List<Registration> growingFor(String viewer) {
        return db.sql("SELECT " + FIELDS + """
                 FROM registration r WHERE status IN ('APPROVED','COMPLETED') AND (
                 (owner=? AND NOT EXISTS (SELECT 1 FROM registration_gift g WHERE g.registration_id=r.id))
                 OR id IN (
                """ + RECEIVED_GIFTS + "))")
                .param(viewer).param(viewer).query(Registration.class).list();
    }

    long balance(String owner) {
        return db.sql("SELECT balance FROM account WHERE phone=?").param(owner).query(Long.class).single();
    }

    List<Entry> wallet(String owner) {
        return db.sql("""
                SELECT w.id,CASE WHEN w.kind IN ('PAYMENT','REFUND') THEN w.registration_id END AS registration_id,
                       COALESCE(r.project,'') AS project,w.kind,w.amount,w.balance,w.created_at AS created
                FROM wallet_entry w LEFT JOIN registration r ON r.id=w.registration_id AND w.kind IN ('PAYMENT','REFUND')
                WHERE w.owner=? ORDER BY w.created_at DESC,w.id
                """).param(owner).query(Entry.class).list();
    }

    private Registration find(String id, String owner, boolean lock) {
        var query = db.sql("SELECT " + FIELDS + " FROM registration WHERE id=?"
                + (owner != null ? " AND owner=?" : "") + (lock ? " FOR UPDATE" : "")).param(id);
        if (owner != null) query.param(owner);
        return query.query(Registration.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Không tìm thấy đăng ký."));
    }

    private String ledger(Registration order, String kind, long delta) {
        long oldBalance = db.sql("SELECT balance FROM account WHERE phone=? FOR UPDATE")
                .param(order.owner()).query(Long.class).single();
        long balance = Math.addExact(oldBalance, delta);
        require(balance >= 0, "Số dư ví mô phỏng không đủ.");
        db.sql("UPDATE account SET balance=? WHERE phone=?").param(balance).param(order.owner()).update();
        String entryId = UUID.randomUUID().toString();
        db.sql("INSERT INTO wallet_entry(id,registration_id,owner,kind,amount,balance) VALUES (?,?,?,?,?,?)")
                .param(entryId).param(order.id()).param(order.owner())
                .param(kind).param(delta).param(balance).update();
        return entryId;
    }

    private void update(String id, Status status, String reason) {
        db.sql("UPDATE registration SET status=?,rejection_reason=? WHERE id=?")
                .param(status.name()).param(reason).param(id).update();
    }

    static String time(OffsetDateTime time) {
        return DateTimeFormatter.ISO_INSTANT.format(time.toInstant());
    }
}
