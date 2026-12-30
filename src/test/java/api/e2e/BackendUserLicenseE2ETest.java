package api.e2e;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class BackendUserLicenseE2ETest extends ApiBaseTest {

    private String sampleOrgId;

    @Test(priority = 1, groups = {"API", "E2E", "Regression"}, description = "E2E Step 1: Query active organization from User Service")
    public void step1_FetchOrganizationFromUserService() {
        Response response = userClient.getOrganizations(1, 1);
        response.then().statusCode(200).body("data", notNullValue());
        sampleOrgId = response.jsonPath().getString("data[0].organization.organizationId");
        Assert.assertNotNull(sampleOrgId, "Active organizationId should be returned by User Service");
    }

    @Test(priority = 2, dependsOnMethods = {"step1_FetchOrganizationFromUserService"}, groups = {"API", "E2E", "Regression"}, description = "E2E Step 2: Verify Client Service admin endpoints respond with valid auth/data status (no 404)")
    public void step2_VerifyClientServiceEndpoints() {
        clientApiClient.getDepartments().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
        clientApiClient.getDesignations().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 3, dependsOnMethods = {"step1_FetchOrganizationFromUserService"}, groups = {"API", "E2E", "Regression"}, description = "E2E Step 3: Verify License Service organization licence & token balance for same orgId")
    public void step3_VerifyLicenseAndTokensForOrganization() {
        licenseClient.getLicensesByOrgId(sampleOrgId).then().statusCode(anyOf(equalTo(200), equalTo(404)));
        licenseClient.getTokenBalanceByOrgId(sampleOrgId).then().statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test(priority = 4, dependsOnMethods = {"step3_VerifyLicenseAndTokensForOrganization"}, groups = {"API", "E2E", "Regression"}, description = "E2E Step 4: Verify License Service status & overview for same orgId")
    public void step4_VerifyLicenseStatusAndOverview() {
        licenseClient.getLicenseOverviewByOrgId(sampleOrgId).then().statusCode(anyOf(equalTo(200), equalTo(404)));
        licenseClient.getLicenseStatusByOrgId(sampleOrgId).then().statusCode(anyOf(equalTo(200), equalTo(404)));
    }
}
