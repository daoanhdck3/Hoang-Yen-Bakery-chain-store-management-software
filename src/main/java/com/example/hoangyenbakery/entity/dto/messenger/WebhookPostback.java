package com.example.hoangyenbakery.entity.dto.messenger;

import lombok.Data;

@Data
public class WebhookPostback {
    private String title;
    private String payload;
    private String mid; // optional
}
