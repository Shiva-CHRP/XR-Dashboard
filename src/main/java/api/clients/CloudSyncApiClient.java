package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CloudSyncApiClient {

    private final String baseUrl;

    public CloudSyncApiClient() {
        this.baseUrl = ApiConfig.getCloudSyncUrl();
    }

    public Response getSyncOverview() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_OVERVIEW);
    }

    public Response getSyncStatus() {
        return getSyncStatus((String) null);
    }

    public Response getSyncStatus(String orgIdsCsv) {
        io.restassured.specification.RequestSpecification spec = given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl);
        if (orgIdsCsv != null && !orgIdsCsv.isBlank()) {
            spec = spec.queryParam("orgIds", orgIdsCsv);
        }
        return spec.when()
                .get(ApiEndpoints.CLOUDSYNC_HEALTH);
    }

    public Response getSyncHealthByOrg(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_HEALTH_BY_ORG);
    }

    public Response triggerSync(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .post(ApiEndpoints.CLOUDSYNC_RESYNC_BY_ORG);
    }

    public Response getNetworkStatus() {
        return given(RequestSpecFactory.unauthenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_NETWORK_STATUS);
    }

    public Response getAdminRecoveryKeysByOrg(String orgId) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .pathParam("orgId", orgId)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_ADMIN_RECOVERY_KEYS_BY_ORG);
    }

    public Response getCurrentDeviceRecoveryKeys() {
        return getCurrentDeviceRecoveryKeys("automation-check");
    }

    public Response getCurrentDeviceRecoveryKeys(String windowsUser) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .queryParam("windowsUser", windowsUser)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_DEVICE_RECOVERY_KEYS);
    }

    public Response getDeviceName() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.CLOUDSYNC_DEVICE_NAME);
    }
}
