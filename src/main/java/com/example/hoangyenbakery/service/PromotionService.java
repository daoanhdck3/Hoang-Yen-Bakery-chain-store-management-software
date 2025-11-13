package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.request.CreatePromotionRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface PromotionService {
    ServiceResult<Page<Promotion>> getAllPromotions(Pageable pageable);
    ServiceResult<Promotion> getPromotionById(Long id);
    ServiceResult<Promotion> addPromotion(CreatePromotionRequest promotionreq);
    ServiceResult<Promotion> updatePromotion(Long id, Promotion promotion);
    ServiceResult<String> deletePromotion(Long id);
    ServiceResult<Page<Promotion>> getActivePromotions(Pageable pageable);

    // New Dynamic Search
    ServiceResult<Page<Promotion>> searchPromotion(Pageable pageable,
                                                   String promoCode,
                                                   String name,
                                                   String discountType,
                                                   String status,
                                                   LocalDate startDate,
                                                   LocalDate endDate);
}
