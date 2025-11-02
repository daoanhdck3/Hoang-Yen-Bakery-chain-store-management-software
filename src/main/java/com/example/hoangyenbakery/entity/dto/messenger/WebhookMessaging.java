package com.example.hoangyenbakery.entity.dto.messenger;

import lombok.Data;

@Data
public class WebhookMessaging {
    private WebhookUser sender;
    private WebhookUser recipient;
    private long timestamp;
    private WebhookMessage message;      // khi user gửi tin nhắn
    private WebhookPostback postback;    // khi user bấm nút "Get Started" hoặc postback khác
}