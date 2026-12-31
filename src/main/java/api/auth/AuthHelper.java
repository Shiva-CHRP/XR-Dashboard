package api.auth;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.pojo.auth.LoginRequest;
import api.pojo.auth.LoginResponse;
import api.spec.RequestSpecFactory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * AuthHelper - Thread-safe acquisition and caching of JWT tokens from Identity Service.
 */
public class AuthHelper {

    private static volatile String cachedToken = null;
    private static volatile long tokenExpiryMillis = 0;
    private static volatile String lastAuthFailureMessage = null;

    private AuthHelper() {}

    /**
     * Retrieves a valid cached JWT token or requests a new one from Identity Service.
     * Short-circuits on a failed login within the same suite run so subsequent tests
     * do not repeatedly hit /api/auth/login and trigger account lockout.
     */
    public static synchronized String getValidJwtToken() {
        if (cachedToken != null && System.currentTimeMillis() < tokenExpiryMillis) {
            return cachedToken;
        }
        if (lastAuthFailureMessage != null) {
            throw new RuntimeException(lastAuthFailureMessage);
        }

        LoginRequest loginReq = new LoginRequest(ApiConfig.getAdminEmail(), ApiConfig.getAdminPassword());

        try {
            io.restassured.response.Response rawRes = given(RequestSpecFactory.unauthenticatedSpec())
                    .baseUri(ApiConfig.getIdentityUrl())
                    .body(loginReq)
                .when()
                    .post(ApiEndpoints.AUTH_LOGIN)
                .then()
                    .extract().response();

            int status = rawRes.getStatusCode();
            if (status == 409) {
                boolean allowEviction = !"false".equalsIgnoreCase(System.getProperty("api.allowSessionEviction", "true"));
                if (!allowEviction) {
                    String msg = "Session limit reached (HTTP 409) and api.allowSessionEviction=false — aborting without evicting any active session.";
                    lastAuthFailureMessage = msg;
                    throw new IllegalStateException(msg);
                }
                rawRes = forceLogoutOldestAndLogin(rawRes);
                status = rawRes.getStatusCode();
            }
            if (status != 200) {
                String body = rawRes.getBody() != null ? rawRes.getBody().asString() : "";
                String msg = "Failed to acquire JWT token from Identity Service (" + ApiConfig.getIdentityUrl()
                        + "): HTTP " + status + (body.isBlank() ? "" : " - " + body);
                lastAuthFailureMessage = msg;
                throw new IllegalStateException(msg);
            }

            // Also parse token directly via jsonPath first so minor POJO field shifts never break JWT extraction
            String token = rawRes.jsonPath().getString("token");
            if (token == null || token.isBlank()) {
                LoginResponse response = rawRes.as(LoginResponse.class);
                token = response != null ? response.getToken() : null;
            }
            if (token == null || token.isBlank()) {
                token = rawRes.getCookie("access_token");
            }
            if (token == null || token.isBlank()) {
                String msg = "Identity login returned 200 but neither body 'token' nor 'access_token' cookie was present (tokenDelivery=" + rawRes.jsonPath().getString("tokenDelivery") + ", requiresMfa=" + rawRes.jsonPath().getString("requiresMfa") + ").";
                lastAuthFailureMessage = msg;
                throw new IllegalStateException(msg);
            }
            cachedToken = token;
            lastAuthFailureMessage = null;
            tokenExpiryMillis = resolveTokenExpiryMillis(rawRes, token);
            return cachedToken;
        } catch (Exception e) {
            if (lastAuthFailureMessage == null) {
                lastAuthFailureMessage = "Failed to acquire JWT token from Identity Service (" + ApiConfig.getIdentityUrl() + "): " + e.getMessage();
            }
            throw new RuntimeException(lastAuthFailureMessage, e);
        }
    }

    /**
     * Clears the cached token so the next call forces a new authentication handshake.
     */
    public static synchronized void invalidateToken() {
        cachedToken = null;
        tokenExpiryMillis = 0;
        lastAuthFailureMessage = null;
    }

    /**
     * Revokes the cached session on Identity Service (best-effort) and clears local cache.
     */
    public static synchronized void logoutCachedToken() {
        String token = cachedToken;
        invalidateToken();
        if (token != null && !token.isBlank()) {
            logoutToken(token);
        }
    }

    /**
     * Best-effort logout for a specific JWT so test runs do not leak concurrent sessions.
     */
    public static void logoutToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            given(RequestSpecFactory.unauthenticatedSpec())
                    .baseUri(ApiConfig.getIdentityUrl())
                    .header("Authorization", "Bearer " + token)
                .when()
                    .post(ApiEndpoints.AUTH_LOGOUT);
        } catch (Exception ignored) {
            // Best-effort cleanup
        }
    }

    private static long resolveTokenExpiryMillis(io.restassured.response.Response rawRes, String jwt) {
        long safetyBufferMs = 2L * 60L * 1000L;
        long fallbackExpiryMs = System.currentTimeMillis() + (450L * 60L * 1000L); // ~7.5h (backend max hard expiry is 8h)
        try {
            String expiryIso = rawRes.jsonPath().getString("tokenExpiry");
            if (expiryIso != null && !expiryIso.isBlank()) {
                return java.time.Instant.parse(expiryIso).toEpochMilli() - safetyBufferMs;
            }
        } catch (Exception ignored) {}
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length >= 2) {
                byte[] decoded = java.util.Base64.getUrlDecoder().decode(parts[1]);
                String payload = new String(decoded, java.nio.charset.StandardCharsets.UTF_8);
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payload);
                if (m.find()) {
                    return Long.parseLong(m.group(1)) * 1000L - safetyBufferMs;
                }
            }
        } catch (Exception ignored) {}
        return fallbackExpiryMs;
    }

    private static io.restassured.response.Response forceLogoutOldestAndLogin(io.restassured.response.Response conflictRes) {
        String selectionToken = conflictRes.jsonPath().getString("sessionSelectionToken");
        if (selectionToken == null || selectionToken.isBlank()) {
            selectionToken = conflictRes.getCookie("session_selection_token");
        }
        List<Map<String, Object>> sessions = conflictRes.jsonPath().getList("activeSessions");
        if (selectionToken == null || selectionToken.isBlank() || sessions == null || sessions.isEmpty()) {
            return conflictRes;
        }
        Map<String, Object> oldest = sessions.stream()
                .filter(s -> s.get("sessionId") != null)
                .min(Comparator.comparing(s -> String.valueOf(s.getOrDefault("createdAt", ""))))
                .orElse(sessions.get(0));
        Object sessionId = oldest.get("sessionId");
        if (sessionId == null) {
            return conflictRes;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("sessionSelectionToken", selectionToken);
        payload.put("sessionIdToRevoke", sessionId.toString());
        payload.put("deviceInfo", "API Automation Suite");
        payload.put("browserName", "RestAssured");

        return given(RequestSpecFactory.unauthenticatedSpec())
                .baseUri(ApiConfig.getIdentityUrl())
                .body(payload)
            .when()
                .post(ApiEndpoints.AUTH_FORCE_LOGOUT_AND_LOGIN)
            .then()
                .extract().response();
    }
}
