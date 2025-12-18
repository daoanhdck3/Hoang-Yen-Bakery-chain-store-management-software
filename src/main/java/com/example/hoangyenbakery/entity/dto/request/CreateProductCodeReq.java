package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Data
public class CreateProductCodeReq {
    private String productName;
    private BigDecimal price;
    private BigDecimal minValue;
    private MultipartFile imageFile;
    private Long categoryId;
}
