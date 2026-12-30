package api.license;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class LicenseServiceApiTest extends ApiBaseTest {

    private String sampleOrgId;

    @BeforeClass(alwaysRun = true)
    public void resolveSampleOrgId() {
        Response orgsRes = userClient.getOrganizations(1, 1);
        if (orgsRes.getStatusCode() == 200) {
            sampleOrgId = orgsRes.jsonPath().getString("data[0].organization.organizationId");
        }
    }

    @Test(priority = 1, groups = {"API", "Smoke", "License"}, description = "Get licences and overview by organization ID")
    public void testGetLicenseByOrganization() {
        Assert.assertNotNull(sampleOrgId, "Sample organizationId from UserService should be available");
        licenseClient.getLicensesByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        licenseClient.getLicenseOverviewByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test(priority = 2, groups = {"API", "Regression", "License"}, description = "Validate license status by organization ID")
    public void testValidateLicenseByOrganization() {
        Assert.assertNotNull(sampleOrgId, "Sample organizationId from UserService should be available");
        licenseClient.validateLicenseByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(400), equalTo(404)));
        licenseClient.getLicenseStatusByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test(priority = 3, groups = {"API", "Regression", "License"}, description = "Verify token balance and invoices endpoints by organization ID")
    public void testGetTokenBalanceAndInvoicesByOrganization() {
        Assert.assertNotNull(sampleOrgId, "Sample organizationId from UserService should be available");
        licenseClient.getTokenBalanceByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        licenseClient.getInvoicesByOrgId(sampleOrgId).then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
    }
}
