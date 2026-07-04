package com.smartwatch.controller;

import com.smartwatch.entity.DigitalEmployee;
import com.smartwatch.entity.EmployeeTool;
import com.smartwatch.entity.Tool;
import com.smartwatch.dto.ToolBindRequest;
import com.smartwatch.repository.DigitalEmployeeRepository;
import com.smartwatch.repository.EmployeeToolRepository;
import com.smartwatch.repository.ToolRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/digital_employees")
public class DigitalEmployeeController {
    private final DigitalEmployeeRepository repo;
    private final EmployeeToolRepository etRepo;
    private final ToolRepository toolRepo;
    public DigitalEmployeeController(DigitalEmployeeRepository repo, EmployeeToolRepository etRepo, ToolRepository toolRepo) {
        this.repo = repo; this.etRepo = etRepo; this.toolRepo = toolRepo;
    }

    @GetMapping ResponseEntity<?> list(@RequestParam(defaultValue="0") int skip, @RequestParam(defaultValue="100") int limit) { return ResponseEntity.ok(repo.findAll()); }
    @GetMapping("/count") ResponseEntity<?> count() { return ResponseEntity.ok(java.util.Map.of("count", repo.count())); }
    @GetMapping("/{id}") ResponseEntity<?> get(@PathVariable Long id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping ResponseEntity<?> create(@RequestBody DigitalEmployee e) { e.setCreatedAt(LocalDateTime.now()); e.setUpdatedAt(LocalDateTime.now()); repo.save(e); return ResponseEntity.ok(e); }
    @PutMapping("/{id}") ResponseEntity<?> update(@PathVariable Long id, @RequestBody DigitalEmployee e) {
        return repo.findById(id).map(item -> {
            if (e.getName() != null) item.setName(e.getName());
            if (e.getAvatar() != null) item.setAvatar(e.getAvatar());
            if (e.getModelId() != null) item.setModelId(e.getModelId());
            if (e.getSkills() != null) item.setSkills(e.getSkills());
            if (e.getDescription() != null) item.setDescription(e.getDescription());
            if (e.getIsActive() != null) item.setIsActive(e.getIsActive());
            item.setUpdatedAt(LocalDateTime.now()); repo.save(item);
            return ResponseEntity.ok(item);
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") ResponseEntity<?> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.ok(java.util.Map.of("message", "deleted")); }

    @GetMapping("/{id}/tools") ResponseEntity<?> getTools(@PathVariable Long id) {
        List<EmployeeTool> binds = etRepo.findByEmployeeId(id);
        List<Long> toolIds = binds.stream().map(EmployeeTool::getToolId).toList();
        return ResponseEntity.ok(toolRepo.findAllById(toolIds));
    }

    @PostMapping("/{id}/tools") ResponseEntity<?> bindTools(@PathVariable Long id, @RequestBody ToolBindRequest req) {
        etRepo.deleteByEmployeeId(id);
        for (Long tid : req.getToolIds()) {
            EmployeeTool et = new EmployeeTool(); et.setEmployeeId(id); et.setToolId(tid); etRepo.save(et);
        }
        return ResponseEntity.ok(java.util.Map.of("message", "工具已绑定", "count", req.getToolIds().size()));
    }

    @DeleteMapping("/{id}/tools/{toolId}") ResponseEntity<?> unbindTool(@PathVariable Long id, @PathVariable Long toolId) {
        etRepo.deleteByEmployeeIdAndToolId(id, toolId);
        return ResponseEntity.ok(java.util.Map.of("message", "已解绑"));
    }
}
