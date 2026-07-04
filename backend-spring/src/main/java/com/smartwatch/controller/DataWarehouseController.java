package com.smartwatch.controller;

import com.smartwatch.entity.DataWarehouse;
import com.smartwatch.repository.DataWarehouseRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/datawarehouse")
public class DataWarehouseController {
    private final DataWarehouseRepository repo;
    public DataWarehouseController(DataWarehouseRepository repo) { this.repo = repo; }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) { return ResponseEntity.ok(repo.findAll()); }
    @GetMapping("/count") ResponseEntity<?> count() { return ResponseEntity.ok(java.util.Map.of("count", repo.count())); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping ResponseEntity<?> create(@RequestBody DataWarehouse d) { d.setCreatedAt(LocalDateTime.now()); d.setUpdatedAt(LocalDateTime.now()); repo.save(d); return ResponseEntity.ok(d); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody DataWarehouse d) {
        return repo.findById(id).map(item -> {
            if (d.getTableName() != null) item.setTableName(d.getTableName());
            if (d.getData() != null) item.setData(d.getData());
            if (d.getTags() != null) item.setTags(d.getTags());
            if (d.getStatus() != null) item.setStatus(d.getStatus());
            item.setUpdatedAt(LocalDateTime.now()); repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }
}
