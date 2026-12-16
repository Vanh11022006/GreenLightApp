package vn.greenlight.backend;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.web.util.HtmlUtils;

final class MobilePayloads {
    private MobilePayloads() {}

    static Map<String, Object> ok(Map<String, ?> payload) {
        var result = new HashMap<String, Object>(payload);
        result.put("error", false);
        result.put("code", "0000");
        result.put("msg", "Thành công");
        return result;
    }

    static String image(String name) { return "android.resource://com.example.greenlightapp/drawable/" + name; }

    static Map<String, Object> project(Catalog.Project project) {
        return Map.ofEntries(Map.entry("_id", project.id()), Map.entry("id", project.id()),
                Map.entry("title", project.title()), Map.entry("address", project.address()),
                Map.entry("description", project.description()), Map.entry("content", HtmlUtils.htmlEscape(project.description())),
                Map.entry("image", image(project.image())), Map.entry("images", List.of(image(project.image()))),
                Map.entry("lat", project.lat()), Map.entry("lng", project.lng()), Map.entry("status", project.hidden() ? 0 : 1),
                Map.entry("updated_at", ""), Map.entry("area", project.area()), Map.entry("count_tree", 0), Map.entry("occupancy", 0));
    }

    static Map<String, Object> pack(Catalog.Pack pack) {
        return Map.ofEntries(Map.entry("_id", pack.id()), Map.entry("title", pack.title()),
                Map.entry("description", pack.trees() + " cây mỗi gói"), Map.entry("green", 0), Map.entry("price", 0),
                Map.entry("tree", pack.trees()), Map.entry("max", pack.max()), Map.entry("sale", pack.sale()), Map.entry("sort", 0),
                Map.entry("type", List.of("person")), Map.entry("image", image("ic_logo")), Map.entry("updated_at", ""));
    }

    static Map<String, Object> tree(Catalog.Tree tree) {
        return Map.of("_id", tree.id(), "id", tree.id(), "name", tree.name(), "description", tree.description(),
                "content", HtmlUtils.htmlEscape(tree.description()), "price", tree.price(),
                "image", image("image_home_banner_1"), "count_planted", 0);
    }

    static Map<String, Object> investment(String id, String title, int flow) {
        String banner = image("image_home_banner_" + flow);
        return Map.ofEntries(Map.entry("_id", id), Map.entry("title", title), Map.entry("type_flow", flow),
                Map.entry("profit", 8.0), Map.entry("profit_status", true),
                Map.entry("description", "Chọn dự án, loài cây và gói trồng phù hợp."),
                Map.entry("content", "Đăng ký trồng cây tại các dự án Green Light."),
                Map.entry("benefit", "Theo dõi cây đã đăng ký trong khu rừng của bạn."),
                Map.entry("image_mobile", banner), Map.entry("image_mobile_invest", banner),
                Map.entry("image_web", banner), Map.entry("icon", image("ic_logo")), Map.entry("type", List.of("person")));
    }

    static Map<String, Object> history(Orders.Registration item) {
        return history(item, item.owner());
    }

    static Map<String, Object> history(Orders.Registration item, String viewer) {
        boolean receivedGift = !item.owner().equals(viewer);
        return Map.ofEntries(Map.entry("_id", item.id()), Map.entry("certification_url", certificate(item)),
                Map.entry("count_package", item.packageCount()), Map.entry("count_tree", item.count()),
                Map.entry("created_at", Orders.time(item.created())), Map.entry("package_title", item.packs()),
                Map.entry("project_title", item.project()), Map.entry("tree_title", item.tree()), Map.entry("total", item.total()),
                Map.entry("sign", receivedGift || item.signed() || !item.hasCertificate() ? 1 : 0), Map.entry("image", image("image_home_banner_1")),
                Map.entry("received_gift", receivedGift),
                Map.entry("seed_cost", item.seedCost() == null ? 0 : item.seedCost()),
                Map.entry("registration_status", item.status().label), Map.entry("registration_status_code", item.status().name()),
                Map.entry("rejection_reason", item.rejectionReason() == null ? "" : item.rejectionReason()));
    }

    static Map<String, Object> payment(Orders.Registration item) {
        return ok(Map.of("status", item.hasCertificate() ? 2 : 0, "certification", certificate(item)));
    }

    static Map<String, Object> stat(String title, Number value) { return Map.of("title", title, "type", "", "value", value); }

    static String certificate(Orders.Registration item) {
        return item.hasCertificate() ? certificatePath(item.id()) : "";
    }

    static String certificatePath(String id) { return "/api/mobile/certificates/" + id; }

    static byte[] certificateImage(Orders.Registration item, String name) {
        var bitmap = new BufferedImage(800, 420, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = bitmap.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(0xE8F4E4));
            graphics.fillRect(0, 0, 800, 420);
            graphics.setColor(new Color(0x27681A));
            graphics.drawRect(22, 22, 756, 376);
            graphics.setClip(45, 35, 710, 350);
            line(graphics, "GREEN LIGHT", 20, 80);
            line(graphics, "CHỨNG CHỈ TRỒNG CÂY MẪU", 32, 137);
            line(graphics, name, 24, 194);
            line(graphics, item.project() + " · " + item.count() + " cây", 20, 239);
            line(graphics, item.packs(), 17, 277);
            line(graphics, "Mã " + item.id().substring(0, 8).toUpperCase(java.util.Locale.ROOT), 17, 338);
        } finally {
            graphics.dispose();
        }
        try (var output = new ByteArrayOutputStream()) {
            ImageIO.write(bitmap, "png", output);
            return output.toByteArray();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static void line(Graphics2D graphics, String text, int size, int y) {
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        int width = graphics.getFontMetrics().stringWidth(text);
        graphics.drawString(text, Math.max(48, (800 - width) / 2), y);
    }
}
