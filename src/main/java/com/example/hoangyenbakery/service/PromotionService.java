package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PromotionService {
    ServiceResult<Page<Promotion>> getAllPromotions(Pageable pageable);
    ServiceResult<Promotion> getPromotionById(Long id);
    ServiceResult<Promotion> addPromotion(Promotion promotion);
    ServiceResult<Promotion> updatePromotion(Long id, Promotion promotion);
    ServiceResult<String> deletePromotion(Long id);
    ServiceResult<Page<Promotion>> getActivePromotions(Pageable pageable);
}
