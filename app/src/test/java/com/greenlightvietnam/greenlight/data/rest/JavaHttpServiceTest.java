package com.greenlightvietnam.greenlight.data.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class JavaHttpServiceTest {
    private ServerSocket server;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private JavaHttpService http;

    @Before public void startServer() throws IOException {
        server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        server.setSoTimeout(5000);
        http = new JavaHttpService("http://127.0.0.1:" + server.getLocalPort() + "/api/", false);
    }

    @After public void stopServer() throws IOException {
        if (server != null) server.close();
        executor.shutdownNow();
    }

    @Test public void sendsHeadersEncodedUrlAndJsonWithoutChangingTheResponseType() throws Exception {
        Future<CapturedRequest> exchange = respond("200 OK", "[{\"name\":\"fixture\"}]");
        var result = http.request(JavaHttpService.put("registrations/{id}")
                        .path("id", "mã/1").query("q", "A & B").header("token", "fixture-token")
                        .body(Map.of("active", true)), new TypeToken<List<JsonObject>>() {}).blockingGet().get(0);
        CapturedRequest request = exchange.get(5, TimeUnit.SECONDS);

        assertEquals("PUT /api/registrations/m%C3%A3%2F1?q=A%20%26%20B HTTP/1.1", request.start);
        assertEquals("fixture-token", request.headers.get("token"));
        assertEquals("application/json", request.headers.get("content-type"));
        assertTrue(new Gson().fromJson(request.body, JsonObject.class).get("active").getAsBoolean());
        assertEquals("fixture", result.get("name").getAsString());
    }

    @Test public void exposesServerMessageOnRejectedRequest() throws Exception {
        Future<CapturedRequest> exchange = respond("403 Forbidden", "{\"msg\":\"Bạn không có quyền quản trị.\"}");
        var operation = http.call(JavaHttpService.get("admin/registrations"), JsonObject.class);
        var failure = assertThrows(JavaHttpService.HttpFailure.class, operation::call);
        assertEquals(403, failure.status);
        assertEquals("Bạn không có quyền quản trị.", failure.getMessage());
        assertEquals("GET /api/admin/registrations HTTP/1.1", exchange.get(5, TimeUnit.SECONDS).start);
    }

    private Future<CapturedRequest> respond(String status, String body) {
        return executor.submit(() -> {
            try (Socket socket = server.accept()) {
                socket.setSoTimeout(5000);
                var input = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                String start = readLine(input);
                Map<String, String> headers = new HashMap<>();
                for (String line; !(line = readLine(input)).isEmpty();) {
                    int separator = line.indexOf(':');
                    headers.put(line.substring(0, separator).toLowerCase(Locale.ROOT),
                            line.substring(separator + 1).trim());
                }
                byte[] request = new byte[Integer.parseInt(headers.getOrDefault("content-length", "0"))];
                input.readFully(request);
                byte[] response = body.getBytes(StandardCharsets.UTF_8);
                var output = socket.getOutputStream();
                output.write(("HTTP/1.1 " + status + "\r\nContent-Type: application/json; charset=utf-8"
                        + "\r\nContent-Length: " + response.length + "\r\nConnection: close\r\n\r\n")
                        .getBytes(StandardCharsets.US_ASCII));
                output.write(response);
                output.flush();
                return new CapturedRequest(start, headers, new String(request, StandardCharsets.UTF_8));
            }
        });
    }

    private static String readLine(InputStream input) throws IOException {
        var bytes = new ByteArrayOutputStream();
        for (int value; (value = input.read()) != -1;) {
            if (value == '\n') return bytes.toString("US-ASCII");
            if (value != '\r') bytes.write(value);
        }
        throw new IOException("Incomplete HTTP request");
    }

    private static final class CapturedRequest {
        final String start;
        final Map<String, String> headers;
        final String body;

        CapturedRequest(String start, Map<String, String> headers, String body) {
            this.start = start;
            this.headers = headers;
            this.body = body;
        }
    }
}
