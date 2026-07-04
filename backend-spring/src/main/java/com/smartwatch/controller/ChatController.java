package com.smartwatch.controller;

import com.smartwatch.entity.ChatMessage;
import com.smartwatch.entity.Friendship;
import com.smartwatch.entity.GroupMember;
import com.smartwatch.entity.ReadRecord;
import com.smartwatch.entity.User;
import com.smartwatch.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatMessageRepository msgRepo;
    private final ReadRecordRepository readRecordRepo;
    private final FriendshipRepository friendshipRepo;
    private final GroupMemberRepository memberRepo;
    private final UserRepository userRepo;

    public ChatController(ChatMessageRepository msgRepo, ReadRecordRepository readRecordRepo,
                          FriendshipRepository friendshipRepo, GroupMemberRepository memberRepo, UserRepository userRepo) {
        this.msgRepo = msgRepo;
        this.readRecordRepo = readRecordRepo;
        this.friendshipRepo = friendshipRepo;
        this.memberRepo = memberRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/messages")
    public ResponseEntity<?> getMessages(@RequestParam(required = false) Long groupId,
                                          @RequestParam(required = false) Long userId1,
                                          @RequestParam(required = false) Long userId2,
                                          @RequestParam(defaultValue = "100") int limit) {
        List<ChatMessage> list;
        if (groupId != null) {
            list = msgRepo.findByGroupIdOrderByCreatedAtAsc(groupId);
        } else if (userId1 != null && userId2 != null) {
            list = msgRepo.findConversationMessages(userId1, userId2);
        } else {
            list = msgRepo.findTop200ByOrderByCreatedAtDesc();
        }
        java.util.Set<Long> sids = list.stream().map(ChatMessage::getSenderId).collect(java.util.stream.Collectors.toSet());
        java.util.List<User> ulist = new java.util.ArrayList<>();
        userRepo.findAllById(sids).forEach(ulist::add);
        java.util.Map<Long, String> names = ulist.stream()
            .collect(java.util.stream.Collectors.toMap(User::getId, User::getUsername));
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (ChatMessage m : list) {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", m.getId()); map.put("senderId", m.getSenderId());
            map.put("senderName", names.getOrDefault(m.getSenderId(), ""));
            map.put("groupId", m.getGroupId()); map.put("receiverId", m.getReceiverId());
            map.put("content", m.getContent()); map.put("msgType", m.getMsgType());
            map.put("filePath", m.getFilePath() != null ? m.getFilePath() : "");
            map.put("sensitiveLevel", m.getSensitiveLevel()); map.put("isBlocked", m.getIsBlocked());
            map.put("isReviewed", m.getIsReviewed());
            map.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : "");
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/messages/{id}")
    public ResponseEntity<?> deleteMessage(@PathVariable Long id) {
        msgRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "deleted"));
    }

    @GetMapping("/unread-counts")
    public ResponseEntity<?> getUnreadCounts(@RequestParam Long userId) {
        Map<String, Long> result = new HashMap<>();
        List<ReadRecord> records = readRecordRepo.findByUserId(userId);

        // 好友未读数：对方发给我且我未读的
        List<Friendship> friendships = friendshipRepo.findByUserIdOrFriendIdAndStatus(userId, userId, "accepted");
        Set<Long> friendIds = new HashSet<>();
        for (Friendship f : friendships) {
            friendIds.add(f.getUserId().equals(userId) ? f.getFriendId() : f.getUserId());
        }
        for (Long fid : friendIds) {
            LocalDateTime lastRead = records.stream()
                .filter(r -> "friend".equals(r.getChatType()) && r.getChatId().equals(fid))
                .map(ReadRecord::getLastReadAt).findFirst().orElse(LocalDateTime.of(2020, 1, 1, 0, 0));
            long cnt = msgRepo.countBySenderIdAndReceiverIdAndCreatedAtAfter(fid, userId, lastRead);
            if (cnt > 0) result.put("friend_" + fid, Math.min(cnt, 99));
        }

        // 群未读数：群里别人发且我未读的
        List<GroupMember> members = memberRepo.findByUserIdAndStatus(userId, "accepted");
        for (GroupMember m : members) {
            LocalDateTime lastRead = records.stream()
                .filter(r -> "group".equals(r.getChatType()) && r.getChatId().equals(m.getGroupId()))
                .map(ReadRecord::getLastReadAt).findFirst().orElse(LocalDateTime.of(2020, 1, 1, 0, 0));
            long cnt = msgRepo.countByGroupIdAndSenderIdNotAndCreatedAtAfter(m.getGroupId(), userId, lastRead);
            if (cnt > 0) result.put("group_" + m.getGroupId(), Math.min(cnt, 99));
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/recent-conversations")
    public ResponseEntity<?> getRecentConversations(@RequestParam Long userId) {
        List<Map<String, Object>> items = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        // 好友私聊
        List<Friendship> friendships = friendshipRepo.findByUserIdOrFriendIdAndStatus(userId, userId, "accepted");
        for (Friendship f : friendships) {
            Long friendId = f.getUserId().equals(userId) ? f.getFriendId() : f.getUserId();
            if (seen.contains(friendId)) continue;
            seen.add(friendId);
            List<ChatMessage> msgs = msgRepo.findLatestPrivate(userId, friendId, PageRequest.of(0, 1));
            if (!msgs.isEmpty()) {
                ChatMessage m = msgs.get(0);
                items.add(Map.of("type", "friend", "id", friendId, "content", m.getContent(), "time", m.getCreatedAt().toString()));
            }
        }

        // 群聊
        List<GroupMember> members = memberRepo.findByUserIdAndStatus(userId, "accepted");
        for (GroupMember gm : members) {
            List<ChatMessage> msgs = msgRepo.findLatestByGroup(gm.getGroupId(), PageRequest.of(0, 1));
            if (!msgs.isEmpty()) {
                ChatMessage m = msgs.get(0);
                items.add(Map.of("type", "group", "id", gm.getGroupId(), "content", m.getContent(), "time", m.getCreatedAt().toString()));
            }
        }

        // 按时间倒序
        items.sort((a, b) -> ((String) b.get("time")).compareTo((String) a.get("time")));

        return ResponseEntity.ok(items);
    }

    @PostMapping("/mark-read")
    public ResponseEntity<?> markRead(@RequestBody Map<String, Object> body) {
        Long userId = ((Number) body.get("userId")).longValue();
        String chatType = (String) body.get("chatType");
        Long chatId = ((Number) body.get("chatId")).longValue();

        ReadRecord record = readRecordRepo.findByUserIdAndChatTypeAndChatId(userId, chatType, chatId)
                .orElse(new ReadRecord());
        record.setUserId(userId);
        record.setChatType(chatType);
        record.setChatId(chatId);
        record.setLastReadAt(LocalDateTime.now());
        readRecordRepo.save(record);

        return ResponseEntity.ok(Map.of("message", "ok"));
    }
}
