package api.pojo.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {

    @JsonProperty("token")
    private String token;

    @JsonProperty("refreshToken")
    private String refreshToken;

    @JsonProperty("expiresIn")
    private Long expiresIn;

    @JsonProperty("tokenExpiry")
    private String tokenExpiry;

    @JsonProperty("tokenDelivery")
    private String tokenDelivery;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("email")
    private String email;

    @JsonProperty("fullName")
    private String fullName;

    @JsonProperty("avatarUrl")
    private String avatarUrl;

    @JsonProperty("organizationId")
    private String organizationId;

    @JsonProperty("firstLoginCompleted")
    private Boolean firstLoginCompleted;

    @JsonProperty("requiresMfa")
    private Boolean requiresMfa;

    @JsonProperty("mfaRequired")
    private Boolean mfaRequired;

    @JsonProperty("mfaChallengeToken")
    private String mfaChallengeToken;

    @JsonProperty("stepTokenDelivery")
    private String stepTokenDelivery;

    @JsonProperty("hasMfaConfigured")
    private Boolean hasMfaConfigured;

    @JsonProperty("requiresSessionSelection")
    private Boolean requiresSessionSelection;

    @JsonProperty("sessionSelectionToken")
    private String sessionSelectionToken;

    @JsonProperty("activeSessions")
    private List<Map<String, Object>> activeSessions;

    @JsonProperty("role")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> role;

    public LoginResponse() {}

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getRole() {
        return role;
    }

    public void setRole(List<String> role) {
        this.role = role;
    }

    public String getTokenExpiry() { return tokenExpiry; }
    public void setTokenExpiry(String tokenExpiry) { this.tokenExpiry = tokenExpiry; }
    public String getTokenDelivery() { return tokenDelivery; }
    public void setTokenDelivery(String tokenDelivery) { this.tokenDelivery = tokenDelivery; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getOrganizationId() { return organizationId; }
    public void setOrganizationId(String organizationId) { this.organizationId = organizationId; }
    public Boolean getFirstLoginCompleted() { return firstLoginCompleted; }
    public void setFirstLoginCompleted(Boolean firstLoginCompleted) { this.firstLoginCompleted = firstLoginCompleted; }
    public Boolean getRequiresMfa() { return requiresMfa; }
    public void setRequiresMfa(Boolean requiresMfa) { this.requiresMfa = requiresMfa; }
    public Boolean getMfaRequired() { return mfaRequired; }
    public void setMfaRequired(Boolean mfaRequired) { this.mfaRequired = mfaRequired; }
    public String getMfaChallengeToken() { return mfaChallengeToken; }
    public void setMfaChallengeToken(String mfaChallengeToken) { this.mfaChallengeToken = mfaChallengeToken; }
    public String getStepTokenDelivery() { return stepTokenDelivery; }
    public void setStepTokenDelivery(String stepTokenDelivery) { this.stepTokenDelivery = stepTokenDelivery; }
    public Boolean getHasMfaConfigured() { return hasMfaConfigured; }
    public void setHasMfaConfigured(Boolean hasMfaConfigured) { this.hasMfaConfigured = hasMfaConfigured; }
    public Boolean getRequiresSessionSelection() { return requiresSessionSelection; }
    public void setRequiresSessionSelection(Boolean requiresSessionSelection) { this.requiresSessionSelection = requiresSessionSelection; }
    public String getSessionSelectionToken() { return sessionSelectionToken; }
    public void setSessionSelectionToken(String sessionSelectionToken) { this.sessionSelectionToken = sessionSelectionToken; }
    public List<Map<String, Object>> getActiveSessions() { return activeSessions; }
    public void setActiveSessions(List<Map<String, Object>> activeSessions) { this.activeSessions = activeSessions; }
}
