package com.example.hoangyenbakery.entity.dto.request;

import com.example.hoangyenbakery.entity.enums.PaymenMethod;
import lombok.Data;

@Data
public class PaymentPreOrderReq {
    private PaymenMethod paymenMethod;
}
