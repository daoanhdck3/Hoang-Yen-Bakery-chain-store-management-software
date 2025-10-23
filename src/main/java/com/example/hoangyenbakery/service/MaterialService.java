package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Material;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MaterialService {

    List<Material> getAllMaterials();

    Optional<Material> getMaterialById(Long materialId);

    Material addMaterial(Material material);

    Material updateMaterial(Long materialId, Material materialDetails);

    void deleteMaterial(Long materialId);

    List<Material> searchMaterialsByName(String name);

//    List<Material> getMaterialsByCategory(Long categoryId);

    List<Material> getMaterialsByStatus(String status);

    List<Material> getMaterialsByStatusAndQuantity(String status, BigDecimal quantity);

    List<Material> getAvailableMaterials();

    List<Material> getMaterialsCreatedAfter(LocalDateTime createdAt);

    List<Material> getMaterialsCreatedBetween(LocalDateTime start, LocalDateTime end);

    List<Material> getMaterialsByStockLevel(BigDecimal quantity, BigDecimal minStockLevel);
}
