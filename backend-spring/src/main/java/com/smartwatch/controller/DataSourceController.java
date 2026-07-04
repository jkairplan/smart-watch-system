package com.smartwatch.controller;

import com.smartwatch.entity.DataSource;
import com.smartwatch.repository.DataSourceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/datasources")
public class DataSourceController {
    private final DataSourceRepository repo;
    public DataSourceController(DataSourceRepository repo) { this.repo = repo; }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) {
        return ResponseEntity.ok(repo.findAll());
    }
    @GetMapping("/count") ResponseEntity<?> count() { return ResponseEntity.ok(java.util.Map.of("count", repo.count())); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping ResponseEntity<?> create(@RequestBody DataSource d) { d.setCreatedAt(LocalDateTime.now()); d.setUpdatedAt(LocalDateTime.now()); repo.save(d); return ResponseEntity.ok(d); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody DataSource d) {
        return repo.findById(id).map(item -> {
            if (d.getName() != null) item.setName(d.getName());
            if (d.getType() != null) item.setType(d.getType());
            if (d.getConfig() != null) item.setConfig(d.getConfig());
            if (d.getAuthInfo() != null) item.setAuthInfo(d.getAuthInfo());
            if (d.getIsActive() != null) item.setIsActive(d.getIsActive());
            item.setUpdatedAt(LocalDateTime.now()); repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }
}
