package com.example.hoangyenbakery.entity.dto.messenger;

import java.util.List;
import lombok.Data;

@Data
public class WebhookEntry {
    private long time;
    private String id;
    private List<WebhookMessaging> messaging;
}
