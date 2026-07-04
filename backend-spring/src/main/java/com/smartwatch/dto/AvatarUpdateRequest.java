package com.smartwatch.dto;

public class AvatarUpdateRequest {
    private Long userId;
    private String avatarColor;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAvatarColor() { return avatarColor; }
    public void setAvatarColor(String avatarColor) { this.avatarColor = avatarColor; }
}
