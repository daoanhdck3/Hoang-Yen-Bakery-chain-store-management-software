package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.request.CreatePromotionRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.DiscountType;
import com.example.hoangyenbakery.entity.enums.PromotionStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.PromotionRepository;
import com.example.hoangyenbakery.service.PromotionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;

    @PersistenceContext
    private EntityManager entityManager;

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
    public ServiceResult<Promotion> addPromotion(CreatePromotionRequest req) {
        if (req == null)
            throw new RequestNullException("Promotion data cannot be null");

        if (req.getPromoCode() == null || req.getPromoCode().trim().isEmpty())
            throw new RequestNullException("Promo code is required");

        if (promotionRepository.existsByPromoCodeIgnoreCase(req.getPromoCode()))
            throw new ResourceExistException("Promo code already exists: " + req.getPromoCode());

        if (req.getName() == null || req.getName().trim().isEmpty())
            throw new RequestNullException("Promotion name is required");

        if (req.getDiscountValue() == null || req.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0)
            throw new RequestNullException("Discount value must be greater than 0");

        if (req.getStartDate() == null)
            throw new RequestNullException("Start date cannot be null");

        if (req.getEndDate() != null && req.getEndDate().isBefore(req.getStartDate()))
            throw new RequestNullException("End date must be after start date");

        Promotion promotion = Promotion.builder()
                .promoCode(req.getPromoCode())
                .name(req.getName())
                .discountType(DiscountType.valueOf(req.getDiscountType().toUpperCase()).toString())
                .discountValue(req.getDiscountValue())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .status(String.valueOf(PromotionStatus.ACTIVE))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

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

    // 🔍 New Dynamic Search
    @Override
    public ServiceResult<Page<Promotion>> searchPromotion(Pageable pageable,
                                                          String promoCode,
                                                          String name,
                                                          String discountType,
                                                          String status,
                                                          LocalDate startDate,
                                                          LocalDate endDate) {

        StringBuilder sql = new StringBuilder("SELECT p FROM Promotion p WHERE p.isDeleted = false");
        Map<String, Object> params = new HashMap<>();

        if (promoCode != null && !promoCode.isBlank()) {
            sql.append(" AND LOWER(p.promoCode) LIKE LOWER(CONCAT('%', :promoCode, '%'))");
            params.put("promoCode", promoCode);
        }

        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))");
            params.put("name", name);
        }

        if (discountType != null && !discountType.isBlank()) {
            sql.append(" AND LOWER(p.discountType) = LOWER(:discountType)");
            params.put("discountType", discountType);
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND LOWER(p.status) = LOWER(:status)");
            params.put("status", status);
        }

        if (startDate != null && endDate != null) {
            sql.append(" AND p.startDate >= :startDate AND p.endDate <= :endDate");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        }

        sql.append(" ORDER BY p.createdAt DESC");

        Query query = entityManager.createQuery(sql.toString(), Promotion.class);
        params.forEach(query::setParameter);

        int total = query.getResultList().size();
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        var results = query.getResultList();
        var page = new PageImpl<>(results, pageable, total);

        if (results.isEmpty()) throw new NotFound("Không tìm thấy Promotion phù hợp");
        return ServiceResult.success(page, "Tìm kiếm Promotion thành công");
    }
}
