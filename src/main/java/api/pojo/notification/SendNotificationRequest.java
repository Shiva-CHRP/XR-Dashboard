package api.pojo.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendNotificationRequest {

    @JsonProperty("title")
    private String title;

    @JsonProperty("message")
    private String message;

    @JsonProperty("type")
    private Integer type;

    @JsonProperty("channels")
    private Integer channels;

    @JsonProperty("targetUsers")
    private List<String> targetUsers;

    @JsonProperty("targetRoles")
    private List<String> targetRoles;

    @JsonProperty("targetOrganizations")
    private List<String> targetOrganizations;

    @JsonProperty("isGlobal")
    private Boolean isGlobal;

    @JsonProperty("forRole")
    private String forRole;

    public SendNotificationRequest() {}

    public SendNotificationRequest(String title, String message, Integer type, Integer channels) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.channels = channels;
    }

    /** Backwards-compatible constructor matching legacy callers. */
    public SendNotificationRequest(String userId, String legacyType, String subject, String message) {
        this.title = subject;
        this.message = message;
        this.type = 1;
        this.channels = "EMAIL".equalsIgnoreCase(legacyType) ? 2 : 1;
        if (userId != null && !userId.isBlank()) {
            this.targetUsers = List.of(userId);
        }
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    public Integer getChannels() { return channels; }
    public void setChannels(Integer channels) { this.channels = channels; }
    public List<String> getTargetUsers() { return targetUsers; }
    public void setTargetUsers(List<String> targetUsers) { this.targetUsers = targetUsers; }
    public List<String> getTargetRoles() { return targetRoles; }
    public void setTargetRoles(List<String> targetRoles) { this.targetRoles = targetRoles; }
    public List<String> getTargetOrganizations() { return targetOrganizations; }
    public void setTargetOrganizations(List<String> targetOrganizations) { this.targetOrganizations = targetOrganizations; }
    public Boolean getIsGlobal() { return isGlobal; }
    public void setIsGlobal(Boolean isGlobal) { this.isGlobal = isGlobal; }
    public String getForRole() { return forRole; }
    public void setForRole(String forRole) { this.forRole = forRole; }
}
