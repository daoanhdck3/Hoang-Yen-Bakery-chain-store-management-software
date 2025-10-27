package com.example.hoangyenbakery.utils.config;

import com.example.hoangyenbakery.entity.dto.messenger.WebhookRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/webhook")
public class MessengerWebhookController {

    private static final String VERIFY_TOKEN = "my-super-secret-key-ngtmanh17";
    private static final String PAGE_ACCESS_TOKEN = "EAAZAKgjDny0kBP3OKNPMPT2Yhs0vIXgmZAkZBJrZA51A7siFQNAXEyPEC0Snt8X6ooUZAIFTxYLELQz1PXIpyDZB1ZB39vZCFeQ0rcR6kBZCTOkFMmLWpNjsS4lRh8Wx1ZBDqtzmZB7VUIv3SRvZBJzw8huggGQWd4ZCKcv91ohSdTulDZCzk6WmiKZCfJIfmWA4TfCzYARixsPrXbPqgZDZD";

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && VERIFY_TOKEN.equals(token)) {
            return ResponseEntity.ok(challenge);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
        }
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody WebhookRequest webhook) {
        webhook.getEntry().forEach(entry -> {
            entry.getMessaging().forEach(msg -> {
                String senderId = msg.getSender().getId();

                // Khi người dùng nhấn "Get Started"
                if (msg.getPostback() != null && "GET_STARTED_PAYLOAD".equals(msg.getPostback().getPayload())) {
                    sendMenu(senderId);
                }

                // Khi người dùng chọn 1 button (postback payload)
                if (msg.getPostback() != null && msg.getPostback().getPayload() != null) {
                    String payload = msg.getPostback().getPayload();
                    handlePostback(senderId, payload);
                }

                // Nếu user nhắn tin text (optional)
                if (msg.getMessage() != null && msg.getMessage().getText() != null) {
                    String text = msg.getMessage().getText();
                    System.out.printf("From: %s | Text: %s%n", senderId, text);
                    sendTextMessage(senderId, "Vui lòng chọn một tùy chọn từ menu để tiếp tục 😊");
                }
            });
        });
        return ResponseEntity.ok("EVENT_RECEIVED");
    }

    private void handlePostback(String senderId, String payload) {
        switch (payload) {
            case "VIEW_MENU":
                sendTextMessage(senderId, "🍰 Menu hôm nay gồm: Bánh mì, Bánh kem, Croissant...");
                break;
            case "ORDER":
                sendTextMessage(senderId, "📦 Bạn muốn đặt loại bánh nào? (tính năng đang phát triển)");
                break;
            case "SUPPORT":
                sendTextMessage(senderId, "📞 Vui lòng liên hệ hotline: 0909 123 456 để được hỗ trợ.");
                break;
            default:
                break;
        }
    }

    private void sendMenu(String recipientId) {
        try {
            String url = "https://graph.facebook.com/v19.0/me/messages?access_token=" + PAGE_ACCESS_TOKEN;

            // Gửi message có 3 button
            var payload = Map.of(
                    "recipient", Map.of("id", recipientId),
                    "message", Map.of(
                            "attachment", Map.of(
                                    "type", "template",
                                    "payload", Map.of(
                                            "template_type", "button",
                                            "text", "Xin chào! Hãy chọn một trong các tùy chọn sau:",
                                            "buttons", List.of(
                                                    Map.of("type", "postback", "title", "🥐 Xem menu bánh", "payload", "VIEW_MENU"),
                                                    Map.of("type", "postback", "title", "📦 Đặt hàng", "payload", "ORDER"),
                                                    Map.of("type", "postback", "title", "❓Hỗ trợ", "payload", "SUPPORT")
                                            )
                                    )
                            )
                    )
            );

            var client = HttpClient.newHttpClient();
            var request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(payload)))
                    .build();

            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Send menu response: " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendTextMessage(String recipientId, String message) {
        try {
            String url = "https://graph.facebook.com/v19.0/me/messages?access_token=" + PAGE_ACCESS_TOKEN;
            var payload = Map.of(
                    "recipient", Map.of("id", recipientId),
                    "message", Map.of("text", message)
            );

            var client = HttpClient.newHttpClient();
            var request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(payload)))
                    .build();

            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Send message response: " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
