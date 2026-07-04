package com.smartwatch.controller;

import com.smartwatch.entity.AuditLog;
import com.smartwatch.repository.AuditLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit_logs")
public class AuditLogController {
    private final AuditLogRepository repo;
    public AuditLogController(AuditLogRepository repo) { this.repo = repo; }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) { return ResponseEntity.ok(repo.findAll()); }
    @GetMapping("/count") ResponseEntity<?> count() { return ResponseEntity.ok(java.util.Map.of("count", repo.count())); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping ResponseEntity<?> create(@RequestBody AuditLog a) { a.setCreatedAt(LocalDateTime.now()); repo.save(a); return ResponseEntity.ok(a); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody AuditLog a) {
        return repo.findById(id).map(item -> {
            if (a.getAction() != null) item.setAction(a.getAction());
            if (a.getDetail() != null) item.setDetail(a.getDetail());
            repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }
}
