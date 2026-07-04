package com.smartwatch.controller;

import com.smartwatch.entity.ChatMessage;
import com.smartwatch.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sentiment")
public class SentimentController {
    private final ChatMessageRepository msgRepo;
    @Value("${app.llm.api-key}") private String apiKey;
    @Value("${app.llm.base-url}") private String baseUrl;
    @Value("${app.llm.model}") private String model;

    private static final List<String> HIGH_KW = List.of("暴力", "恐怖", "杀人", "自杀", "爆炸", "枪支", "毒品");
    private static final List<String> MEDIUM_KW = List.of("投诉", "举报", "抗议", "罢工", "腐败", "丑闻", "诈骗");
    private static final List<String> LOW_KW = List.of("不满", "失望", "愤怒", "垃圾", "差劲", "讨厌");

    public SentimentController(ChatMessageRepository msgRepo) { this.msgRepo = msgRepo; }

    @GetMapping("/overview")
    public ResponseEntity<?> overview() {
        List<ChatMessage> all = msgRepo.findAll();
        long total = all.size();
        long normal = all.stream().filter(m -> "normal".equals(m.getSensitiveLevel())).count();
        long low = all.stream().filter(m -> "low".equals(m.getSensitiveLevel())).count();
        long medium = all.stream().filter(m -> "medium".equals(m.getSensitiveLevel())).count();
        long high = all.stream().filter(m -> "high".equals(m.getSensitiveLevel())).count();
        long blocked = all.stream().filter(m -> m.getIsBlocked() == 1).count();
        long recent = all.stream().filter(m -> m.getCreatedAt() != null && m.getCreatedAt().isAfter(LocalDateTime.now().minusDays(7))).count();

        return ResponseEntity.ok(Map.of(
                "totalMessages", total,
                "sensitiveDistribution", Map.of("normal", normal, "low", low, "medium", medium, "high", high),
                "blockedMessages", blocked, "recent7days", recent));
    }

    @GetMapping("/analyze")
    public ResponseEntity<?> analyze() {
        List<ChatMessage> msgs = msgRepo.findTop200ByOrderByCreatedAtDesc();
        if (msgs.isEmpty()) return ResponseEntity.ok(Map.of("analysis", "暂无消息数据可供分析。"));

        String sample = msgs.stream().limit(100).map(m -> {
            String level = switch (m.getSensitiveLevel() != null ? m.getSensitiveLevel() : "normal") {
                case "high" -> "高敏感"; case "medium" -> "中敏感"; case "low" -> "低敏感"; default -> "正常";
            };
            String blocked = m.getIsBlocked() == 1 ? "已拦截" : "正常";
            return "[" + level + "|" + blocked + "] " + m.getContent();
        }).collect(Collectors.joining("\n"));

        String systemPrompt = """
            你是内江师范学院的舆情分析师，负责分析学校各群聊和瞭望系统中的舆情数据。
            请根据提供的消息数据，输出一份结构化的舆情分析报告。报告必须包含：
            ## 情感分布\n- 正面消息比例\n- 中性消息比例\n- 负面消息比例
            ## 热点话题\n- 列出3-5个当前讨论最多的话题\n- 每个话题标注情感倾向
            ## 风险预警\n- 识别潜在的舆情风险点\n- 标注紧急程度（高/中/低）\n- 给出处置建议
            ## 趋势总结\n- 用一段话概括当前整体舆情态势
            请使用中文输出，格式为 Markdown。""";

        try {
            RestTemplate rest = new RestTemplate();
            var messages = List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", "以下是系统最近的消息样本：\n\n" + sample + "\n\n请输出结构化舆情分析报告。")
            );
            var body = Map.of("model", model, "messages", messages, "temperature", 0.3, "max_tokens", 2000);
            var httpHeaders = new org.springframework.http.HttpHeaders();
            httpHeaders.set("Authorization", "Bearer " + apiKey);
            httpHeaders.set("Content-Type", "application/json");
            var httpEntity = new org.springframework.http.HttpEntity<>(body, httpHeaders);
            var resp = rest.postForEntity(baseUrl + "/v1/chat/completions", httpEntity, Map.class);

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                var choices = (List<Map<String, Object>>) resp.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    var msg = (Map<String, String>) choices.get(0).get("message");
                    return ResponseEntity.ok(Map.of("analysis", msg.get("content")));
                }
            }
        } catch (Exception ignored) {}
        return ResponseEntity.ok(Map.of("analysis", "分析服务暂时不可用"));
    }

    public static String detectSensitiveLevel(String content) {
        if (content == null) return "normal";
        for (String kw : HIGH_KW) { if (content.contains(kw)) return "high"; }
        for (String kw : MEDIUM_KW) { if (content.contains(kw)) return "medium"; }
        for (String kw : LOW_KW) { if (content.contains(kw)) return "low"; }
        return "normal";
    }
}
