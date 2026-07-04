package com.smartwatch.controller;

import com.smartwatch.dto.*;
import com.smartwatch.entity.User;
import com.smartwatch.repository.UserRepository;
import com.smartwatch.util.JwtUtil;
import com.smartwatch.entity.AuditLog;
import com.smartwatch.repository.AuditLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditLogRepository auditLogRepo;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuditLogRepository auditLogRepo) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.auditLogRepo = auditLogRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "用户名已被注册"));
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setIsActive(true);
        user.setIsAdmin(false);
        userRepository.save(user);
        AuditLog rLog = new AuditLog(); rLog.setUserId(user.getId()); rLog.setAction("register"); rLog.setTargetType("user"); rLog.setTargetId(user.getId()); auditLogRepo.save(rLog);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "注册成功", "userId", user.getId())));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        var userOpt = userRepository.findByUsername(req.getUsername());
        if (userOpt.isEmpty() || !passwordEncoder.matches(req.getPassword(), userOpt.get().getPasswordHash())) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "用户名或密码错误"));
        }
        User user = userOpt.get();
        if (!user.getIsActive()) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "账户已被禁用"));
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", user.getId().toString());
        claims.put("username", user.getUsername());
        claims.put("isAdmin", user.getIsAdmin());
        claims.put("role", user.getRoleId() != null ? user.getRoleId().toString() : "");
        String token = jwtUtil.createToken(claims);

        LoginResponse resp = new LoginResponse();
        resp.setAccessToken(token);
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setIsAdmin(user.getIsAdmin());
        AuditLog lLog = new AuditLog(); lLog.setUserId(user.getId()); lLog.setAction("login"); lLog.setTargetType("user"); lLog.setTargetId(user.getId()); auditLogRepo.save(lLog);
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }

    @GetMapping("/search-user")
    public ResponseEntity<?> searchUser(@RequestParam String username,
                                         @RequestParam(defaultValue = "0") Long excludeUserId) {
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(username);
        if (excludeUserId > 0) {
            users = users.stream().filter(u -> !u.getId().equals(excludeUserId)).toList();
        }
        List<Map<String, Object>> result = users.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId()); m.put("username", u.getUsername()); m.put("avatarColor", u.getAvatarColor());
            return m;
        }).toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/avatar")
    public ResponseEntity<?> updateAvatar(@RequestBody AvatarUpdateRequest req) {
        var userOpt = userRepository.findById(req.getUserId());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(ApiResponse.error(404, "用户不存在"));
        }
        User u = userOpt.get();
        u.setAvatarColor(req.getAvatarColor());
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("avatarColor", u.getAvatarColor())));
    }
}
