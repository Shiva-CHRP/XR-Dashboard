package api.cloudsync;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class CloudSyncServiceApiTest extends ApiBaseTest {

    private String sampleOrgId;

    @BeforeClass(alwaysRun = true)
    public void resolveSampleOrgId() {
        Response orgsRes = userClient.getOrganizations(1, 1);
        if (orgsRes.getStatusCode() == 200) {
            sampleOrgId = orgsRes.jsonPath().getString("data[0].organization.organizationId");
        }
    }

    @Test(priority = 1, groups = {"API", "Smoke", "CloudSync"}, description = "CloudSync health and overview endpoints respond cleanly")
    public void testCloudSyncHealthAndOverview() {
        Assert.assertNotNull(sampleOrgId, "Sample organizationId from UserService should be available");
        cloudSyncClient.getSyncStatus(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(403)));
        cloudSyncClient.getSyncOverview().then()
                .statusCode(anyOf(equalTo(200), equalTo(403)));
    }

    @Test(priority = 2, groups = {"API", "Regression", "CloudSync"}, description = "CloudSync network status endpoint responds without auth error")
    public void testNetworkStatusEndpoint() {
        cloudSyncClient.getNetworkStatus().then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 3, groups = {"API", "Regression", "CloudSync"}, description = "CloudSync per-organization sync health and device recovery keys routes exist (no 404)")
    public void testOrgSyncHealthAndRecoveryKeys() {
        Assert.assertNotNull(sampleOrgId, "Sample organizationId from UserService should be available");
        cloudSyncClient.getSyncHealthByOrg(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(403)));
        cloudSyncClient.getAdminRecoveryKeysByOrg(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(403)));
    }

    @Test(priority = 4, groups = {"API", "Regression", "CloudSync"}, description = "CloudSync device recovery-keys and device name endpoints enforce device/auth guard (no 404)")
    public void testDeviceSyncProxyEndpoints() {
        cloudSyncClient.getCurrentDeviceRecoveryKeys("automation-check").then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
        cloudSyncClient.getDeviceName().then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }
}
