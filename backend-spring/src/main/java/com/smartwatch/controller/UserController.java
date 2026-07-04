package com.smartwatch.controller;

import com.smartwatch.entity.User;
import com.smartwatch.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.smartwatch.entity.AuditLog;
import com.smartwatch.repository.AuditLogRepository;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogRepository auditLogRepo;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditLogRepository auditLogRepo) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogRepo = auditLogRepo;
    }

    @GetMapping
    public ResponseEntity<?> listUsers(@RequestParam(defaultValue = "0") int skip,
                                        @RequestParam(defaultValue = "100") int limit,
                                        @RequestParam(required = false) String search) {
        List<User> users = userRepository.findAll();
        if (search != null) {
            users = users.stream().filter(u -> u.getUsername().contains(search)).toList();
        }
        return ResponseEntity.ok(users);
    }

    @GetMapping("/count")
    public ResponseEntity<?> count() {
        return ResponseEntity.ok(java.util.Map.of("count", userRepository.count()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", "用户名已存在"));
        }
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        userRepository.save(user);
        AuditLog log = new AuditLog(); log.setUserId(user.getId()); log.setAction("create_user"); log.setTargetType("user"); log.setTargetId(user.getId()); auditLogRepo.save(log);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody User data) {
        return userRepository.findById(id).map(user -> {
            if (data.getUsername() != null) user.setUsername(data.getUsername());
            if (data.getIsActive() != null) user.setIsActive(data.getIsActive());
            if (data.getIsAdmin() != null) user.setIsAdmin(data.getIsAdmin());
            if (data.getRoleId() != null) user.setRoleId(data.getRoleId());
            if (data.getPasswordHash() != null && !data.getPasswordHash().isEmpty()) {
                user.setPasswordHash(passwordEncoder.encode(data.getPasswordHash()));
            }
            user.setUpdatedAt(java.time.LocalDateTime.now());
            userRepository.save(user);
            return ResponseEntity.ok(user);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        AuditLog log = new AuditLog(); log.setUserId(id); log.setAction("delete_user"); log.setTargetType("user"); log.setTargetId(id); auditLogRepo.save(log);
        return ResponseEntity.ok(java.util.Map.of("message", "deleted"));
    }
}
