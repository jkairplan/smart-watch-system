package com.smartwatch.controller;

import com.smartwatch.entity.Tool;
import com.smartwatch.repository.ToolRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/tools")
public class ToolController {
    private final ToolRepository repo;
    public ToolController(ToolRepository repo) { this.repo = repo; }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) { return ResponseEntity.ok(repo.findAll()); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping ResponseEntity<?> create(@RequestBody Tool t) { t.setCreatedAt(LocalDateTime.now()); repo.save(t); return ResponseEntity.ok(t); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody Tool t) {
        return repo.findById(id).map(item -> {
            if (t.getName() != null) item.setName(t.getName());
            if (t.getDescription() != null) item.setDescription(t.getDescription());
            if (t.getApiEndpoint() != null) item.setApiEndpoint(t.getApiEndpoint());
            if (t.getIcon() != null) item.setIcon(t.getIcon());
            if (t.getIsActive() != null) item.setIsActive(t.getIsActive());
            repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }
}
