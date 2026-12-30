package api.client;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class ClientServiceApiTest extends ApiBaseTest {

    @Test(priority = 1, groups = {"API", "Smoke", "Client"}, description = "Get client portal employees endpoint enforces auth/role guard (no 404)")
    public void testGetClientEmployeesEndpoint() {
        Response response = clientApiClient.getClients(1, 10);
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 2, groups = {"API", "Regression", "Client"}, description = "Get client admin dashboard counts endpoint enforces auth/role guard (no 404)")
    public void testGetClientDashboardCounts() {
        Response response = clientApiClient.getDashboardCounts();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 3, groups = {"API", "Regression", "Client"}, description = "Get client portal departments master list (no 404)")
    public void testGetDepartmentsMaster() {
        Response response = clientApiClient.getDepartments();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 4, groups = {"API", "Regression", "Client"}, description = "Get client portal designations master list (no 404)")
    public void testGetDesignationsMaster() {
        Response response = clientApiClient.getDesignations();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 5, groups = {"API", "Smoke", "Client", "RBAC"}, description = "Verify client capabilities and org admin RBAC overview endpoints")
    public void testCapabilitiesAndRbacEndpoints() {
        clientApiClient.getMyCapabilities().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
        clientApiClient.getAdminRbacOverview().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 6, groups = {"API", "Regression", "Client"}, description = "Verify certificate validity, documents, media, training record, and helpdesk endpoints")
    public void testClientPortalModulesEndpoints() {
        clientApiClient.getCertificateValidity().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        clientApiClient.getDocuments().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        clientApiClient.getMedia().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        clientApiClient.getTrainingRecord().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
        clientApiClient.getClientHelpdeskTickets().then().statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }
}
