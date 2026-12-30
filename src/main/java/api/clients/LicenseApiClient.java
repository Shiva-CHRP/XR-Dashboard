package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.pojo.license.CreateLicenseRequest;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class LicenseApiClient {

    private final String baseUrl;

    public LicenseApiClient() {
        this.baseUrl = ApiConfig.getLicenseUrl();
    }

    public Response createLicense(CreateLicenseRequest request) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .body(request)
            .when()
                .post(ApiEndpoints.LICENSES);
    }

    public Response getLicenseById(String licenseId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", licenseId)
            .when()
                .get(ApiEndpoints.LICENSES_ID);
    }

    public Response revokeLicense(String licenseId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("id", licenseId)
            .when()
                .put(ApiEndpoints.LICENSES_REVOKE);
    }

    public Response getLicensesByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.LICENSES_BY_ORG);
    }

    public Response getLicenseOverviewByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.LICENSES_OVERVIEW_BY_ORG);
    }

    public Response getLicenseStatusByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.LICENSES_STATUS_BY_ORG);
    }

    public Response validateLicenseByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.LICENSES_VALIDATE_BY_ORG);
    }

    public Response getTokenBalanceByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.TOKENS_BALANCE_BY_ORG);
    }

    public Response getInvoicesByOrgId(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.INVOICES_BY_ORG);
    }

    public Response getLicensesByClientId(String clientId) {
        return getLicensesByOrgId(clientId);
    }
}
