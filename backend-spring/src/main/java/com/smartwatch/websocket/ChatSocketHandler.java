package com.smartwatch.websocket;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.corundumstudio.socketio.listener.DisconnectListener;
import com.corundumstudio.socketio.listener.DataListener;
import com.smartwatch.controller.SentimentController;
import com.smartwatch.entity.ChatMessage;
import com.smartwatch.entity.User;
import com.smartwatch.entity.Friendship;
import com.smartwatch.repository.ChatMessageRepository;
import com.smartwatch.repository.FriendshipRepository;
import com.smartwatch.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatSocketHandler {
    private final SocketIOServer server;
    private final ChatMessageRepository msgRepo;
    private final UserRepository userRepo;
    private final FriendshipRepository friendshipRepo;
    private final ConcurrentHashMap<String, Long> userSessions = new ConcurrentHashMap<>();

    public ChatSocketHandler(SocketIOServer server, ChatMessageRepository msgRepo, UserRepository userRepo,
                              FriendshipRepository friendshipRepo) {
        this.server = server; this.msgRepo = msgRepo; this.userRepo = userRepo; this.friendshipRepo = friendshipRepo;
    }

    @PostConstruct
    public void start() {
        server.addConnectListener(client -> {
            String userId = client.getHandshakeData().getSingleUrlParam("userId");
            if (userId != null) {
                userSessions.put(client.getSessionId().toString(), Long.parseLong(userId));
                System.out.println("Socket.IO connected: user " + userId);
            }
        });

        server.addDisconnectListener(client -> {
            userSessions.remove(client.getSessionId().toString());
            System.out.println("Socket.IO disconnected");
        });

        server.addEventListener("chat_message", Map.class, (client, data, ackSender) -> {
            try {
                Long senderId = data.get("senderId") != null ? ((Number) data.get("senderId")).longValue() : null;
                Long receiverId = data.get("receiverId") != null ? ((Number) data.get("receiverId")).longValue() : null;
                Long groupId = data.get("groupId") != null ? ((Number) data.get("groupId")).longValue() : null;
                String content = (String) data.get("content");
                String msgType = (String) data.getOrDefault("msgType", "text");
                String filePath = (String) data.get("filePath");

                if (senderId == null || content == null) return;

                // 私聊检查：不是好友则拦截
                if (receiverId != null) {
                    var fs = friendshipRepo.findByUserIds(senderId, receiverId);
                    if (fs.isEmpty() || !"accepted".equals(fs.get().getStatus())) {
                        client.sendEvent("new_message", java.util.Map.of("type", "error", "content", "你们不是好友，无法发送消息"));
                        return;
                    }
                }

                // Detect sensitive level
                String sensitiveLevel = SentimentController.detectSensitiveLevel(content);
                int isBlocked = "high".equals(sensitiveLevel) ? 1 : 0;

                // Save message
                ChatMessage msg = new ChatMessage();
                msg.setSenderId(senderId); msg.setReceiverId(receiverId); msg.setGroupId(groupId);
                msg.setContent(content); msg.setMsgType(msgType);
                msg.setFilePath(filePath);
                msg.setSensitiveLevel(sensitiveLevel); msg.setIsBlocked(isBlocked);
                msg.setCreatedAt(LocalDateTime.now());
                msgRepo.save(msg);

                // Get sender info
                String senderName = "用户" + senderId;
                String avatarColor = null;
                var userOpt = userRepo.findById(senderId);
                if (userOpt.isPresent()) {
                    senderName = userOpt.get().getUsername();
                    avatarColor = userOpt.get().getAvatarColor();
                }

                java.util.HashMap<String, Object> payload = new java.util.HashMap<>();
                payload.put("type", "message");
                payload.put("senderId", senderId);
                payload.put("senderName", senderName);
                payload.put("senderAvatarColor", avatarColor != null ? avatarColor : "");
                payload.put("content", content);
                payload.put("msgType", msgType);
                payload.put("receiverId", receiverId);
                payload.put("groupId", groupId);
                payload.put("timestamp", LocalDateTime.now().toString());
                payload.put("isBlocked", isBlocked);
                payload.put("sensitiveLevel", sensitiveLevel);
                payload.put("filePath", filePath != null ? filePath : "");

                // Broadcast to group or send to specific user
                if (groupId != null) {
                    server.getRoomOperations("group_" + groupId).sendEvent("new_message", payload);
                    // 回显给发送者
                    client.sendEvent("new_message", payload);
                } else if (receiverId != null) {
                    // Send to receiver
                    server.getRoomOperations("user_" + receiverId).sendEvent("new_message", payload);
                    // Also send back to sender for confirmation
                    client.sendEvent("new_message", payload);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        server.addEventListener("join_room", Map.class, (client, data, ack) -> {
            Object roomId = data.get("roomId");
            if (roomId != null) {
                client.joinRoom(roomId.toString());
                System.out.println("Joined room: " + roomId);
            }
        });

        server.addEventListener("leave_room", Map.class, (client, data, ack) -> {
            Object roomId = data.get("roomId");
            if (roomId != null) {
                client.leaveRoom(roomId.toString());
            }
        });

        server.start();
        System.out.println("Socket.IO server started on port 9090");
    }

    @PreDestroy
    public void stop() {
        server.stop();
    }
}
