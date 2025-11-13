package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.request.CreatePromotionRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.PromotionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    // Get all promotions
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllPromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<?> result = promotionService.getAllPromotions(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // 🔍 Dynamic search
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> searchPromotions(
            @RequestParam(required = false) String promoCode,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String discountType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = promotionService.searchPromotion(
                PageRequest.of(page, size), promoCode, name, discountType, status, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getPromotionById(@PathVariable Long id) {
        ServiceResult<?> result = promotionService.getPromotionById(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addPromotion(@RequestBody CreatePromotionRequest promotion) {
        ServiceResult<?> result = promotionService.addPromotion(promotion);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updatePromotion(@PathVariable Long id, @RequestBody Promotion promotion) {
        ServiceResult<?> result = promotionService.updatePromotion(id, promotion);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePromotion(@PathVariable Long id) {
        ServiceResult<?> result = promotionService.deletePromotion(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<?>> getActivePromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<?> result = promotionService.getActivePromotions(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
