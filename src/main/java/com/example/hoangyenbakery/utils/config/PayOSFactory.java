package com.example.hoangyenbakery.utils.config;

import com.example.hoangyenbakery.entity.Branch;
import org.springframework.stereotype.Component;
import vn.payos.PayOS;
import vn.payos.core.ClientOptions;

@Component
public class PayOSFactory {
    public PayOS create(Branch config) {

        ClientOptions options = ClientOptions.builder()
                .clientId(config.getClientId())
                .apiKey(config.getApiKey())
                .checksumKey(config.getChecksumKey())
                .build();

        return new PayOS(options);
    }
}
