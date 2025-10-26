package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddToCartRequest {
    private Long customerId;
    private Long branchId;
    private String paymentMethod;
    List<ProductCartRequest> detail;
}
