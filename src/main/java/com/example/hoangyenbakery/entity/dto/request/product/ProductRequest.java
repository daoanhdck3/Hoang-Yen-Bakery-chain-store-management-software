package com.example.hoangyenbakery.entity.dto.request.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    private String productCode;
    private String productName;
    private String productType;
    private String uomDefault;
    private BigDecimal price;
    private String brand;
    private MultipartFile imageFile;
    private String specification;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private Long categoryId;
}
