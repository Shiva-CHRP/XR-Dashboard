package api.pojo.license;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LicenseResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("licenceId")
    private String licenceId;

    @JsonProperty("licenceGuid")
    private String licenceGuid;

    @JsonProperty("licenseKey")
    private String licenseKey;

    @JsonProperty("key")
    private String key;

    @JsonProperty("organizationId")
    private String organizationId;

    @JsonProperty("organizationCode")
    private String organizationCode;

    @JsonProperty("clientId")
    private String clientId;

    @JsonProperty("productName")
    private String productName;

    @JsonProperty("status")
    private String status;

    @JsonProperty("maxUsers")
    private Integer maxUsers;

    @JsonProperty("maxDevices")
    private Integer maxDevices;

    @JsonProperty("tokenQuota")
    private Integer tokenQuota;

    @JsonProperty("startsAt")
    private String startsAt;

    @JsonProperty("expiresAt")
    private String expiresAt;

    @JsonProperty("expiryDate")
    private String expiryDate;

    @JsonProperty("licensePeriod")
    private String licensePeriod;

    @JsonProperty("revokedReason")
    private String revokedReason;

    @JsonProperty("isExpired")
    private Boolean isExpired;

    public LicenseResponse() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLicenseKey() {
        return licenseKey;
    }

    public void setLicenseKey(String licenseKey) {
        this.licenseKey = licenseKey;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getLicenceId() { return licenceId; }
    public void setLicenceId(String licenceId) { this.licenceId = licenceId; }
    public String getLicenceGuid() { return licenceGuid; }
    public void setLicenceGuid(String licenceGuid) { this.licenceGuid = licenceGuid; }
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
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
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
    public String getLicensePeriod() { return licensePeriod; }
    public void setLicensePeriod(String licensePeriod) { this.licensePeriod = licensePeriod; }
    public String getRevokedReason() { return revokedReason; }
    public void setRevokedReason(String revokedReason) { this.revokedReason = revokedReason; }
    public Boolean getIsExpired() { return isExpired; }
    public void setIsExpired(Boolean isExpired) { this.isExpired = isExpired; }
}
