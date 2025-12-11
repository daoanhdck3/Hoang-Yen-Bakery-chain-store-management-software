package com.example.hoangyenbakery.entity.dto.request.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProductBranchRequest {
    private Long branchId;
    private List<String> productCode;
    private Integer price;
}
