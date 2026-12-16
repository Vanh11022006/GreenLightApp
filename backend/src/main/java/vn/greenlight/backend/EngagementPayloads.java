package vn.greenlight.backend;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class EngagementPayloads {
    private EngagementPayloads() {}

    static Map<String, Object> notice(RegistrationNotifications.Notice notice) {
        String code = "#" + notice.registrationId().substring(0, 8).toUpperCase(Locale.ROOT);
        String message = "Đăng ký " + code + " · " + notice.status().label;
        String reason = notice.rejectionReason();
        return Map.ofEntries(
                Map.entry("id", notice.id()),
                Map.entry("type", "registration_status"),
                Map.entry("title", message),
                Map.entry("content", reason == null ? message : message + "\nLý do: " + reason),
                Map.entry("registration_id", notice.registrationId()),
                Map.entry("registration_code", code),
                Map.entry("status", notice.status().name()),
                Map.entry("status_label", notice.status().label),
                Map.entry("rejection_reason", reason == null ? "" : reason),
                Map.entry("created_at", Orders.time(notice.createdAt())),
                Map.entry("isRead", notice.readAt() != null),
                Map.entry("read_at", notice.readAt() == null ? "" : Orders.time(notice.readAt()))
        );
    }

    static Map<String, Object> feedback(OrderFeedback.Feedback entry) {
        boolean answered = entry.repliedAt() != null;
        var result = new HashMap<String, Object>();
        result.put("id", entry.id());
        result.put("registration_id", entry.registrationId());
        result.put("content", entry.content());
        result.put("created_at", Orders.time(entry.createdAt()));
        result.put("status", answered ? "ANSWERED" : "WAITING");
        result.put("status_label", answered ? "Đã trả lời" : "Chờ trả lời");
        if (answered) {
            result.put("reply", entry.reply());
            result.put("replied_at", Orders.time(entry.repliedAt()));
        }
        return result;
    }
}
