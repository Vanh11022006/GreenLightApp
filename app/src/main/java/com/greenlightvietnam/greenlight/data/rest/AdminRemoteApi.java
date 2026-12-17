package com.greenlightvietnam.greenlight.data.rest;

import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import java.util.Map;
import static com.greenlightvietnam.greenlight.data.rest.JavaHttpService.*;
import java.util.concurrent.Callable;
import com.google.gson.reflect.TypeToken;

public final class AdminRemoteApi {
    private final JavaHttpService http;

    AdminRemoteApi(JavaHttpService http) {
        this.http = http;
    }

    public Callable<AdminKycRequests> pendingKyc(String token) {
        return http.call(get("admin/kyc").header("token", token), AdminKycRequests.class);
    }

    public Callable<Map<String, Object>> approveKyc(String token, String phone) {
        return http.call(post("admin/kyc/{phone}/approve")
                .header("token", token)
                .path("phone", phone),
                new TypeToken<Map<String, Object>>() {});
    }

    public Callable<AdminRegistrations> registrations(String token) {
        return http.call(get("admin/registrations").header("token", token), AdminRegistrations.class);
    }

    public Callable<Map<String, Object>> createAccount(String token, String phone, String name, String password) {
        return http.call(post("admin/accounts").header("token", token)
                .body(Map.of("phone", phone, "name", name, "password", password)), new TypeToken<Map<String, Object>>() {});
    }

    public Callable<Map<String, Object>> createTree(String token, String name, String description, int price) {
        return http.call(post("admin/trees").header("token", token)
                .body(Map.of("name", name, "description", description, "price", price)), new TypeToken<Map<String, Object>>() {});
    }

    public Callable<Map<String, Object>> updateTreePrice(String token, String id, int price) {
        return http.call(put("admin/trees/{id}/price").path("id", id).header("token", token)
                .body(Map.of("price", price)), new TypeToken<Map<String, Object>>() {});
    }

    public Callable<AdminRegistrationAudit> registrationAudit(String token, String id) {
        return http.call(get("admin/registrations/{id}/audit")
                .header("token", token)
                .path("id", id),
                AdminRegistrationAudit.class);
    }

    public Callable<AdminRegistrationAudit> addCompletionDate(String token, String id, AdminCompletionDate completion) {
        return http.call(post("admin/registrations/{id}/completion-date")
                .header("token", token)
                .path("id", id)
                .body(completion),
                AdminRegistrationAudit.class);
    }

    public Callable<AdminCatalog> catalog(String token) {
        return http.call(get("admin/catalog").header("token", token), AdminCatalog.class);
    }

    public Callable<TreeModel> trees(String token) {
        return http.call(get("mobile/config/tree").header("token", token), TreeModel.class);
    }

    public Callable<DemoStore.Registration> decide(String token, String id, AdminDecision decision) {
        return http.call(post("admin/registrations/{id}/status")
                .header("token", token)
                .path("id", id)
                .body(decision),
                DemoStore.Registration.class);
    }

    public Callable<DemoStore.Project> saveProject(String token, DemoStore.Project project) {
        return http.call(put("admin/projects").header("token", token).body(project), DemoStore.Project.class);
    }

    public Callable<DemoStore.Pack> savePack(String token, DemoStore.Pack pack) {
        return http.call(put("admin/packs").header("token", token).body(pack), DemoStore.Pack.class);
    }

    public Callable<Map<String, Object>> logout(String token) {
        return http.call(post("mobile/account/logout").header("token", token), new TypeToken<Map<String, Object>>() {});
    }

    public static <T> T backendValue(Callable<T> call) throws Exception {
        return call.call();
    }
}
