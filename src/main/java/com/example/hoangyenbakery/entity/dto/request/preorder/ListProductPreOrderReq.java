package com.example.hoangyenbakery.entity.dto.request.preorder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListProductPreOrderReq {
    private String productCode;
    private int quantity;
    private String note;
}
