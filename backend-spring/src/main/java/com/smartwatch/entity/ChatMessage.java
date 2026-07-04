package com.smartwatch.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long senderId;
    private Long receiverId;
    private Long groupId;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Column(length = 20)
    private String msgType = "text";
    @Column(length = 500)
    private String filePath;
    @Column(length = 20)
    private String sensitiveLevel = "normal";
    private Integer isBlocked = 0;
    private Integer isReviewed = 0;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getMsgType() { return msgType; }
    public void setMsgType(String msgType) { this.msgType = msgType; }
    public String getSensitiveLevel() { return sensitiveLevel; }
    public void setSensitiveLevel(String sensitiveLevel) { this.sensitiveLevel = sensitiveLevel; }
    public Integer getIsBlocked() { return isBlocked; }
    public void setIsBlocked(Integer isBlocked) { this.isBlocked = isBlocked; }
    public Integer getIsReviewed() { return isReviewed; }
    public void setIsReviewed(Integer isReviewed) { this.isReviewed = isReviewed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
