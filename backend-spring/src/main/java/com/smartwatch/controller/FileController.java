package com.smartwatch.controller;

import com.smartwatch.entity.UploadedFile;
import com.smartwatch.repository.UploadedFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final UploadedFileRepository repo;
    @Value("${file.upload-dir:./chat_uploads}") private String uploadDir;

    public FileController(UploadedFileRepository repo) { this.repo = repo; }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) throws Exception {
        byte[] content = file.getBytes();
        String md5 = md5Hex(content);
        var dup = repo.findByMd5Hash(md5);
        if (dup.isPresent()) {
            UploadedFile f = dup.get();
            return ResponseEntity.ok(Map.of("id", f.getId(), "filename", f.getOriginalName(), "path", "/chat_uploads/" + f.getFilename(), "duplicate", true));
        }
        String ext = "";
        if (file.getOriginalFilename() != null) {
            int i = file.getOriginalFilename().lastIndexOf('.');
            if (i > 0) ext = file.getOriginalFilename().substring(i);
        }
        String safeName = UUID.randomUUID().toString().replace("-", "").substring(0, 12) + ext;
        Path dest = Path.of(uploadDir, safeName);
        Files.createDirectories(dest.getParent());
        Files.write(dest, content);

        UploadedFile record = new UploadedFile();
        record.setFilename(safeName);
        record.setOriginalName(file.getOriginalFilename() != null ? file.getOriginalFilename() : safeName);
        record.setFileSize((long) content.length);
        record.setMimeType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        record.setMd5Hash(md5);
        record.setSource("admin");
        record.setStoragePath("uploads/" + safeName);
        repo.save(record);

        return ResponseEntity.ok(Map.of("id", record.getId(), "filename", record.getOriginalName(), "path", "/chat_uploads/" + safeName, "size", record.getFileSize()));
    }

    @GetMapping("/list")
    public ResponseEntity<?> list(@RequestParam(required = false) String source,
                                   @RequestParam(required = false) String search,
                                   @RequestParam(defaultValue = "0") int skip,
                                   @RequestParam(defaultValue = "50") int limit) {
        List<UploadedFile> all = repo.findAll();
        if (source != null) all = all.stream().filter(f -> source.equals(f.getSource())).toList();
        if (search != null) all = all.stream().filter(f -> f.getOriginalName().contains(search)).toList();
        return ResponseEntity.ok(all);
    }

    @GetMapping("/count")
    public ResponseEntity<?> count() { return ResponseEntity.ok(Map.of("count", repo.count())); }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        var opt = repo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "文件不存在"));
        UploadedFile f = opt.get();
        boolean dup = repo.findByMd5Hash(f.getMd5Hash()).isPresent();
        if (!dup) {
            File disk = new File(uploadDir, f.getFilename());
            if (disk.exists()) disk.delete();
        }
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "已删除"));
    }

    private String md5Hex(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
