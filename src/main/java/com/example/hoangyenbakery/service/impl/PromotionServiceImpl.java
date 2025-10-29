package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.PromotionStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.PromotionRepository;
import com.example.hoangyenbakery.service.PromotionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionServiceImpl(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Override
    public ServiceResult<Page<Promotion>> getAllPromotions(Pageable pageable) {
        Page<Promotion> promotions = promotionRepository.findAllActive(pageable);
        return ServiceResult.success(promotions, "Fetched promotions successfully");
    }

    @Override
    public ServiceResult<Promotion> getPromotionById(Long id) {
        if (id == null || id <= 0)
            throw new RequestNullException("Invalid promotion ID");

        Promotion promotion = promotionRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Promotion not found with ID: " + id));
        return ServiceResult.success(promotion, "Promotion retrieved successfully");
    }

    @Override
    public ServiceResult<Promotion> addPromotion(Promotion promotion) {
        if (promotion == null)
            throw new RequestNullException("Promotion data cannot be null");

        if (promotion.getPromoCode() == null || promotion.getPromoCode().trim().isEmpty())
            throw new RequestNullException("Promo code is required");

        if (promotionRepository.existsByPromoCodeIgnoreCase(promotion.getPromoCode()))
            throw new ResourceExistException("Promo code already exists: " + promotion.getPromoCode());

        if (promotion.getName() == null || promotion.getName().trim().isEmpty())
            throw new RequestNullException("Promotion name is required");

        if (promotion.getDiscountValue() == null || promotion.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0)
            throw new RequestNullException("Discount value must be greater than 0");

        if (promotion.getStartDate() == null)
            throw new RequestNullException("Start date cannot be null");

        if (promotion.getEndDate() != null && promotion.getEndDate().isBefore(promotion.getStartDate()))
            throw new RequestNullException("End date must be after start date");

        promotion.setStatus(String.valueOf(PromotionStatus.ACTIVE));

        promotion.setCreatedAt(LocalDateTime.now());
        promotion.setUpdatedAt(LocalDateTime.now());
        promotion.setIsDeleted(false);

        Promotion saved = promotionRepository.save(promotion);
        return ServiceResult.success(saved, "Promotion created successfully");
    }

    @Override
    public ServiceResult<Promotion> updatePromotion(Long id, Promotion details) {
        Promotion existing = promotionRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Promotion not found with ID: " + id));

        if (details.getPromoCode() != null && !details.getPromoCode().trim().isEmpty()) {
            if (!details.getPromoCode().equalsIgnoreCase(existing.getPromoCode()) &&
                    promotionRepository.existsByPromoCodeIgnoreCase(details.getPromoCode())) {
                throw new ResourceExistException("Promo code already exists: " + details.getPromoCode());
            }
            existing.setPromoCode(details.getPromoCode());
        }

        if (details.getName() != null && !details.getName().trim().isEmpty())
            existing.setName(details.getName());

        if (details.getDiscountType() != null)
            existing.setDiscountType(details.getDiscountType());

        if (details.getDiscountValue() != null && details.getDiscountValue().compareTo(BigDecimal.ZERO) > 0)
            existing.setDiscountValue(details.getDiscountValue());

        if (details.getStartDate() != null)
            existing.setStartDate(details.getStartDate());

        if (details.getEndDate() != null)
            existing.setEndDate(details.getEndDate());

        if (details.getStatus() != null)
            existing.setStatus(details.getStatus());

        existing.setUpdatedAt(LocalDateTime.now());

        Promotion updated = promotionRepository.save(existing);
        return ServiceResult.success(updated, "Promotion updated successfully");
    }

    @Override
    public ServiceResult<String> deletePromotion(Long id) {
        Promotion existing = promotionRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Promotion not found or already deleted"));

        existing.setIsDeleted(true);
        existing.setUpdatedAt(LocalDateTime.now());
        promotionRepository.save(existing);

        return ServiceResult.success("Promotion deleted successfully", "Deleted");
    }

    @Override
    public ServiceResult<Page<Promotion>> getActivePromotions(Pageable pageable) {
        Page<Promotion> active = promotionRepository.findCurrentlyActive(LocalDate.now(), pageable);
        return ServiceResult.success(active, "Fetched currently active promotions");
    }
}
