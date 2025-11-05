package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Promotion;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.PromotionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    // Get all promotions (paginated)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllPromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = promotionService.getAllPromotions(PageRequest.of(page, size));
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get promotion by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getPromotionById(@PathVariable Long id) {
        ServiceResult<?> result = promotionService.getPromotionById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Create promotion
    @PostMapping
    public ResponseEntity<ApiResponse<?>> addPromotion(@RequestBody Promotion promotion) {
        ServiceResult<?> result = promotionService.addPromotion(promotion);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    // Update promotion
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updatePromotion(@PathVariable Long id, @RequestBody Promotion promotion) {
        ServiceResult<?> result = promotionService.updatePromotion(id, promotion);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePromotion(@PathVariable Long id) {
        ServiceResult<?> result = promotionService.deletePromotion(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get currently active promotions
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<?>> getActivePromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = promotionService.getActivePromotions(PageRequest.of(page, size));
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
