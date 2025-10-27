package com.example.hoangyenbakery.entity.dto.messenger;

import java.util.List;
import lombok.Data;

@Data
public class WebhookRequest {
    private String object;
    private List<WebhookEntry> entry;
}
