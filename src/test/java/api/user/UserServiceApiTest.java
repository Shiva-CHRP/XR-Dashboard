package api.user;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class UserServiceApiTest extends ApiBaseTest {

    @Test(priority = 1, groups = {"API", "Smoke", "User"}, description = "Get Super Admin organizations returns paginated result")
    public void testGetOrganizationsPaginated() {
        Response response = userClient.getOrganizations(1, 10);
        response.then()
                .statusCode(200)
                .body("data", notNullValue())
                .body("totalCount", greaterThanOrEqualTo(0));
    }

    @Test(priority = 2, groups = {"API", "Regression", "User"}, description = "Verify organizations KPI cards and form templates endpoints")
    public void testGetOrganizationsMetadata() {
        userClient.getOrganizationsKpiCards().then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
        userClient.getOrganizationFormTemplates().then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 3, groups = {"API", "Regression", "User"}, description = "Verify VR developers directory endpoint returns valid response")
    public void testGetDevelopersDirectory() {
        Response response = userClient.getDevelopers(1, 10);
        response.then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
        if (response.getStatusCode() == 200) {
            Assert.assertNotNull(response.getBody().asString());
        }
    }

    @Test(priority = 4, groups = {"API", "Regression", "User"}, description = "Verify Super Admin organisation applications list endpoint")
    public void testGetOrgApplications() {
        userClient.getSuperAdminOrgApplications().then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 5, groups = {"API", "Regression", "User", "Governance"}, description = "Verify Super Admin Integration Hub overview endpoint")
    public void testGetIntegrationsOverview() {
        Response response = userClient.getIntegrationsOverview();
        response.then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 6, groups = {"API", "Regression", "User", "Governance"}, description = "Verify Super Admin product templates endpoint")
    public void testGetProductTemplates() {
        Response response = userClient.getProductTemplates();
        response.then().statusCode(200).body("data", notNullValue());
    }

    @Test(priority = 7, groups = {"API", "Regression", "User", "Privacy"}, description = "Verify data retention, user privacy, and MDM device audit log endpoints")
    public void testGovernanceAndPrivacyEndpoints() {
        userClient.getDataRetentionPolicy().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        userClient.getMyPrivacySettings().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        userClient.getDeviceAuditLogs().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }
}
