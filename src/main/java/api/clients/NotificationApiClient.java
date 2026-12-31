package api.clients;

import api.config.ApiConfig;
import api.config.ApiEndpoints;
import api.pojo.notification.SendNotificationRequest;
import api.spec.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class NotificationApiClient {

    private final String baseUrl;

    public NotificationApiClient() {
        this.baseUrl = ApiConfig.getNotificationUrl();
    }

    public Response sendNotification(SendNotificationRequest request) {
        return given(RequestSpecFactory.adminKeySpec())
                .baseUri(baseUrl)
                .body(request)
            .when()
                .post(ApiEndpoints.NOTIFICATIONS_INTERNAL_SEND);
    }

    public Response sendNotificationAsAdmin(SendNotificationRequest request) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .body(request)
            .when()
                .post(ApiEndpoints.NOTIFICATIONS_SEND);
    }

    public Response getNotificationHistory(int page, int pageSize) {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
                .queryParam("page", page)
                .queryParam("pageSize", pageSize)
            .when()
                .get(ApiEndpoints.NOTIFICATIONS_HISTORY);
    }

    /** Backwards-compatible overload: backend scopes notifications by JWT claims. */
    public Response getNotificationHistory(String ignoredUserId) {
        return getNotificationHistory(1, 10);
    }

    public Response getServiceNotices() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SERVICE_NOTICES);
    }

    public Response getServiceNoticeTemplates() {
        return given(RequestSpecFactory.authenticatedSpec())
                .baseUri(baseUrl)
            .when()
                .get(ApiEndpoints.SERVICE_NOTICE_TEMPLATES);
    }
}
