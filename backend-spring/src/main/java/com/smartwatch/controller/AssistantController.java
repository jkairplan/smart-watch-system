package com.smartwatch.controller;

import com.smartwatch.dto.SmartQAResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/assistants")
public class AssistantController {
    @Value("${app.llm.api-key}") private String apiKey;
    @Value("${app.llm.base-url}") private String baseUrl;
    @Value("${app.llm.model}") private String model;

    private static final List<String> POISON_SOUP = List.of(
            "加油，你是最胖的。", "世上无难事，只要肯放弃。", "你不努力一下，都不知道什么叫绝望。",
            "比你优秀的人还在努力，那你努力还有什么用？", "失败是成功之母，但成功之父是坚持。",
            "所谓乐观，就是看到半杯水时还能觉得：幸好不是满的。",
            "努力不一定会成功，但不努力一定会很舒服。", "上帝为你关上一扇门，还会顺手把窗户也关上。",
            "别灰心，人生不就是起起落落落落落落落落落落吗？",
            "当你觉得自己又丑又穷的时候，不要悲伤，至少你的判断是对的。");

    private static final String XISHI_SYSTEM = """
        你是"内师小助手"，负责回答关于内江师范学院（简称内师/内江师院）的所有问题。
        请基于以下信息准确回答，不确定的如实告知。回答风格亲切友好，用中文。
        
        🏫 学校概况：内江师范学院，四川省属公办普通本科高校，源于1956年，2022年迁入新校区，2024年获批硕士学位授予单位。
        现有19个二级学院，2个专业硕士学位授权点，59个本科专业，全日制在校生20000余人。
        四川省"双一流"建设贡嘎计划入选高校，2025年"工程学"跻身ESI全球排名前1%。
        
        📚 省级一流本科专业：数学与应用数学、化学、汉语言文学、小学教育、学前教育等。
        特色专业：水产养殖学（2026年获批"智慧渔业现代产业学院"）、土木水利与交通工程、电子商务等。
        2026年新设专业：机器人工程、智能建造。
        
        📜 录取规则："分数优先，遵循志愿"，无色盲色弱等限制详见招生简章。
        转专业：大一第一学期末可申请，转出零门槛。
        
        🏠 宿舍：标准4人间或6人间，上床下桌，空调、独立卫浴、生活阳台。
        交通：距内江北站5分钟车程，高铁至成都最快35分钟、至重庆最快39分钟。""";

    public record ChatRequest(String message, List<Map<String, String>> history) {}
    public record ChatResponse(String reply) {}

    @PostMapping("/xishi/chat")
    public ResponseEntity<?> xishiChat(@RequestBody ChatRequest req) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", XISHI_SYSTEM));
        if (req.history() != null) {
            for (var h : req.history().subList(Math.max(0, req.history().size() - 8), req.history().size())) {
                messages.add(h);
            }
        }
        messages.add(Map.of("role", "user", "content", req.message()));
        try {
            RestTemplate rest = new RestTemplate();
            var body = Map.of("model", model, "messages", messages, "temperature", 0.7, "max_tokens", 1000);
            var httpHeaders = new org.springframework.http.HttpHeaders();
            httpHeaders.set("Authorization", "Bearer " + apiKey); httpHeaders.set("Content-Type", "application/json");
            var httpEntity = new org.springframework.http.HttpEntity<>(body, httpHeaders);
            var resp = rest.postForEntity(baseUrl + "/v1/chat/completions", httpEntity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                var choices = (List<Map<String, Object>>) resp.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    var msg = (Map<String, String>) choices.get(0).get("message");
                    return ResponseEntity.ok(new ChatResponse(msg.get("content")));
                }
            }
        } catch (Exception ignored) {}
        return ResponseEntity.ok(new ChatResponse("内师小助手暂时无法回答，请稍后再试。"));
    }

    @PostMapping("/weather/chat")
    public ResponseEntity<?> weatherChat(@RequestBody ChatRequest req) {
        String city = req.message().trim();
        Map<String, String> data = new HashMap<>(Map.of("type", "weather_card", "city", city));
        try {
            RestTemplate rest = new RestTemplate();
            String resp = rest.getForObject("https://wttr.in/" + city + "?format=%C+%t+%w+%h&lang=zh", String.class);
            if (resp != null && !resp.isBlank()) {
                String[] parts = resp.trim().split("\\s+");
                data.put("condition", parts.length > 0 ? parts[0] : "未知");
                data.put("temperature", parts.length > 1 ? parts[1] : "?°C");
                data.put("wind", parts.length > 2 ? parts[2] : "?");
                data.put("humidity", parts.length > 3 ? parts[3] : "?");
                return ResponseEntity.ok(new ChatResponse(toJson(data)));
            }
        } catch (Exception ignored) {}
        String[] conds = {"☀️ 晴天", "⛅ 多云", "🌧 小雨", "🌤 晴转多云"};
        data.put("condition", conds[ThreadLocalRandom.current().nextInt(conds.length)]);
        data.put("temperature", ThreadLocalRandom.current().nextInt(10, 36) + "°C");
        data.put("wind", ThreadLocalRandom.current().nextInt(1, 9) + "级");
        data.put("humidity", ThreadLocalRandom.current().nextInt(40, 91) + "%");
        data.put("mock", "true");
        return ResponseEntity.ok(new ChatResponse(toJson(data)));
    }

    @PostMapping("/poison/chat")
    public ResponseEntity<?> poisonChat(@RequestBody ChatRequest req) {
        String reply = POISON_SOUP.get(ThreadLocalRandom.current().nextInt(POISON_SOUP.size()));
        return ResponseEntity.ok(new ChatResponse(reply));
    }

    @GetMapping("/list")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(List.of(
                Map.of("id", "xishi", "name", "内师小助手", "avatar", "🎓", "desc", "关于内江师范学院的各类问题"),
                Map.of("id", "weather", "name", "天气小助手", "avatar", "🌤", "desc", "查询城市天气"),
                Map.of("id", "poison", "name", "毒鸡汤助手", "avatar", "🍵", "desc", "随机毒鸡汤语录")));
    }

    private String toJson(Map<String, String> map) {
        var sb = new StringBuilder("{");
        var it = map.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue().replace("\"", "\\\"")).append("\"");
            if (it.hasNext()) sb.append(",");
        }
        sb.append("}");
        return sb.toString();
    }
}
