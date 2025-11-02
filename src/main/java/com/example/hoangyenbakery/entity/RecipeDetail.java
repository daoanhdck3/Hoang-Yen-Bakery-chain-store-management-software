package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "recipe_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recipe_detail_id")
    private Long recipeDetailId;

    @SuppressWarnings("không dùng nữa nhé")
    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "recipe_id")
    private Long recipeId;

    @Column(name = "quantity_required", precision = 15, scale = 2, nullable = false)
    private BigDecimal quantityRequired;

    @Column(nullable = false, length = 50)
    private String unit;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "material_code")
    private String materialCode;
}

