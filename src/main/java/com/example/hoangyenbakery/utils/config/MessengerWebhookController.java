package com.example.hoangyenbakery.utils.config;

import com.example.hoangyenbakery.entity.dto.messenger.WebhookRequest;
import com.example.hoangyenbakery.entity.dto.messenger.preorder.OrderRequest;
import com.example.hoangyenbakery.entity.dto.request.preorder.ListProductPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.service.PreOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class MessengerWebhookController {

    private static final String VERIFY_TOKEN = "my-super-secret-key-ngtmanh17";
    private static final String PAGE_ACCESS_TOKEN = "";

    private final PreOrderService preOrderService;

    // Lưu trạng thái đặt hàng theo người dùng
    private static final Map<String, OrderRequest> ORDER_SESSION = new HashMap<>();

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
        try {
            webhook.getEntry().forEach(entry ->
                    entry.getMessaging().forEach(msg -> {
                        String senderId = msg.getSender().getId();

                        if (msg.getPostback() != null && "GET_STARTED_PAYLOAD".equals(msg.getPostback().getPayload())) {
                            sendMenu(senderId);
                        }

                        if (msg.getPostback() != null && msg.getPostback().getPayload() != null) {
                            handlePostback(senderId, msg.getPostback().getPayload());
                            return;
                        }

                        if (msg.getMessage() != null && msg.getMessage().getText() != null) {
                            handleUserMessage(senderId, msg.getMessage().getText().trim());
                        }
                    })
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok("EVENT_RECEIVED");
    }

    private void handlePostback(String senderId, String payload) {
        switch (payload) {
            case "VIEW_MENU":
                sendTextMessage(senderId, "🍰 Menu: Bánh mì, Bánh kem, Croissant...");
                break;

            case "ORDER":
                ORDER_SESSION.put(senderId, new OrderRequest());
                sendTextMessage(senderId,
                        "🛒 Để đặt hàng hãy nhập:\n" +
                                "Đặt: productId x số lượng (ghi chú optional)\n" +
                                "VD: Đặt: 10x2(không cay); 11x1");
                break;

            case "SUPPORT":
                sendTextMessage(senderId, "📞 Hotline hỗ trợ: 0822 028 421");
                break;
        }
    }

    /**
     * ✅ THÊM FLOW NHẬN TIN ĐẶT HÀNG
     */
    private void handleUserMessage(String senderId, String text) {

        if (!ORDER_SESSION.containsKey(senderId)) {
            sendTextMessage(senderId, "Vui lòng chọn Đặt hàng trước nhé!");
            return;
        }

        OrderRequest order = ORDER_SESSION.get(senderId);

        if (text.startsWith("Đặt:")) {
            parseUserOrderInput(order, text.replace("Đặt:", "").trim());
            sendTextMessage(senderId, "📞 Nhập số điện thoại:");
            return;
        }

        if (order.getShipPhone() == null &&
                text.matches("0\\d{9,10}")) {
            order.setShipPhone(text);
            sendTextMessage(senderId, "📍 Nhập địa chỉ giao:");
            return;
        }

        if (order.getShipAddress() == null) {
            order.setShipAddress(text);
            sendTextMessage(senderId, "⏰ Nhập thời gian giao (VD: 01-11 08:30):");
            return;
        }

        if (order.getShipTime() == null) {
            if (!parseDateTime(order, text)) {
                sendTextMessage(senderId,
                        "⛔ Sai định dạng, nhập lại:\nVD: 01-11 08:30");
                return;
            }
            sendTextMessage(senderId, "📝 Ghi chú thêm? (Không thì ghi 'không')");
            return;
        }


        PreOrderReq preOrderReq = PreOrderReq.builder()
                //.branchId(1L)
                .shipAddress(order.getShipAddress())
                .shipTime(order.getShipTime())
                .shipDate(order.getShipDate())
                .note(order.getNote())
                .shipPhone(order.getShipPhone())
                .listProductPreOrderReq(order.getProducts())
                .build();

        /** ✅ CALL TẠO PREORDER THẬT TẠI ĐÂY */
        preOrderService.createNewPreOrder(preOrderReq);

        sendTextMessage(senderId, "🎉 Đặt hàng thành công! Cảm ơn bạn ❤️");
        ORDER_SESSION.remove(senderId);
    }

    private void parseUserOrderInput(OrderRequest order, String input) {
        String[] items = input.split(";");
        for (String item : items) {
            item = item.trim();
            String[] productParts = item.split("x");
            Long productId = Long.parseLong(productParts[0]);

            Integer quantity;
            String note = null;
            String rest = productParts[1];

            if (rest.contains("(")) {
                quantity = Integer.parseInt(rest.substring(0, rest.indexOf("(")));
                note = rest.substring(rest.indexOf("(") + 1, rest.indexOf(")"));
            } else {
                quantity = Integer.parseInt(rest);
            }

//            order.getProducts().add(new ListProductPreOrderReq(productId, quantity, note));
        }
    }

    private boolean parseDateTime(OrderRequest order, String input) {
        try {
            String[] dt = input.split(" ");
            String[] date = dt[0].split("-");
            order.setShipDate(LocalDate.of(2025,
                    Integer.parseInt(date[1]), Integer.parseInt(date[0])));
            order.setShipTime(LocalTime.parse(dt[1]));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void sendMenu(String recipientId) {
        sendButtonMessage(recipientId,
                "Chào bạn 👋! Chọn một mục:",
                List.of(
                        button("🥐 Xem menu", "VIEW_MENU"),
                        button("📦 Đặt hàng", "ORDER"),
                        button("❓Hỗ trợ", "SUPPORT")
                )
        );
    }

    private Map<String, Object> button(String title, String payload) {
        return Map.of("type", "postback", "title", title, "payload", payload);
    }

    private void sendButtonMessage(String recipientId, String text, List<Map<String, Object>> buttons) {
        try {
            String url = "https://graph.facebook.com/v19.0/me/messages?access_token=" + PAGE_ACCESS_TOKEN;

            var payload = Map.of(
                    "recipient", Map.of("id", recipientId),
                    "message", Map.of(
                            "attachment", Map.of(
                                    "type", "template",
                                    "payload", Map.of(
                                            "template_type", "button",
                                            "text", text,
                                            "buttons", buttons
                                    )
                            )
                    )
            );

            httpPost(url, payload);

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

            httpPost(url, payload);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void httpPost(String url, Object data) throws Exception {
        var client = HttpClient.newHttpClient();
        var request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(data)))
                .build();
        client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
