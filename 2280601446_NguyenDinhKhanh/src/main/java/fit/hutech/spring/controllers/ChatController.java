package fit.hutech.spring.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
@Slf4j
public class ChatController {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";
    private static final int MAX_RETRIES = 2;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, Object> request) {
        try {
            String userMessage = (String) request.get("message");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> history = (List<Map<String, Object>>) request.getOrDefault("history", new ArrayList<>());

            if (userMessage == null || userMessage.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tin nhắn không được để trống"));
            }

            // Build contents array with conversation history
            List<Map<String, Object>> contents = new ArrayList<>();

            // System instruction as first user message
            Map<String, Object> systemMsg = new LinkedHashMap<>();
            systemMsg.put("role", "user");
            systemMsg.put("parts", List.of(Map.of("text",
                "Bạn là trợ lý AI của Cửa hàng sách. Hãy trả lời bằng tiếng Việt, thân thiện và hữu ích. " +
                "Bạn có thể giúp khách hàng tìm sách, gợi ý sách theo thể loại, trả lời về giá cả, " +
                "hướng dẫn cách đặt hàng và các câu hỏi liên quan đến sách.")));
            contents.add(systemMsg);

            Map<String, Object> systemReply = new LinkedHashMap<>();
            systemReply.put("role", "model");
            systemReply.put("parts", List.of(Map.of("text",
                "Xin chào! Tôi là trợ lý AI của Cửa hàng sách. Tôi sẵn sàng giúp bạn!")));
            contents.add(systemReply);

            // Add conversation history
            for (Map<String, Object> msg : history) {
                Map<String, Object> historyMsg = new LinkedHashMap<>();
                historyMsg.put("role", msg.get("role"));
                historyMsg.put("parts", List.of(Map.of("text", msg.get("text"))));
                contents.add(historyMsg);
            }

            // Add current user message
            Map<String, Object> userMsg = new LinkedHashMap<>();
            userMsg.put("role", "user");
            userMsg.put("parts", List.of(Map.of("text", userMessage)));
            contents.add(userMsg);

            // Build request body
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("contents", contents);
            body.put("generationConfig", Map.of(
                "temperature", 0.7,
                "maxOutputTokens", 1024
            ));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = GEMINI_URL + "?key=" + apiKey;
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            // Retry logic for rate limiting
            ResponseEntity<String> response = null;
            for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
                try {
                    response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
                    break; // Success
                } catch (HttpClientErrorException e) {
                    if (e.getStatusCode().value() == 429 && attempt < MAX_RETRIES) {
                        log.warn("Gemini API rate limited (429), retrying in {}s... (attempt {}/{})",
                                (attempt + 1) * 3, attempt + 1, MAX_RETRIES);
                        Thread.sleep((attempt + 1) * 3000L); // 3s, 6s
                    } else {
                        throw e;
                    }
                }
            }

            // Parse response
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode candidates = root.path("candidates");
            if (candidates.isMissingNode() || candidates.isEmpty()) {
                log.error("Gemini API returned no candidates: {}", response.getBody());
                return ResponseEntity.status(500).body(Map.of("error", "AI không thể tạo phản hồi. Vui lòng thử lại!"));
            }

            String reply = candidates.get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            return ResponseEntity.ok(Map.of("reply", reply));

        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            log.error("Gemini API HTTP error {}: {}", status, e.getResponseBodyAsString());

            if (status == 429) {
                return ResponseEntity.status(429).body(Map.of(
                    "error", "⚠️ AI đang bận, quota API đã hết. Vui lòng thử lại sau vài phút!"));
            } else if (status == 400) {
                return ResponseEntity.status(400).body(Map.of(
                    "error", "Tin nhắn không hợp lệ. Vui lòng thử lại với nội dung khác!"));
            } else if (status == 403) {
                return ResponseEntity.status(403).body(Map.of(
                    "error", "API key không hợp lệ hoặc bị vô hiệu hóa. Vui lòng liên hệ quản trị viên!"));
            }
            return ResponseEntity.status(500).body(Map.of("error", "Lỗi kết nối AI (HTTP " + status + "). Vui lòng thử lại!"));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(500).body(Map.of("error", "Yêu cầu bị gián đoạn. Vui lòng thử lại!"));

        } catch (Exception e) {
            log.error("Gemini API error: ", e);
            return ResponseEntity.status(500).body(Map.of("error", "Xin lỗi, có lỗi xảy ra. Vui lòng thử lại!"));
        }
    }
}
