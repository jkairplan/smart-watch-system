package com.smartwatch.controller;

import com.smartwatch.entity.CollectTask;
import com.smartwatch.repository.CollectTaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/tasks")
public class CollectTaskController {
    private final CollectTaskRepository repo;
    public CollectTaskController(CollectTaskRepository repo) { this.repo = repo; }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) { return ResponseEntity.ok(repo.findAll()); }
    @GetMapping("/count") ResponseEntity<?> count() { return ResponseEntity.ok(java.util.Map.of("count", repo.count())); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping ResponseEntity<?> create(@RequestBody CollectTask t) { t.setCreatedAt(LocalDateTime.now()); t.setUpdatedAt(LocalDateTime.now()); repo.save(t); return ResponseEntity.ok(t); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody CollectTask t) {
        return repo.findById(id).map(item -> {
            if (t.getName() != null) item.setName(t.getName());
            if (t.getDataSourceId() != null) item.setDataSourceId(t.getDataSourceId());
            if (t.getCronExpr() != null) item.setCronExpr(t.getCronExpr());
            if (t.getMode() != null) item.setMode(t.getMode());
            if (t.getStatus() != null) item.setStatus(t.getStatus());
            if (t.getRetryTimes() != null) item.setRetryTimes(t.getRetryTimes());
            if (t.getConfig() != null) item.setConfig(t.getConfig());
            item.setUpdatedAt(LocalDateTime.now()); repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }
}
