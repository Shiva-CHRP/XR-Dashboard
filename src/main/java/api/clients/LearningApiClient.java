package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * LearningApiClient - API client for LearningService (:5005) SCORM / cmi5 packages and xAPI LRS endpoints.
 */
public class LearningApiClient {

    private final String baseUrl;

    public LearningApiClient() {
        this.baseUrl = ApiConfig.getLearningUrl();
    }

    public Response getCatalog() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.LEARNING_CATALOG);
    }

    public Response getPackages() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.LEARNING_PACKAGES);
    }

    public Response getLrsInfo() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.LEARNING_LRS_INFO);
    }

    public Response getLrsStatements() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.LEARNING_LRS_STATEMENTS);
    }
}
