package api.spec;

import api.auth.TokenManager;
import api.config.ApiConfig;
import api.filter.ExtentRestAssuredFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * RequestSpecFactory - Factory for pre-configured RestAssured RequestSpecifications
 * with centralized HTTP timeouts and ExtentReports HTTP request & response logging.
 */
public class RequestSpecFactory {

    private static final ExtentRestAssuredFilter EXTENT_FILTER = new ExtentRestAssuredFilter();
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int SOCKET_TIMEOUT_MS = 30_000;
    private static final int CONN_REQUEST_TIMEOUT_MS = 10_000;

    private static final RestAssuredConfig TIMEOUT_CONFIG = RestAssuredConfig.config()
            .httpClient(HttpClientConfig.httpClientConfig()
                    .setParam("http.connection.timeout", CONNECT_TIMEOUT_MS)
                    .setParam("http.socket.timeout", SOCKET_TIMEOUT_MS)
                    .setParam("http.connection-manager.timeout", (long) CONN_REQUEST_TIMEOUT_MS));

    private RequestSpecFactory() {}

    private static RequestSpecBuilder baseBuilder() {
        return new RequestSpecBuilder()
                .setConfig(TIMEOUT_CONFIG)
                .setRelaxedHTTPSValidation()
                .addFilter(EXTENT_FILTER);
    }

    /**
     * RequestSpec authenticated with JWT Bearer token.
     */
    public static RequestSpecification authenticatedSpec() {
        return baseBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + TokenManager.getToken())
                .build();
    }

    /**
     * RequestSpec authenticated with service-to-service X-Admin-Key.
     */
    public static RequestSpecification adminKeySpec() {
        return baseBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("X-Admin-Key", ApiConfig.getAdminKey())
                .build();
    }

    /**
     * Unauthenticated JSON RequestSpec.
     */
    public static RequestSpecification unauthenticatedSpec() {
        return baseBuilder()
                .setContentType(ContentType.JSON)
                .build();
    }

    /**
     * MultiPart RequestSpec for S3 file uploads.
     */
    public static RequestSpecification multiPartSpec() {
        return baseBuilder()
                .setContentType(ContentType.MULTIPART)
                .addHeader("Authorization", "Bearer " + TokenManager.getToken())
                .build();
    }
}
