package com.smartwatch.dto;


public class LoginResponse {
    private String accessToken;
    private String tokenType = "bearer";
    private Long userId;
    private String username;
    private Boolean isAdmin;
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Boolean getIsAdmin() { return isAdmin; }
    public void setIsAdmin(Boolean isAdmin) { this.isAdmin = isAdmin; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

}