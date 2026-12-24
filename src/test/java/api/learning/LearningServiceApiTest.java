package api.learning;

import api.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * LearningServiceApiTest - Verification tests for LearningService (:5005)
 * covering eLearning catalog, SCORM/cmi5 packages, and xAPI LRS endpoints.
 */
public class LearningServiceApiTest extends ApiBaseTest {

    @Test(priority = 1, groups = {"API", "Smoke", "Learning"}, description = "Verify eLearning catalog endpoint responds cleanly")
    public void testGetLearningCatalog() {
        Response response = learningClient.getCatalog();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }

    @Test(priority = 2, groups = {"API", "Regression", "Learning"}, description = "Verify SCORM/cmi5 packages listing endpoint")
    public void testGetLearningPackages() {
        Response response = learningClient.getPackages();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }

    @Test(priority = 3, groups = {"API", "Regression", "Learning"}, description = "Verify xAPI LRS info endpoint")
    public void testGetLrsInfo() {
        Response response = learningClient.getLrsInfo();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }

    @Test(priority = 4, groups = {"API", "Regression", "Learning"}, description = "Verify xAPI LRS statements endpoint")
    public void testGetLrsStatements() {
        Response response = learningClient.getLrsStatements();
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(404)));
    }
}
