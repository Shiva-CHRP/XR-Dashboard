package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.pojo.user.CreateUserRequest;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import java.io.File;

import static io.restassured.RestAssured.given;

public class UserApiClient {

    private final String baseUrl;

    public UserApiClient() {
        this.baseUrl = ApiConfig.getUserUrl();
    }

    public Response getOrganizations(int page, int pageSize) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .queryParam("page", page)
                .queryParam("pageSize", pageSize)
            .when()
                .get(ApiEndpoints.ORGANIZATIONS);
    }

    public Response getOrganizationsKpiCards() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.ORGANIZATIONS_KPI_CARDS);
    }

    public Response getOrganizationFormTemplates() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.ORGANIZATIONS_FORM_TEMPLATES);
    }

    public Response getDevelopers(int page, int pageSize) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .queryParam("page", page)
                .queryParam("pageSize", pageSize)
            .when()
                .get(ApiEndpoints.DEVELOPERS);
    }

    public Response getSuperAdminOrgApplications() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SA_ORG_APPLICATIONS);
    }

    public Response getUsers(int page, int pageSize) {
        return getOrganizations(page, pageSize);
    }

    public Response createUser(CreateUserRequest request) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .body(request)
            .when()
                .post(ApiEndpoints.USERS);
    }

    public Response getUserById(String userId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", userId)
            .when()
                .get(ApiEndpoints.USERS_ID);
    }

    public Response deleteUser(String userId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", userId)
            .when()
                .delete(ApiEndpoints.USERS_ID);
    }

    public Response uploadAvatar(String userId, File imageFile) {
        return given(RequestSpecFactory.multiPartSpec())
                .baseUri(baseUrl)
                .pathParam("id", userId)
                .multiPart("file", imageFile, "image/png")
            .when()
                .post(ApiEndpoints.USERS_AVATAR);
    }

    public Response getIntegrationsOverview() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SA_INTEGRATIONS_OVERVIEW);
    }

    public Response getDataRetentionPolicy() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SA_DATA_RETENTION);
    }

    public Response getProductTemplates() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SA_PRODUCT_TEMPLATES);
    }

    public Response getMyPrivacySettings() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.USERS_ME_PRIVACY);
    }

    public Response getDeviceAuditLogs() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.DEVICES_AUDIT_LOGS);
    }
}
