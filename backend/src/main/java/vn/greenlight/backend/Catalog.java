package vn.greenlight.backend;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import static vn.greenlight.backend.ApiFailure.require;

@Service
class Catalog implements ApplicationRunner {
    record Project(String id, String title, String address, String description, String image, int area,
                   double lat, double lng, boolean hidden) {}
    record Pack(String id, String title, int trees, int sale, int max, boolean hidden, String projectId) {}
    record Tree(String id, String name, int price, String description) {}

    private final JdbcClient db;
    private final Accounts accounts;
    private final boolean demo;
    private final boolean shared;
    private final String adminPhone;
    private final String adminPassword;

    Catalog(JdbcClient db, Accounts accounts, @Value("${greenlight.demo.enabled}") boolean demo,
            @Value("${greenlight.shared.enabled}") boolean shared,
            @Value("${greenlight.shared.admin-phone}") String adminPhone,
            @Value("${greenlight.shared.admin-password}") String adminPassword) {
        this.db = db;
        this.accounts = accounts;
        this.demo = demo;
        this.shared = shared;
        this.adminPhone = adminPhone;
        this.adminPassword = adminPassword;
    }

    List<Project> projects(boolean includeHidden) {
        return db.sql("""
                SELECT * FROM project WHERE (? OR NOT hidden)
                ORDER BY CASE id WHEN 'lam-dong' THEN 0 WHEN 'dong-nai' THEN 1 WHEN 'quang-nam' THEN 2 ELSE 3 END, title
                """).param(includeHidden).query(Project.class).list();
    }

    Project project(String id, boolean lock) {
        return db.sql("SELECT * FROM project WHERE id=? AND NOT hidden" + (lock ? " FOR SHARE" : ""))
                .param(id).query(Project.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Dự án không tồn tại hoặc đã ẩn."));
    }

    List<Pack> packs(String projectId, boolean includeHidden) {
        return db.sql("""
                SELECT p.id,p.title,p.trees,p.sale,p.max,p.hidden,p.project_id FROM tree_pack p
                JOIN project d ON d.id=p.project_id
                WHERE (? OR (NOT p.hidden AND NOT d.hidden)) AND (? = '' OR p.project_id=?)
                ORDER BY p.trees,p.title
                """).param(includeHidden).param(projectId).param(projectId).query(Pack.class).list();
    }

    Pack availablePack(String id, String projectId) {
        return db.sql("SELECT * FROM tree_pack WHERE id=? AND project_id=? AND NOT hidden FOR SHARE")
                .param(id).param(projectId).query(Pack.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Gói cây không khả dụng trong dự án này."));
    }

    List<Tree> trees() {
        return db.sql("SELECT * FROM tree_species ORDER BY price").query(Tree.class).list();
    }

    Tree tree(String id) {
        return db.sql("SELECT * FROM tree_species WHERE id=?").param(id).query(Tree.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Loài cây không hợp lệ."));
    }

    Project saveProject(Project item) {
        require(item.id() != null && item.id().matches("[A-Za-z0-9-]{1,80}"), "Mã dự án không hợp lệ.");
        require(hasText(item.title(), 150) && hasText(item.address(), 300) && hasText(item.description(), 3000)
                && item.area() > 0 && Math.abs(item.lat()) <= 90 && Math.abs(item.lng()) <= 180,
                "Thông tin dự án không hợp lệ.");
        require(item.image() != null && item.image().matches("image_home_banner_[123]"), "Ảnh dự án không hợp lệ.");
        db.sql("""
                INSERT INTO project VALUES (?,?,?,?,?,?,?,?,?)
                ON CONFLICT (id) DO UPDATE SET title=excluded.title,address=excluded.address,
                    description=excluded.description,image=excluded.image,area=excluded.area,
                    lat=excluded.lat,lng=excluded.lng,hidden=excluded.hidden
                """).param(item.id()).param(item.title()).param(item.address()).param(item.description())
                .param(item.image()).param(item.area()).param(item.lat()).param(item.lng()).param(item.hidden()).update();
        return item;
    }

    Pack savePack(Pack item) {
        require(item.id() != null && item.id().matches("[A-Za-z0-9:-]{1,120}"), "Mã gói cây không hợp lệ.");
        require(hasText(item.title(), 150) && item.projectId() != null && item.trees() >= 1 && item.trees() <= 100
                && item.sale() >= 0 && item.sale() <= 99 && item.max() >= 1 && item.max() <= 100,
                "Thông tin gói cây không hợp lệ.");
        require(db.sql("SELECT EXISTS (SELECT 1 FROM project WHERE id=?)")
                .param(item.projectId()).query(Boolean.class).single(), "Không tìm thấy dự án.");
        int saved = db.sql("""
                INSERT INTO tree_pack(id,project_id,title,trees,sale,max,hidden) VALUES (?,?,?,?,?,?,?)
                ON CONFLICT (id) DO UPDATE SET title=excluded.title,trees=excluded.trees,
                    sale=excluded.sale,max=excluded.max,hidden=excluded.hidden
                WHERE tree_pack.project_id=excluded.project_id
                """).param(item.id()).param(item.projectId()).param(item.title()).param(item.trees())
                .param(item.sale()).param(item.max()).param(item.hidden()).update();
        require(saved == 1, "Gói cây thuộc dự án khác.");
        return item;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (shared) {
            accounts.bootstrapSharedAdmin(adminPhone, adminPassword);
            return;
        }
        if (!demo) return;
        accounts.seed("0944088601", "Admin Test", "admin@greenlight.vn", "admin");
        accounts.seed("0346578599", "Người dùng mẫu", "", "user");
        seedProject("lam-dong", "Phục hồi rừng Lâm Đồng", "Lâm Đồng", "Phục hồi rừng bằng các loài cây bản địa.", 1, 50, 11.56, 108.42);
        seedProject("dong-nai", "Trồng rừng Đồng Nai", "Đồng Nai", "Bổ sung cây bản địa và phục hồi sinh cảnh.", 2, 70, 11.35, 107.50);
        seedProject("quang-nam", "Rừng xanh Quảng Nam", "Quảng Nam", "Góp phần giữ đất và nguồn nước.", 3, 90, 15.54, 108.02);
        seedTree("lim", "Lim xanh", 100000, "Cây gỗ bản địa, góp phần phục hồi thảm rừng.");
        seedTree("sao", "Sao đen", 120000, "Cây gỗ lớn tạo tán che phủ cho rừng.");
        seedTree("go", "Gõ đỏ", 150000, "Loài cây gỗ bản địa có giá trị bảo tồn.");
    }

    private void seedProject(String id, String title, String address, String description, int image, int area,
                             double lat, double lng) {
        db.sql("INSERT INTO project VALUES (?,?,?,?,?,?,?,?,false) ON CONFLICT DO NOTHING")
                .param(id).param(title).param(address).param(description).param("image_home_banner_" + image)
                .param(area).param(lat).param(lng).update();
        seedPack(id, "one", 1, 0);
        seedPack(id, "five", 5, 5);
        seedPack(id, "ten", 10, 10);
    }

    private void seedPack(String project, String key, int trees, int sale) {
        db.sql("INSERT INTO tree_pack VALUES (?,?,?,?,?,100,false) ON CONFLICT DO NOTHING")
                .param(project + ":" + key).param(project).param("Gói " + trees + " cây").param(trees).param(sale).update();
    }

    private void seedTree(String id, String name, int price, String description) {
        db.sql("INSERT INTO tree_species VALUES (?,?,?,?) ON CONFLICT DO NOTHING")
                .param(id).param(name).param(price).param(description).update();
    }

    Tree addSharedTree(String name, String description, int price) {
        require(hasText(name, 120) && description != null && description.length() <= 1000,
                "Thông tin loài cây không hợp lệ.");
        require(price >= 0, "Đơn giá một cây không hợp lệ.");
        var tree = new Tree(java.util.UUID.randomUUID().toString(), name.strip(), price, description.strip());
        seedTree(tree.id(), tree.name(), tree.price(), tree.description());
        return tree;
    }

    Tree updateTreePrice(String id, int price) {
        require(price > 0, "Đơn giá một cây phải lớn hơn 0.");
        return db.sql("""
                UPDATE tree_species SET price=? WHERE id=? RETURNING id,name,price,description
                """).param(price).param(id).query(Tree.class).optional()
                .orElseThrow(() -> ApiFailure.missing("Loài cây không hợp lệ."));
    }

    private static boolean hasText(String value, int limit) {
        return value != null && !value.isBlank() && value.length() <= limit;
    }
}
