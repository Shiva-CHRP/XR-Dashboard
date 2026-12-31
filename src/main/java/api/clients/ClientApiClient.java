package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.pojo.client.CreateClientRequest;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ClientApiClient {

    private final String baseUrl;

    public ClientApiClient() {
        this.baseUrl = ApiConfig.getClientUrl();
    }

    public Response createClient(CreateClientRequest request) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .body(request)
            .when()
                .post(ApiEndpoints.CLIENTS);
    }

    public Response getClients(int page, int limit) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .queryParam("page", page)
                .queryParam("limit", limit)
            .when()
                .get(ApiEndpoints.CLIENTS);
    }

    public Response getClientById(String clientId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", clientId)
            .when()
                .get(ApiEndpoints.CLIENTS_ID);
    }

    public Response deleteClient(String clientId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", clientId)
            .when()
                .delete(ApiEndpoints.CLIENTS_ID);
    }

    public Response getDashboardCounts() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ADMIN_DASHBOARD_COUNTS);
    }

    public Response getDepartments() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_DEPARTMENTS);
    }

    public Response getDesignations() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_DESIGNATIONS);
    }

    public Response getMyCapabilities() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ME_CAPABILITIES);
    }

    public Response getAdminRbacOverview() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ADMIN_RBAC_OVERVIEW);
    }

    public Response getCertificateValidity() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ADMIN_CERT_VALIDITY);
    }

    public Response getDocuments() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ADMIN_DOCUMENTS);
    }

    public Response getMedia() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_MEDIA_IMAGES);
    }

    public Response getMediaVideos() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_MEDIA_VIDEOS);
    }

    public Response getPublicCertificateVerify(String certificateId) {
        return given(RequestSpecFactory.unauthenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("certificateId", certificateId)
            .when()
                .get(ApiEndpoints.CLIENT_PUBLIC_CERT_VERIFY);
    }

    public Response getOrgMicrosoftSso(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.CLIENT_ORG_MICROSOFT_SSO);
    }

    public Response getTrainingRecord() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_ADMIN_TRAINING_RECORD);
    }

    public Response getClientHelpdeskTickets() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLIENT_TICKETS_V2);
    }
}
