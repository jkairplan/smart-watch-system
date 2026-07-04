package com.smartwatch.controller;

import com.smartwatch.dto.FriendRequestData;
import com.smartwatch.dto.FriendRespondData;
import com.smartwatch.entity.Friendship;
import com.smartwatch.entity.User;
import com.smartwatch.repository.FriendshipRepository;
import com.smartwatch.repository.UserRepository;
import com.corundumstudio.socketio.SocketIOServer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/friends")
public class FriendController {
    private final FriendshipRepository repo;
    private final UserRepository userRepo;
    private final SocketIOServer socketIOServer;
    public FriendController(FriendshipRepository repo, UserRepository userRepo, SocketIOServer socketIOServer) {
        this.repo = repo; this.userRepo = userRepo; this.socketIOServer = socketIOServer;
    }

    @PostMapping("/request")
    public ResponseEntity<?> sendRequest(@RequestBody FriendRequestData d) {
        if (d.getSenderId().equals(d.getReceiverId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "不能添加自己为好友"));
        }
        var existing = repo.findByUserIds(d.getSenderId(), d.getReceiverId());
        if (existing.isPresent()) {
            Friendship f = existing.get();
            if ("accepted".equals(f.getStatus())) return ResponseEntity.badRequest().body(Map.of("error", "已经是好友"));
            if ("pending".equals(f.getStatus())) return ResponseEntity.badRequest().body(Map.of("error", "已发送过好友请求"));
            if ("rejected".equals(f.getStatus())) {
                f.setStatus("pending");
                repo.save(f);
                return ResponseEntity.ok(Map.of("message", "好友请求已重新发送"));
            }
        }
        Friendship f = new Friendship(); f.setUserId(d.getSenderId()); f.setFriendId(d.getReceiverId()); f.setStatus("pending");
        repo.save(f);
        String senderName = userRepo.findById(d.getSenderId()).map(User::getUsername).orElse("某用户");
        Map<String, Object> event = new HashMap<>();
        event.put("requestId", f.getId());
        event.put("senderId", d.getSenderId());
        event.put("senderName", senderName);
        socketIOServer.getRoomOperations("user_" + d.getReceiverId()).sendEvent("friend_request", event);
        return ResponseEntity.ok(Map.of("message", "好友请求已发送", "id", f.getId()));
    }

    @PostMapping("/respond")
    public ResponseEntity<?> respond(@RequestBody FriendRespondData d) {
        var opt = repo.findById(d.getRequestId());
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "请求不存在"));
        Friendship f = opt.get();
        if ("accept".equals(d.getAction())) f.setStatus("accepted");
        else if ("reject".equals(d.getAction())) f.setStatus("rejected");
        else return ResponseEntity.badRequest().body(Map.of("error", "无效操作"));
        repo.save(f);
        return ResponseEntity.ok(Map.of("message", "已" + ("accept".equals(d.getAction()) ? "接受" : "拒绝") + "好友请求"));
    }

    @GetMapping("/list")
    public ResponseEntity<?> listFriends(@RequestParam Long userId) {
        var accepted = repo.findByUserIdOrFriendIdAndStatus(userId, userId, "accepted");
        Set<Long> ids = new HashSet<>();
        for (Friendship f : accepted) {
            ids.add(f.getUserId().equals(userId) ? f.getFriendId() : f.getUserId());
        }
        if (ids.isEmpty()) return ResponseEntity.ok(Collections.emptyList());
        List<User> users = userRepo.findAllById(ids);
        List<Map<String, Object>> result = users.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId()); m.put("name", u.getUsername()); m.put("avatarColor", u.getAvatarColor());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/requests")
    public ResponseEntity<?> listRequests(@RequestParam Long userId) {
        List<Friendship> pending = repo.findByFriendIdAndStatus(userId, "pending");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Friendship f : pending) {
            var u = userRepo.findById(f.getUserId());
            result.add(Map.of("id", f.getId(), "senderId", f.getUserId(), "senderName", u.map(User::getUsername).orElse("未知"), "createdAt", f.getCreatedAt().toString()));
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping
    public ResponseEntity<?> remove(@RequestParam Long userId, @RequestParam Long friendId) {
        var opt = repo.findByUserIds(userId, friendId);
        opt.ifPresent(repo::delete);

        String removerName = userRepo.findById(userId).map(User::getUsername).orElse("某用户");
        Map<String, Object> event = new HashMap<>();
        event.put("removedBy", userId);
        event.put("removerName", removerName);
        socketIOServer.getRoomOperations("user_" + friendId).sendEvent("friend_deleted", event);

        return ResponseEntity.ok(Map.of("message", "已删除好友", "removerName", removerName));
    }
}
