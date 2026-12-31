package api.pojo.license;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateLicenseRequest {

    @JsonProperty("organizationId")
    private String organizationId;

    @JsonProperty("organizationCode")
    private String organizationCode;

    @JsonProperty("clientId")
    private String clientId;

    @JsonProperty("productName")
    private String productName;

    @JsonProperty("maxUsers")
    private Integer maxUsers;

    @JsonProperty("maxDevices")
    private Integer maxDevices;

    @JsonProperty("tokenQuota")
    private Integer tokenQuota;

    @JsonProperty("startsAt")
    private String startsAt;

    @JsonProperty("expiryDate")
    private String expiryDate;

    @JsonProperty("licensePeriod")
    private String licensePeriod;

    @JsonProperty("isTrial")
    private Boolean isTrial;

    @JsonProperty("graceDays")
    private Integer graceDays;

    @JsonProperty("generatedBy")
    private String generatedBy;

    public CreateLicenseRequest() {}

    public CreateLicenseRequest(String clientId, String productName, Integer maxUsers, String expiryDate) {
        this.clientId = clientId;
        this.productName = productName;
        this.maxUsers = maxUsers;
        this.expiryDate = expiryDate;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getMaxUsers() {
        return maxUsers;
    }

    public void setMaxUsers(Integer maxUsers) {
        this.maxUsers = maxUsers;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getOrganizationId() { return organizationId; }
    public void setOrganizationId(String organizationId) { this.organizationId = organizationId; }
    public String getOrganizationCode() { return organizationCode; }
    public void setOrganizationCode(String organizationCode) { this.organizationCode = organizationCode; }
    public Integer getMaxDevices() { return maxDevices; }
    public void setMaxDevices(Integer maxDevices) { this.maxDevices = maxDevices; }
    public Integer getTokenQuota() { return tokenQuota; }
    public void setTokenQuota(Integer tokenQuota) { this.tokenQuota = tokenQuota; }
    public String getStartsAt() { return startsAt; }
    public void setStartsAt(String startsAt) { this.startsAt = startsAt; }
    public String getLicensePeriod() { return licensePeriod; }
    public void setLicensePeriod(String licensePeriod) { this.licensePeriod = licensePeriod; }
    public Boolean getIsTrial() { return isTrial; }
    public void setIsTrial(Boolean isTrial) { this.isTrial = isTrial; }
    public Integer getGraceDays() { return graceDays; }
    public void setGraceDays(Integer graceDays) { this.graceDays = graceDays; }
    public String getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }
}
