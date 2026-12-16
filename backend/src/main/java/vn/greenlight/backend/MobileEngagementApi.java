package vn.greenlight.backend;

import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

import static vn.greenlight.backend.ApiFailure.require;

@RestController
@RequestMapping("/api/mobile/user")
class MobileEngagementApi {
    record ReadNotice(UUID id) {}
    record Message(String content) {}

    private static final int NOTICES_PER_PAGE = 30;
    private final Accounts accounts;
    private final Orders orders;
    private final RegistrationNotifications notifications;
    private final FavoriteProjects favorites;
    private final OrderFeedback feedback;

    MobileEngagementApi(Accounts accounts, Orders orders, RegistrationNotifications notifications,
                        FavoriteProjects favorites, OrderFeedback feedback) {
        this.accounts = accounts;
        this.orders = orders;
        this.notifications = notifications;
        this.favorites = favorites;
        this.feedback = feedback;
    }

    @GetMapping("/notification")
    Map<String, Object> notifications(@RequestHeader(value = "token", required = false) String token,
                                      @RequestHeader(value = "index", defaultValue = "0") int index) {
        String owner = accounts.user(token).phone();
        require(index >= 0, "Số trang không hợp lệ.");
        var rows = notifications.list(owner, (long) index * NOTICES_PER_PAGE, NOTICES_PER_PAGE + 1);
        boolean more = rows.size() > NOTICES_PER_PAGE;
        var entries = rows.stream().limit(NOTICES_PER_PAGE).map(EngagementPayloads::notice).toList();
        return MobilePayloads.ok(Map.of("data", entries, "list", entries, "index", more ? (long) index + 1 : 0));
    }

    @PostMapping("/readNotification")
    Map<String, Object> readNotification(@RequestHeader(value = "token", required = false) String token,
                                         @RequestBody ReadNotice request) {
        String owner = accounts.user(token).phone();
        require(request.id() != null, "Cần mã thông báo.");
        return data(EngagementPayloads.notice(notifications.markRead(owner, request.id())));
    }

    @GetMapping("/registrations/{id}")
    Map<String, Object> order(@RequestHeader(value = "token", required = false) String token, @PathVariable String id) {
        String viewer = accounts.user(token).phone();
        return data(MobilePayloads.history(orders.view(viewer, id), viewer));
    }

    @GetMapping("/favorites")
    Map<String, Object> favorites(@RequestHeader(value = "token", required = false) String token) {
        return data(favorites.list(accounts.user(token).phone()).stream().map(MobilePayloads::project).toList());
    }

    @GetMapping("/favorites/{projectId}")
    Map<String, Object> favoriteState(@RequestHeader(value = "token", required = false) String token,
                                      @PathVariable String projectId) {
        return favorite(projectId, favorites.contains(accounts.user(token).phone(), projectId));
    }

    @PutMapping("/favorites/{projectId}")
    Map<String, Object> saveFavorite(@RequestHeader(value = "token", required = false) String token,
                                     @PathVariable String projectId) {
        favorites.add(accounts.user(token).phone(), projectId);
        return favorite(projectId, true);
    }

    @DeleteMapping("/favorites/{projectId}")
    Map<String, Object> removeFavorite(@RequestHeader(value = "token", required = false) String token,
                                       @PathVariable String projectId) {
        favorites.remove(accounts.user(token).phone(), projectId);
        return favorite(projectId, false);
    }

    @GetMapping("/registrations/{id}/feedback")
    Map<String, Object> feedback(@RequestHeader(value = "token", required = false) String token, @PathVariable String id) {
        var order = orders.own(accounts.user(token).phone(), id);
        return data(feedback.list(order.id()).stream().map(EngagementPayloads::feedback).toList());
    }

    @PostMapping("/registrations/{id}/feedback")
    Map<String, Object> addFeedback(@RequestHeader(value = "token", required = false) String token,
                                    @PathVariable String id, @RequestBody Message message) {
        var order = orders.own(accounts.user(token).phone(), id);
        return data(EngagementPayloads.feedback(feedback.add(order.id(), message.content())));
    }

    private static Map<String, Object> favorite(String projectId, boolean saved) {
        return data(Map.of("project_id", projectId, "saved", saved));
    }

    private static Map<String, Object> data(Object result) {
        return MobilePayloads.ok(Map.of("data", result));
    }
}
