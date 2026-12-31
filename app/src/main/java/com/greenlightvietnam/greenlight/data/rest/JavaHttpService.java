package com.greenlightvietnam.greenlight.data.rest;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.greenlightvietnam.greenlight.utils.custom.InputStreamRequestBody;
import io.reactivex.rxjava3.core.Single;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

final class JavaHttpService {
    private final String baseUrl;
    private final MockApi mock;
    private final Gson gson = new Gson();

    JavaHttpService(String baseUrl, boolean simulated) {
        this.baseUrl = baseUrl;
        mock = simulated ? new MockApi() : null;
    }

    <T> Single<T> request(Request request, Class<T> responseType) {
        return request(request, TypeToken.get(responseType));
    }

    <T> Single<T> request(Request request, TypeToken<T> responseType) {
        return Single.fromCallable(call(request, responseType));
    }

    <T> Callable<T> call(Request request, Class<T> responseType) {
        return call(request, TypeToken.get(responseType));
    }

    <T> Callable<T> call(Request request, TypeToken<T> responseType) {
        return () -> {
            URL url = new URL(new URL(baseUrl), request.route);
            String content = mock == null ? exchange(url, request) : mock.respond(url, request);
            T response = gson.fromJson(content, responseType.getType());
            if (response == null) throw new IOException("Máy chủ trả về dữ liệu trống.");
            return response;
        };
    }

    private String exchange(URL url, Request request) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod(request.method);
            connection.setConnectTimeout(request.connectTimeoutMillis);
            connection.setReadTimeout(request.readTimeoutMillis);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            for (var header : request.headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            if (request.body != null) {
                connection.setDoOutput(true);
                if (request.body instanceof InputStreamRequestBody file) {
                    connection.setChunkedStreamingMode(0);
                    try (OutputStream output = connection.getOutputStream()) {
                        file.writeTo(output);
                    }
                } else {
                    byte[] json = gson.toJson(request.body).getBytes(StandardCharsets.UTF_8);
                    connection.setRequestProperty("Content-Type", "application/json");
                    connection.setFixedLengthStreamingMode(json.length);
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(json);
                    }
                }
            }
            int status = connection.getResponseCode();
            if (status >= 200 && status < 300) return read(connection.getInputStream());
            throw new HttpFailure(status, errorMessage(status, read(connection.getErrorStream())));
        } finally {
            connection.disconnect();
        }
    }

    static final class HttpFailure extends IOException {
        final int status;

        HttpFailure(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private String errorMessage(int status, String content) {
        try {
            JsonObject payload = gson.fromJson(content, JsonObject.class);
            if (payload != null && payload.has("msg") && payload.get("msg").isJsonPrimitive()) {
                String message = payload.get("msg").getAsString();
                if (!message.trim().isEmpty()) return message;
            }
        } catch (JsonParseException ignored) {
            // Other servers may return an HTML or plain-text error page.
        }
        return "Yêu cầu thất bại (" + status + ").";
    }

    private static String read(InputStream stream) throws IOException {
        if (stream == null) return "";
        try (InputStream input = stream; ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[8192];
            for (int size; (size = input.read(chunk)) != -1; ) buffer.write(chunk, 0, size);
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    static Request get(String route) { return new Request("GET", route); }
    static Request post(String route) { return new Request("POST", route); }
    static Request put(String route) { return new Request("PUT", route); }
    static Request delete(String route) { return new Request("DELETE", route); }

    static final class Request {
        private final String method;
        private String route;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private Object body;
        private int connectTimeoutMillis = 8_000;
        private int readTimeoutMillis = 15_000;

        private Request(String method, String route) {
            this.method = method;
            this.route = route;
        }

        Request header(String name, Object value) {
            if (value != null) headers.put(name, value.toString());
            return this;
        }

        Request path(String name, String value) {
            if (value.isEmpty() || ".".equals(value) || "..".equals(value)) {
                throw new IllegalArgumentException("Mã trong đường dẫn không hợp lệ.");
            }
            route = route.replace("{" + name + "}", encode(value));
            return this;
        }

        Request query(String name, Object value) {
            if (value != null) route += (route.contains("?") ? "&" : "?") + encode(name) + "=" + encode(value.toString());
            return this;
        }

        Request body(Object value) {
            body = value;
            return this;
        }

        Request timeouts(int connectMillis, int readMillis) {
            connectTimeoutMillis = connectMillis;
            readTimeoutMillis = readMillis;
            return this;
        }

        String header(String name) { return headers.getOrDefault(name, ""); }
        String method() { return method; }
        Object body() { return body; }

        private static String encode(String value) {
            try {
                return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
            } catch (UnsupportedEncodingException error) {
                throw new AssertionError(error);
            }
        }
    }

    static List<String> pathSegments(URL url) {
        List<String> result = new ArrayList<>();
        String path = url.getPath();
        for (String segment : path.substring(path.startsWith("/") ? 1 : 0).split("/", -1)) {
            result.add(decode(segment));
        }
        return result;
    }

    static String queryValue(URL url, String key) {
        String query = url.getQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                if (decode(parts[0]).equals(key)) {
                    return parts.length > 1 ? decode(parts[1]) : "";
                }
            }
        }
        return "";
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException error) {
            throw new AssertionError(error);
        }
    }
}
