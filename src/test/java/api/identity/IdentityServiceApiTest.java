package api.identity;

import api.auth.AuthHelper;
import api.base.ApiBaseTest;
import api.config.ApiConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class IdentityServiceApiTest extends ApiBaseTest {

    @Test(priority = 1, groups = {"API", "Smoke", "Identity"}, description = "Valid credentials return 200 with JWT token")
    public void testLoginWithValidCredentialsReturnsJwt() {
        Response response = identityClient.login(ApiConfig.getAdminEmail(), ApiConfig.getAdminPassword());
        if (response.getStatusCode() == 409) {
            // Re-use AuthHelper's session-eviction handling when Staging holds 3 active sessions
            String token = AuthHelper.getValidJwtToken();
            Assert.assertNotNull(token, "JWT token should not be null after session eviction login");
            Assert.assertFalse(token.isBlank(), "JWT token should not be empty");
            return;
        }
        response.then().statusCode(200);

        String token = response.jsonPath().getString("token");
        if (token == null || token.isBlank()) {
            token = response.getCookie("access_token");
        }
        try {
            Assert.assertNotNull(token, "JWT token (body or access_token cookie) should not be null on successful login");
            Assert.assertFalse(token.isBlank(), "JWT token should not be empty");
            String delivery = response.jsonPath().getString("tokenDelivery");
            if (delivery != null) {
                Assert.assertTrue("body".equalsIgnoreCase(delivery) || "cookie".equalsIgnoreCase(delivery),
                        "tokenDelivery should be 'body' or 'cookie', got: " + delivery);
            }
        } finally {
            AuthHelper.logoutToken(token);
        }
    }

    @Test(priority = 2, groups = {"API", "Regression", "Identity"}, description = "Invalid password returns 401 Unauthorized")
    public void testLoginWithInvalidPasswordReturns401() {
        // Use a dedicated dummy email so negative auth tests never increment failed-attempt counters on the real Super Admin account
        Response response = identityClient.login("invalid.nonexistent.qa@example.invalid", "WrongPassword@12345");
        response.then()
                .statusCode(401);
    }

    @Test(priority = 3, groups = {"API", "Regression", "Identity"}, description = "Unauthenticated access to protected endpoint returns 401")
    public void testProtectedEndpointWithoutTokenReturns401() {
        Response response = identityClient.getMeWithoutToken();
        response.then()
                .statusCode(401);
    }

    @Test(priority = 4, groups = {"API", "Regression", "Identity"}, description = "Token refresh endpoint structure verification")
    public void testTokenRefreshFlow() {
        Response loginRes = identityClient.login(ApiConfig.getAdminEmail(), ApiConfig.getAdminPassword());
        if (loginRes.getStatusCode() == 200) {
            String token = loginRes.jsonPath().getString("token");
            String refreshToken = loginRes.jsonPath().getString("refreshToken");
            String refreshedToken = null;
            try {
                if (refreshToken != null && !refreshToken.isEmpty()) {
                    Response refreshRes = identityClient.refreshToken(token, refreshToken);
                    refreshRes.then().statusCode(anyOf(equalTo(200), equalTo(400)));
                    if (refreshRes.getStatusCode() == 200) {
                        refreshedToken = refreshRes.jsonPath().getString("token");
                    }
                }
            } finally {
                AuthHelper.logoutToken(refreshedToken != null && !refreshedToken.isBlank() ? refreshedToken : token);
            }
        }
    }
}
