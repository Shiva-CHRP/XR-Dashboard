package api.pojo.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RefreshTokenResponse {

    @JsonProperty("token")
    private String token;

    @JsonProperty("tokenExpiry")
    private String tokenExpiry;

    @JsonProperty("tokenDelivery")
    private String tokenDelivery;

    public RefreshTokenResponse() {}

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenExpiry() { return tokenExpiry; }
    public void setTokenExpiry(String tokenExpiry) { this.tokenExpiry = tokenExpiry; }
    public String getTokenDelivery() { return tokenDelivery; }
    public void setTokenDelivery(String tokenDelivery) { this.tokenDelivery = tokenDelivery; }
}
