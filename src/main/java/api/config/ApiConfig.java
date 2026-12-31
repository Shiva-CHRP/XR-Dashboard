package api.config;

import java.io.InputStream;
import java.util.Properties;

/**
 * ApiConfig - Centralized configuration reader for microservices test automation.
 * Supports priority resolution:
 * 1. System Properties (-Dapi.gateway.url=...)
 * 2. OS Environment Variables (API_GATEWAY_URL=...)
 * 3. api-test-config.properties
 * 4. Hardcoded staging server defaults
 */
public class ApiConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = ApiConfig.class.getClassLoader().getResourceAsStream("api/config/api-test-config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (Exception e) {
            System.err.println("Notice: Could not load api-test-config.properties from classpath, falling back to defaults.");
        }
    }

    public static String get(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        String envKey = key.replace('.', '_').toUpperCase();
        String envVar = System.getenv(envKey);
        if (envVar != null && !envVar.trim().isEmpty()) {
            return envVar.trim();
        }
        return props.getProperty(key, defaultValue);
    }

    public static String get(String key) {
        return get(key, "");
    }

    // Microservice Base URLs
    public static String getGatewayUrl() {
        return get("api.gateway.url", "http://13.127.17.90:5000");
    }

    public static String getIdentityUrl() {
        return get("api.identity.url", "http://13.127.17.90:5001");
    }

    public static String getUserUrl() {
        return get("api.user.url", "http://13.127.17.90:5002");
    }

    public static String getLicenseUrl() {
        return get("api.license.url", "http://13.127.17.90:5003");
    }

    public static String getClientUrl() {
        return get("api.client.url", "http://13.127.17.90:5004");
    }

    public static String getLearningUrl() {
        return get("api.learning.url", "http://13.127.17.90:5005");
    }

    public static String getNotificationUrl() {
        return get("api.notification.url", "http://13.127.17.90:5006");
    }

    public static String getCloudSyncUrl() {
        return get("api.cloudsync.url", "http://13.127.17.90:5007");
    }

    public static String getOfflineUrl() {
        return get("api.offline.url", "http://13.127.17.90:5008");
    }

    // Credentials & Keys (fall back to GlobalData.properties via ConfigReader when not overridden)
    public static String getAdminEmail() {
        String val = get("api.admin.email", "");
        if (!val.isBlank()) {
            return val;
        }
        try {
            String fromGlobal = superadmin.utils.ConfigReader.getUsername();
            if (fromGlobal != null && !fromGlobal.isBlank()) {
                return fromGlobal.trim();
            }
        } catch (Exception ignored) {}
        return "testadmin@vems.com";
    }

    public static String getAdminPassword() {
        String val = get("api.admin.password", "");
        if (!val.isBlank()) {
            return val;
        }
        try {
            String fromGlobal = superadmin.utils.ConfigReader.getPassword();
            if (fromGlobal != null && !fromGlobal.isBlank()) {
                return fromGlobal.trim();
            }
        } catch (Exception ignored) {}
        return "";
    }

    public static String getAdminKey() {
        return get("api.admin.key", "236879trsdxcvkuytreiu76543445wedghytr2212345tyuhgvcb");
    }

    public static String getAllowedOrigin() {
        return get("api.allowed.origin", "https://superadmin-ui-staging.xrdashboard.com");
    }

    // Multi-role Client Portal credential delegates (backed by GlobalData.properties via ConfigReader)
    public static String getClientOrgCode() {
        return superadmin.utils.ConfigReader.getClientOrgCode();
    }

    public static String getClientAdminEmail() {
        return superadmin.utils.ConfigReader.getClientUsername();
    }

    public static String getClientAdminPassword() {
        return superadmin.utils.ConfigReader.getClientPassword();
    }

    public static String getClientManagerEmail() {
        return superadmin.utils.ConfigReader.getClientManagerUsername();
    }

    public static String getClientManagerPassword() {
        return superadmin.utils.ConfigReader.getClientManagerPassword();
    }

    public static String getClientTrainerEmail() {
        return superadmin.utils.ConfigReader.getClientTrainerUsername();
    }

    public static String getClientTrainerPassword() {
        return superadmin.utils.ConfigReader.getClientTrainerPassword();
    }

    public static String getOrgSuperAdminEmail() {
        return superadmin.utils.ConfigReader.getOrgSuperAdminUsername();
    }

    public static String getOrgSuperAdminPassword() {
        return superadmin.utils.ConfigReader.getOrgSuperAdminPassword();
    }
}
