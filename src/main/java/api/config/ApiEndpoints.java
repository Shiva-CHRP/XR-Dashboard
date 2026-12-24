package api.config;

/**
 * ApiEndpoints - Centralized route constants for all VEMS Microservices.
 */
public final class ApiEndpoints {

    private ApiEndpoints() {}

    // Gateway & Health
    public static final String GATEWAY_HEALTH = "/health";
    public static final String GATEWAY_MAINTENANCE_ENABLE = "/api/admin/maintenance/enable";
    public static final String GATEWAY_MAINTENANCE_DISABLE = "/api/admin/maintenance/disable";

    // Identity Service (:5001)
    public static final String AUTH_LOGIN = "/api/auth/login";
    public static final String AUTH_REFRESH = "/api/auth/refresh";
    public static final String AUTH_ME = "/api/auth/me";
    public static final String AUTH_LOGOUT = "/api/auth/logout";

    // User Service (:5002)
    public static final String USERS = "/api/users";
    public static final String USERS_ID = "/api/users/{id}";
    public static final String USERS_AVATAR = "/api/users/{id}/avatar";
    public static final String DEVELOPERS = "/api/developers";
    public static final String DEVELOPERS_ID = "/api/developers/{id}";
    public static final String ORGANIZATIONS = "/api/organizations";
    public static final String ORGANIZATIONS_ID = "/api/organizations/{id}";
    public static final String ORG_APPLICATIONS = "/api/organization-applications";
    public static final String ASSESSMENTS = "/api/assessments";
    public static final String QUESTION_BANK = "/api/question-bank";

    // User Service (:5002) - Stage 4 / Staging 3 Governance & Privacy
    public static final String SA_INTEGRATIONS_OVERVIEW = "/api/super-admin/integrations/overview";
    public static final String SA_DATA_RETENTION = "/api/super-admin/data-retention";
    public static final String SA_PRODUCT_TEMPLATES = "/api/super-admin/product/templates";
    public static final String SA_ORG_RBAC_OVERVIEW = "/api/super-admin/organizations/{orgId}/rbac/overview";
    public static final String USERS_ME_PRIVACY = "/api/users/me/privacy";
    public static final String DEVICES_AUDIT_LOGS = "/api/v1/devices/audit-logs";

    // License Service (:5003)
    public static final String LICENSES = "/api/licenses";
    public static final String LICENSES_ID = "/api/licenses/{id}";
    public static final String LICENSES_REVOKE = "/api/licenses/{id}/revoke";
    public static final String TOKENS = "/api/tokens";

    // Client Service (:5004)
    public static final String CLIENTS = "/api/clients";
    public static final String CLIENTS_ID = "/api/clients/{id}";
    public static final String CLIENT_DEPARTMENTS = "/api/departments";
    public static final String CLIENT_DESIGNATIONS = "/api/designations";
    public static final String CLIENT_DIVISIONS = "/api/divisions";
    public static final String CLIENT_PLANTS = "/api/plants";
    public static final String CLIENT_AREAS = "/api/areas";
    public static final String CLIENT_CATEGORIES = "/api/categories";
    public static final String CLIENT_PARTNERS = "/api/partners";
    public static final String CLIENT_SETUPS = "/api/setups";
    public static final String CLIENT_TICKETS = "/api/client-tickets";
    public static final String CLIENT_TICKETS_V2 = "/api/client/tickets";
    public static final String CLIENT_ME_CAPABILITIES = "/api/client/me/capabilities";
    public static final String CLIENT_ADMIN_RBAC_OVERVIEW = "/api/client/admin/rbac/overview";
    public static final String CLIENT_ADMIN_CERT_VALIDITY = "/api/client/admin/certificate-validity";
    public static final String CLIENT_ADMIN_DOCUMENTS = "/api/client/admin/documents";
    public static final String CLIENT_MEDIA = "/api/client/media";
    public static final String CLIENT_ADMIN_TRAINING_RECORD = "/api/client/admin/training-record";

    // Learning Service (:5005)
    public static final String LEARNING_CATALOG = "/api/learning/catalog";
    public static final String LEARNING_PACKAGES = "/api/learning/packages";
    public static final String LEARNING_LRS_INFO = "/api/learning/lrs/info";
    public static final String LEARNING_LRS_STATEMENTS = "/api/learning/lrs/statements";

    // Notification Service (:5006)
    public static final String NOTIFICATIONS_SEND = "/api/notifications/send";
    public static final String NOTIFICATIONS_HISTORY = "/api/notifications";
    public static final String SERVICE_NOTICES = "/api/service-notices";
    public static final String SERVICE_NOTICE_TEMPLATES = "/api/service-notice-templates";

    // CloudSync Service (:5007)
    public static final String CLOUDSYNC_TRIGGER = "/api/sync/trigger";
    public static final String CLOUDSYNC_STATUS = "/api/sync/status";

    // Offline Service (:5008)
    public static final String OFFLINE_SYNC_TRIGGER = "/api/sync/trigger";
    public static final String OFFLINE_DEVICE_REGISTER = "/api/device-registration";
    public static final String OFFLINE_DEVICE_STATUS = "/api/device-gate/status";
    public static final String OFFLINE_DEVLAB_UNLOCK = "/api/dev-lab/auth/unlock";
    public static final String OFFLINE_DEVLAB_MODULES = "/api/dev-lab/modules";
    public static final String OFFLINE_TRAINING_EXE_MODULES = "/api/training/exe/modules";
    public static final String OFFLINE_TRAINING_APK_MODULES = "/api/training/apk/modules";
    public static final String OFFLINE_DEVICE_RECOVERY_KEYS = "/api/sync/device/recovery-keys";
}
