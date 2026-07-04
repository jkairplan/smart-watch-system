package com.smartwatch.controller;

import com.smartwatch.dto.GroupCreateRequest;
import com.smartwatch.entity.ChatGroup;
import com.smartwatch.entity.ChatMessage;
import com.smartwatch.entity.GroupMember;
import com.smartwatch.entity.User;
import com.smartwatch.repository.*;
import com.smartwatch.entity.AuditLog;
import com.smartwatch.repository.AuditLogRepository;
import com.corundumstudio.socketio.SocketIOServer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final ChatGroupRepository groupRepo;
    private final GroupMemberRepository memberRepo;
    private final UserRepository userRepo;
    private final ChatMessageRepository msgRepo;
    private final SocketIOServer socketIOServer;
    private final AuditLogRepository auditLogRepo;

    public GroupController(ChatGroupRepository groupRepo, GroupMemberRepository memberRepo,
                           UserRepository userRepo, ChatMessageRepository msgRepo,
                           AuditLogRepository auditLogRepo, SocketIOServer socketIOServer) {
        this.groupRepo = groupRepo; this.memberRepo = memberRepo; this.userRepo = userRepo; this.msgRepo = msgRepo; this.auditLogRepo = auditLogRepo; this.socketIOServer = socketIOServer;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody GroupCreateRequest d) {
        ChatGroup g = new ChatGroup(); g.setName(d.getName()); g.setCreatedBy(d.getCreatedBy());
        groupRepo.save(g);
        GroupMember owner = new GroupMember(); owner.setGroupId(g.getId()); owner.setUserId(d.getCreatedBy()); owner.setRole("owner"); memberRepo.save(owner);
    if (d.getMemberIds() != null) {
        for (Long mid : d.getMemberIds()) {
            if (!mid.equals(d.getCreatedBy())) {
                GroupMember gm = new GroupMember(); gm.setGroupId(g.getId()); gm.setUserId(mid); gm.setRole("member"); gm.setStatus("pending"); memberRepo.save(gm);
            }
        }
    }
        AuditLog cLog = new AuditLog(); cLog.setUserId(d.getCreatedBy()); cLog.setAction("create_group"); cLog.setTargetType("group"); cLog.setTargetId(g.getId()); auditLogRepo.save(cLog);
        // 通知被邀请成员
        String creatorName = userRepo.findById(d.getCreatedBy()).map(User::getUsername).orElse("某用户");
        Map<String, Object> invEvent = new HashMap<>();
        invEvent.put("groupId", g.getId()); invEvent.put("groupName", g.getName()); invEvent.put("inviterName", creatorName);
        if (d.getMemberIds() != null) {
            for (Long mid : d.getMemberIds()) {
                if (!mid.equals(d.getCreatedBy())) {
                    socketIOServer.getRoomOperations("user_" + mid).sendEvent("group_invitation", invEvent);
                }
            }
        }
        return ResponseEntity.ok(Map.of("message", "群聊已创建", "id", g.getId(), "name", g.getName()));
    }

    @GetMapping
    public ResponseEntity<?> listGroups(@RequestParam Long userId) {
        List<GroupMember> members = memberRepo.findByUserIdAndStatus(userId, "accepted");
        if (members.isEmpty()) return ResponseEntity.ok(Collections.emptyList());
        List<ChatGroup> groups = groupRepo.findAllById(members.stream().map(GroupMember::getGroupId).toList());
        List<Map<String, Object>> result = new ArrayList<>();
        for (ChatGroup g : groups) {
            int cnt = (int) memberRepo.findByGroupId(g.getId()).stream().filter(m -> "accepted".equals(m.getStatus())).count();
            Map<String, Object> m = new HashMap<>();
            m.put("id", g.getId()); m.put("name", g.getName()); m.put("avatar", g.getAvatar());
            m.put("memberCount", cnt); m.put("createdBy", g.getCreatedBy());
            m.put("isBanned", g.getIsBanned()); m.put("announcement", g.getAnnouncement());
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<?> members(@PathVariable Long groupId) {
        List<GroupMember> ms = memberRepo.findByGroupId(groupId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (GroupMember m : ms) {
            var u = userRepo.findById(m.getUserId());
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId()); map.put("userId", m.getUserId());
            map.put("name", u.map(User::getUsername).orElse("未知")); map.put("role", m.getRole());
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/list")
    public ResponseEntity<?> adminList() {
        List<ChatGroup> groups = groupRepo.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ChatGroup g : groups) {
            int cnt = (int) memberRepo.findByGroupId(g.getId()).stream().filter(m -> "accepted".equals(m.getStatus())).count();
            Map<String, Object> m = new HashMap<>();
            m.put("id", g.getId()); m.put("name", g.getName()); m.put("avatar", g.getAvatar());
            m.put("createdBy", g.getCreatedBy()); m.put("memberCount", cnt);
            m.put("isBanned", g.getIsBanned()); m.put("announcement", g.getAnnouncement());
            m.put("createdAt", g.getCreatedAt().toString());
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/admin/{groupId}")
    public ResponseEntity<?> disband(@PathVariable Long groupId) {
        var opt = groupRepo.findById(groupId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "群不存在"));
        memberRepo.findByGroupId(groupId).forEach(memberRepo::delete);
        groupRepo.deleteById(groupId);
        return ResponseEntity.ok(Map.of("message", "群已解散"));
    }

    @PutMapping("/admin/{groupId}/ban")
    public ResponseEntity<?> ban(@PathVariable Long groupId, @RequestParam int ban) {
        var opt = groupRepo.findById(groupId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "群不存在"));
        ChatGroup g = opt.get(); g.setIsBanned(ban); groupRepo.save(g);
        return ResponseEntity.ok(Map.of("message", "群状态已更新", "isBanned", ban));
    }

    @PostMapping("/admin/{groupId}/announcement")
    public ResponseEntity<?> announcement(@PathVariable Long groupId, @RequestParam String announcement) {
        var opt = groupRepo.findById(groupId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "群不存在"));
        ChatGroup g = opt.get(); g.setAnnouncement(announcement); groupRepo.save(g);
        ChatMessage sysMsg = new ChatMessage();
                sysMsg.setSenderId(0L); sysMsg.setGroupId(groupId);
                sysMsg.setContent("📢 群公告：" + announcement);
                ;
        msgRepo.save(sysMsg);
        return ResponseEntity.ok(Map.of("message", "公告已设置"));
    }

    @PostMapping("/{groupId}/dissolve")
    public ResponseEntity<?> dissolve(@PathVariable Long groupId, @RequestParam Long userId) {
        var opt = groupRepo.findById(groupId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "群不存在"));
        ChatGroup g = opt.get();
        if (!g.getCreatedBy().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("error", "只有群主才能解散群"));
        }
        // 保存系统消息
        ChatMessage sysMsg = new ChatMessage();
        sysMsg.setSenderId(0L); sysMsg.setGroupId(groupId);
        sysMsg.setContent("群「" + g.getName() + "」已被群主解散");
        sysMsg.setMsgType("system");
        sysMsg.setCreatedAt(LocalDateTime.now());
        msgRepo.save(sysMsg);

        // 广播解散事件给在线成员
        Map<String, Object> event = new HashMap<>();
        event.put("groupId", groupId);
        event.put("groupName", g.getName());
        List<GroupMember> allMembers = memberRepo.findByGroupId(groupId);
        for (GroupMember gm : allMembers) {
            socketIOServer.getRoomOperations("user_" + gm.getUserId()).sendEvent("group_dissolved", event);
        }

        memberRepo.findByGroupId(groupId).forEach(memberRepo::delete);
        groupRepo.deleteById(groupId);
        return ResponseEntity.ok(Map.of("message", "群已解散"));
    }

    @GetMapping("/invitations")
    public ResponseEntity<?> invitations(@RequestParam Long userId) {
        List<GroupMember> ms = memberRepo.findByUserIdAndStatus(userId, "pending");
        List<Map<String, Object>> result = new ArrayList<>();
        for (GroupMember m : ms) {
            var g = groupRepo.findById(m.getGroupId());
            result.add(Map.of("id", m.getId(), "groupId", m.getGroupId(), "groupName", g.map(ChatGroup::getName).orElse("未知群"), "invitedBy", m.getRole()));
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{groupId}/accept")
    public ResponseEntity<?> accept(@PathVariable Long groupId, @RequestParam Long userId) {
        var opt = memberRepo.findByGroupIdAndUserId(groupId, userId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "邀请不存在"));
        GroupMember m = opt.get(); m.setStatus("accepted"); memberRepo.save(m);
        return ResponseEntity.ok(Map.of("message", "已加入群聊"));
    }

    @PostMapping("/{groupId}/reject")
    public ResponseEntity<?> reject(@PathVariable Long groupId, @RequestParam Long userId) {
        var opt = memberRepo.findByGroupIdAndUserId(groupId, userId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "邀请不存在"));
        memberRepo.delete(opt.get());
        return ResponseEntity.ok(Map.of("message", "已拒绝邀请"));
    }

    @PostMapping("/{groupId}/join")
    public ResponseEntity<?> join(@PathVariable Long groupId, @RequestParam Long userId) {
        if (memberRepo.findByGroupIdAndUserId(groupId, userId).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "已是群成员"));
        }
        GroupMember jm = new GroupMember(); jm.setGroupId(groupId); jm.setUserId(userId); jm.setRole("member"); memberRepo.save(jm);
        return ResponseEntity.ok(Map.of("message", "已加入群聊"));
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<?> removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        memberRepo.findByGroupIdAndUserId(groupId, userId).ifPresent(memberRepo::delete);
        return ResponseEntity.ok(Map.of("message", "已移除成员"));
    }
}
