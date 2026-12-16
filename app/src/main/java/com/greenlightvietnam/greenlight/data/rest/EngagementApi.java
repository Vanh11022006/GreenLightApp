package com.greenlightvietnam.greenlight.data.rest;

import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import static com.greenlightvietnam.greenlight.data.rest.JavaHttpService.*;
import com.google.gson.reflect.TypeToken;

final class EngagementApi {
    private final JavaHttpService http;

    EngagementApi(JavaHttpService http) {
        this.http = http;
    }

    public Single<ProjectModel> favorites(String token) {
        return http.request(get("mobile/user/favorites").header("token", token), ProjectModel.class);
    }

    public Single<EngagementResponse<FavoriteState>> favorite(String token, String id) {
        return http.request(get("mobile/user/favorites/{id}")
                .header("token", token)
                .path("id", id),
                new TypeToken<EngagementResponse<FavoriteState>>() {});
    }

    public Single<EngagementResponse<FavoriteState>> save(String token, String id) {
        return http.request(put("mobile/user/favorites/{id}")
                .header("token", token)
                .path("id", id),
                new TypeToken<EngagementResponse<FavoriteState>>() {});
    }

    public Single<EngagementResponse<FavoriteState>> remove(String token, String id) {
        return http.request(delete("mobile/user/favorites/{id}")
                .header("token", token)
                .path("id", id),
                new TypeToken<EngagementResponse<FavoriteState>>() {});
    }

    public Single<EngagementResponse<List<OrderFeedback>>> userFeedback(String token, String id) {
        return http.request(get("mobile/user/registrations/{id}/feedback")
                .header("token", token)
                .path("id", id),
                new TypeToken<EngagementResponse<List<OrderFeedback>>>() {});
    }

    public Single<EngagementResponse<OrderFeedback>> send(String token, String id, FeedbackMessage body) {
        return http.request(post("mobile/user/registrations/{id}/feedback")
                .header("token", token)
                .path("id", id)
                .body(body),
                new TypeToken<EngagementResponse<OrderFeedback>>() {});
    }

    public Single<EngagementResponse<List<OrderFeedback>>> adminFeedback(String token, String id) {
        return http.request(get("admin/registrations/{id}/feedback")
                .header("token", token)
                .path("id", id),
                new TypeToken<EngagementResponse<List<OrderFeedback>>>() {});
    }

    public Single<EngagementResponse<OrderFeedback>> reply(String token, String id, String entry, FeedbackReply body) {
        return http.request(put("admin/registrations/{id}/feedback/{entry}/reply")
                .header("token", token)
                .path("id", id)
                .path("entry", entry)
                .body(body),
                new TypeToken<EngagementResponse<OrderFeedback>>() {});
    }
}
