package com.pethealthtracker.app.api;

import com.pethealthtracker.app.api.dto.AuthResponsePayload;
import com.pethealthtracker.app.api.dto.PetPayload;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP client for the Pet Health Tracker REST API (JSON via JDK only — no Jackson on the classpath).
 */
public final class PetHealthApiClient {

    private static final PetHealthApiClient INSTANCE = new PetHealthApiClient();

    private final String baseUrl;
    private final HttpClient httpClient;

    private PetHealthApiClient() {
        this.baseUrl = stripTrailingSlash(resolveBaseUrl());
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public static PetHealthApiClient getInstance() {
        return INSTANCE;
    }

    private static String resolveBaseUrl() {
        String prop = System.getProperty("api.base-url");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        Properties p = new Properties();
        try (InputStream in = PetHealthApiClient.class.getResourceAsStream("/api.properties")) {
            if (in != null) {
                p.load(in);
                String url = p.getProperty("api.base-url");
                if (url != null && !url.isBlank()) {
                    return url.trim();
                }
            }
        } catch (IOException ignored) {
            // fall through
        }
        return "http://127.0.0.1:8080";
    }

    private static String stripTrailingSlash(String url) {
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    public CompletableFuture<AuthResponsePayload> register(String username, String password, String email) {
        String json = writeJson(Map.of(
                "username", username,
                "password", password,
                "email", email
        ));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/auth/register"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return sendJson(request, 201, PetHealthApiClient::parseAuthResponse);
    }

    public CompletableFuture<AuthResponsePayload> login(String username, String password) {
        String json = writeJson(Map.of(
                "username", username,
                "password", password
        ));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/auth/login"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return sendJson(request, 200, PetHealthApiClient::parseAuthResponse);
    }

    public CompletableFuture<List<PetPayload>> listPets() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/pets"))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();
        return sendJsonList(request, 200);
    }

    public CompletableFuture<PetPayload> createPet(String name, String species, int age, String ownerName) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("species", species);
        body.put("age", age);
        body.put("ownerName", ownerName);
        String json = writeJson(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/pets"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return sendJson(request, 201, PetHealthApiClient::parsePetPayload);
    }

    public CompletableFuture<PetPayload> updatePet(long id, String name, String species, int age, String ownerName) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("species", species);
        body.put("age", age);
        body.put("ownerName", ownerName);
        String json = writeJson(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/pets/" + id))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return sendJson(request, 200, PetHealthApiClient::parsePetPayload);
    }

    public CompletableFuture<Void> deletePet(long id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/pets/" + id))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .DELETE()
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(response -> {
                    if (response.statusCode() == 204) {
                        return null;
                    }
                    throw new CompletionException(new ApiException(extractMessage(response.body()), response.statusCode()));
                });
    }

    private static String writeJson(Map<String, ?> body) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, ?> e : body.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(jsonString(e.getKey())).append(':');
            appendJsonValue(sb, e.getValue());
        }
        return sb.append('}').toString();
    }

    private static void appendJsonValue(StringBuilder sb, Object v) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v.toString());
        } else {
            sb.append(jsonString(String.valueOf(v)));
        }
    }

    private static String jsonString(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    private static AuthResponsePayload parseAuthResponse(String body) throws IOException {
        AuthResponsePayload a = new AuthResponsePayload();
        a.setUserId(findOptLong(body, "userId"));
        a.setUsername(findString(body, "username"));
        a.setMessage(findString(body, "message"));
        return a;
    }

    private static PetPayload parsePetPayload(String body) throws IOException {
        PetPayload p = new PetPayload();
        p.setId(findOptLong(body, "id"));
        p.setName(findString(body, "name"));
        p.setSpecies(findString(body, "species"));
        p.setAge(findInt(body, "age", 0));
        p.setOwnerName(findString(body, "ownerName"));
        return p;
    }

    private static Long findOptLong(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(null|-?\\d+)").matcher(json);
        if (!m.find()) {
            return null;
        }
        String g = m.group(1);
        if ("null".equals(g)) {
            return null;
        }
        return Long.parseLong(g);
    }

    private static int findInt(String json, String key, int defaultValue) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : defaultValue;
    }

    private static String findString(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (!m.find()) {
            return null;
        }
        return unescapeJsonString(m.group(1));
    }

    private static String unescapeJsonString(String s) {
        return s.replace("\\\\", "\\").replace("\\\"", "\"");
    }

    private static List<PetPayload> parsePetPayloadList(String body) throws IOException {
        String trimmed = body.trim();
        if (!trimmed.startsWith("[")) {
            throw new IOException("Expected JSON array");
        }
        if ("[]".equals(trimmed)) {
            return List.of();
        }
        List<String> objectStrings = splitTopLevelJsonObjects(trimmed);
        List<PetPayload> out = new ArrayList<>(objectStrings.size());
        for (String obj : objectStrings) {
            out.add(parsePetPayload(obj));
        }
        return out;
    }

    /**
     * Assumes {@code arrayJson} is a well-formed JSON array of objects (no nested arrays in pets).
     */
    private static List<String> splitTopLevelJsonObjects(String arrayJson) throws IOException {
        String inner = arrayJson.trim();
        inner = inner.substring(1, inner.length() - 1).trim();
        if (inner.isEmpty()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < inner.length()) {
            while (i < inner.length() && Character.isWhitespace(inner.charAt(i))) {
                i++;
            }
            if (i >= inner.length()) {
                break;
            }
            if (inner.charAt(i) != '{') {
                throw new IOException("Expected object in array");
            }
            int start = i;
            int depth = 0;
            boolean inString = false;
            boolean escape = false;
            for (; i < inner.length(); i++) {
                char c = inner.charAt(i);
                if (escape) {
                    escape = false;
                    continue;
                }
                if (c == '\\' && inString) {
                    escape = true;
                    continue;
                }
                if (c == '"') {
                    inString = !inString;
                    continue;
                }
                if (!inString) {
                    if (c == '{') {
                        depth++;
                    } else if (c == '}') {
                        depth--;
                        if (depth == 0) {
                            i++;
                            break;
                        }
                    }
                }
            }
            out.add(inner.substring(start, i).trim());
            while (i < inner.length() && Character.isWhitespace(inner.charAt(i))) {
                i++;
            }
            if (i < inner.length() && inner.charAt(i) == ',') {
                i++;
            }
        }
        return out;
    }

    private <T> CompletableFuture<T> sendJson(HttpRequest request, int expectedStatus,
                                              JsonParser<T> parser) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(response -> parseBody(response, expectedStatus, parser));
    }

    private CompletableFuture<List<PetPayload>> sendJsonList(HttpRequest request, int expectedStatus) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(response -> parseListBody(response, expectedStatus));
    }

    @FunctionalInterface
    private interface JsonParser<T> {
        T parse(String body) throws IOException;
    }

    private static <T> T parseBody(HttpResponse<String> response, int expectedStatus, JsonParser<T> parser) {
        int code = response.statusCode();
        String body = response.body();
        if (code == expectedStatus) {
            try {
                return parser.parse(body);
            } catch (IOException e) {
                throw new CompletionException(new ApiException("Invalid response from server", e));
            }
        }
        throw new CompletionException(new ApiException(extractMessage(body), code));
    }

    private static List<PetPayload> parseListBody(HttpResponse<String> response, int expectedStatus) {
        int code = response.statusCode();
        String body = response.body();
        if (code == expectedStatus) {
            try {
                return parsePetPayloadList(body);
            } catch (IOException e) {
                throw new CompletionException(new ApiException("Invalid response from server", e));
            }
        }
        throw new CompletionException(new ApiException(extractMessage(body), code));
    }

    private static String extractMessage(String body) {
        if (body == null || body.isBlank()) {
            return "Request failed";
        }
        try {
            String msg = findString(body, "message");
            if (msg != null && !msg.isBlank()) {
                return msg;
            }
        } catch (Exception ignored) {
            // use raw body
        }
        return body.length() > 200 ? body.substring(0, 200) + "…" : body;
    }

    public static ApiException unwrap(Throwable t) {
        Throwable cur = t;
        while (cur != null) {
            if (cur instanceof ApiException ae) {
                return ae;
            }
            cur = cur.getCause();
        }
        if (t != null && t.getMessage() != null) {
            return new ApiException(t.getMessage(), t);
        }
        return new ApiException("Unknown error");
    }
}
