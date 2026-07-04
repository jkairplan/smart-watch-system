package com.smartwatch.controller;

import com.smartwatch.dto.SmartQARequest;
import com.smartwatch.dto.SmartQAResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@RestController
@RequestMapping("/api/smart-qa")
public class SmartQAController {
    @Value("${app.llm.api-key}") private String apiKey;
    @Value("${app.llm.base-url}") private String baseUrl;
    @Value("${app.llm.model}") private String model;

    @PostMapping("/ask")
    public ResponseEntity<?> ask(@RequestBody SmartQARequest req) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content",
                "你是内江师范学院的智能数据助手，负责解答用户基于数据仓库的问题。请根据提供的上下文数据，给出准确、简洁的回答。回答请使用中文。"));

        if (req.getHistory() != null) {
            for (var h : req.getHistory()) {
                messages.add(Map.of("role", h.getRole(), "content", h.getContent()));
            }
        }
        messages.add(Map.of("role", "user", "content", req.getQuestion()));

        try {
            RestTemplate rest = new RestTemplate();
            var body = Map.of("model", model, "messages", messages, "temperature", 0.7, "max_tokens", 2000);
            var httpHeaders = new org.springframework.http.HttpHeaders();
            httpHeaders.set("Authorization", "Bearer " + apiKey);
            httpHeaders.set("Content-Type", "application/json");
            var httpEntity = new org.springframework.http.HttpEntity<>(body, httpHeaders);
            var resp = rest.postForEntity(baseUrl + "/v1/chat/completions", httpEntity, Map.class);

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                var choices = (List<Map<String, Object>>) resp.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    var msg = (Map<String, String>) choices.get(0).get("message");
                    return ResponseEntity.ok(new SmartQAResponse(msg.get("content"), null));
                }
            }
        } catch (Exception e) {
            return ResponseEntity.ok(new SmartQAResponse("AI服务连接失败: " + e.getMessage(), null));
        }
        return ResponseEntity.ok(new SmartQAResponse("服务暂不可用", null));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<?> suggestions() {
        return ResponseEntity.ok(Map.of("suggestions", List.of(
                "本周新增数据量是多少？", "展示最新的数据采集结果", "各数据源的状态如何？",
                "哪些数据表最近被更新过？", "数据清洗的整体情况如何？")));
    }
}
