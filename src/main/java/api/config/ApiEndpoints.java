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

    // Identity Service
    public static final String AUTH_LOGIN = "/api/auth/login";
    public static final String AUTH_REFRESH = "/api/auth/refresh";
    public static final String AUTH_ME = "/api/auth/me";
    public static final String AUTH_ME_AVATAR = "/api/auth/me/avatar";
    public static final String AUTH_LOGOUT = "/api/auth/logout";
    public static final String AUTH_FORCE_LOGOUT_AND_LOGIN = "/api/auth/sessions/force-logout-and-login";
    public static final String AUTH_SESSIONS = "/api/auth/sessions";
    public static final String AUTH_MFA_SETUP = "/api/auth/mfa/setup";

    // User Service (Staging HTTPS)
    public static final String USERS = "/api/users";
    public static final String USERS_REGISTER_CLIENT_ADMIN = "/api/users/register-client-admin";
    public static final String USERS_ID = "/api/users/{id}";
    public static final String USERS_AVATAR = "/api/users/{id}/avatar";
    public static final String DEVELOPERS = "/api/developers";
    public static final String DEVELOPERS_ID = "/api/developers/{id}";
    public static final String ORGANIZATIONS = "/api/super-admin/organizations";
    public static final String ORGANIZATIONS_ID = "/api/super-admin/organizations/{id}";
    public static final String ORGANIZATIONS_KPI_CARDS = "/api/super-admin/organizations/kpi-cards";
    public static final String ORGANIZATIONS_FORM_TEMPLATES = "/api/super-admin/organizations/form-templates";
    public static final String ORG_APPLICATIONS = "/api/org-applications";
    public static final String SA_ORG_APPLICATIONS = "/api/super-admin/org-applications";
    public static final String ASSESSMENTS = "/api/super-admin/assessments";
    public static final String QUESTION_BANK = "/api/super-admin/question-bank";

    // User Service - Governance & Privacy
    public static final String SA_INTEGRATIONS_OVERVIEW = "/api/super-admin/integrations/overview";
    public static final String SA_DATA_RETENTION = "/api/super-admin/data-retention";
    public static final String SA_PRODUCT_TEMPLATES = "/api/super-admin/product/templates";
    public static final String SA_ORG_RBAC_OVERVIEW = "/api/super-admin/organizations/{orgId}/rbac/overview";
    public static final String SA_AUDIT_RECORD_EXPORT = "/api/super-admin/audit-logs/record-export";
    public static final String SA_RECOVERY = "/api/super-admin/recovery";
    public static final String USERS_ME_PRIVACY = "/api/users/me/privacy";
    public static final String DEVICES_AUDIT_LOGS = "/api/v1/devices/audit-logs";

    // License Service (Staging HTTPS)
    public static final String LICENSES = "/api/super-admin/internal/licence";
    public static final String LICENSES_GENERATE = "/api/super-admin/internal/licence/generate";
    public static final String LICENSES_ID = "/api/super-admin/internal/licence/{id}";
    public static final String LICENSES_BY_ORG = "/api/super-admin/internal/licence/organization/{orgId}";
    public static final String LICENSES_OVERVIEW_BY_ORG = "/api/super-admin/internal/licence/organization/{orgId}/overview";
    public static final String LICENSES_STATUS_BY_ORG = "/api/super-admin/internal/licence/organization/{orgId}/status";
    public static final String LICENSES_VALIDATE_BY_ORG = "/api/super-admin/internal/licence/validate-by-org/{orgId}";
    public static final String LICENSES_REVOKE = "/api/super-admin/internal/licence/{id}/revoke";
    public static final String TOKENS = "/api/super-admin/internal/tokens";
    public static final String TOKENS_BALANCE_BY_ORG = "/api/super-admin/internal/tokens/{orgId}/balance";
    public static final String INVOICES_BY_ORG = "/api/super-admin/invoices/organization/{orgId}";

    // Client Service (Staging HTTPS)
    public static final String CLIENT_AUTH_LOGIN = "/api/client/auth/login";
    public static final String CLIENT_EXPORTS_RECORD = "/api/client/exports/record";
    public static final String CLIENT_RECOVERY = "/api/client/recovery";
    public static final String CLIENT_PUBLIC_CERT_VERIFY = "/api/client/certificates/verify/{certificateId}";
    public static final String CLIENT_ORG_MICROSOFT_SSO = "/api/client/super-admin/organizations/{orgId}/microsoft-sso";
    public static final String CLIENTS = "/api/client/admin/employees";
    public static final String CLIENTS_ID = "/api/client/admin/employees/{id}";
    public static final String CLIENT_ADMIN_DASHBOARD_COUNTS = "/api/client/admin/dashboard/counts";
    public static final String CLIENT_DEPARTMENTS = "/api/client/admin/departments";
    public static final String CLIENT_DESIGNATIONS = "/api/client/admin/designations";
    public static final String CLIENT_DIVISIONS = "/api/client/admin/divisions";
    public static final String CLIENT_PLANTS = "/api/client/admin/plants";
    public static final String CLIENT_AREAS = "/api/client/admin/areas";
    public static final String CLIENT_CATEGORIES = "/api/client/admin/categories";
    public static final String CLIENT_PARTNERS = "/api/client/admin/partners";
    public static final String CLIENT_SETUPS = "/api/client/admin/setups";
    public static final String CLIENT_TICKETS = "/api/client/tickets";
    public static final String CLIENT_TICKETS_V2 = "/api/client/tickets";
    public static final String CLIENT_ME_CAPABILITIES = "/api/client/me/capabilities";
    public static final String CLIENT_ADMIN_RBAC_OVERVIEW = "/api/client/admin/rbac/overview";
    public static final String CLIENT_ADMIN_CERT_VALIDITY = "/api/client/admin/certificate-validity";
    public static final String CLIENT_ADMIN_DOCUMENTS = "/api/client/admin/documents";
    public static final String CLIENT_MEDIA = "/api/client/media/images";
    public static final String CLIENT_MEDIA_IMAGES = "/api/client/media/images";
    public static final String CLIENT_MEDIA_VIDEOS = "/api/client/media/videos";
    public static final String CLIENT_ADMIN_TRAINING_RECORD = "/api/client/admin/training-record";

    // Learning Service
    public static final String LEARNING_CATALOG = "/api/learning/catalog";
    public static final String LEARNING_PACKAGES = "/api/learning/packages";
    public static final String LEARNING_LRS_INFO = "/api/learning/lrs/info";
    public static final String LEARNING_LRS_STATEMENTS = "/api/learning/lrs/statements";

    // Notification Service
    public static final String NOTIFICATIONS_SEND = "/api/notifications/send";
    public static final String NOTIFICATIONS_INTERNAL_SEND = "/api/internal/notifications/send";
    public static final String NOTIFICATIONS_HISTORY = "/api/notifications";
    public static final String SERVICE_NOTICES = "/api/service-notices";
    public static final String SERVICE_NOTICE_TEMPLATES = "/api/service-notice-templates";

    // CloudSync Service (Staging HTTPS)
    public static final String CLOUDSYNC_OVERVIEW = "/api/admin/sync/overview";
    public static final String CLOUDSYNC_HEALTH = "/api/admin/sync/health";
    public static final String CLOUDSYNC_HEALTH_BY_ORG = "/api/admin/sync/health/{orgId}";
    public static final String CLOUDSYNC_RESYNC_BY_ORG = "/api/admin/sync/resync/{orgId}";
    public static final String CLOUDSYNC_NETWORK_STATUS = "/api/network/status";
    public static final String CLOUDSYNC_DEVICE_NAME = "/api/sync/mdm/devices/name";
    public static final String CLOUDSYNC_DEVICE_RECOVERY_KEYS = "/api/sync/device/recovery-keys/current";
    public static final String CLOUDSYNC_ADMIN_RECOVERY_KEYS_BY_ORG = "/api/admin/sync/organizations/{orgId}/device-recovery-keys";
    public static final String CLOUDSYNC_TRIGGER = CLOUDSYNC_RESYNC_BY_ORG;
    public static final String CLOUDSYNC_STATUS = CLOUDSYNC_HEALTH;

    // Offline Service (:5008 - pending public HTTPS URL)
    public static final String OFFLINE_SYNC_TRIGGER = "/api/sync/trigger";
    public static final String OFFLINE_DEVICE_REGISTER = "/api/device/register";
    public static final String OFFLINE_DEVICE_STATUS = "/api/device/status";
    public static final String OFFLINE_DEVLAB_UNLOCK = "/api/dev-lab/auth/unlock";
    public static final String OFFLINE_DEVLAB_MODULES = "/api/dev-lab/modules";
    public static final String OFFLINE_TRAINING_EXE_MODULES = "/api/training/exe/modules";
    public static final String OFFLINE_TRAINING_APK_MODULES = "/api/training/apk/modules";
    public static final String OFFLINE_DEVICE_RECOVERY_KEYS = CLOUDSYNC_DEVICE_RECOVERY_KEYS;
}
