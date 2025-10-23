package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.repository.MaterialRepository;
import com.example.hoangyenbakery.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MaterialServiceImpl implements MaterialService {

    @Autowired
    private MaterialRepository materialRepository;

    @Override
    public List<Material> getAllMaterials() {
        return materialRepository.findAll();
    }

    @Override
    public Optional<Material> getMaterialById(Long materialId) {
        return materialRepository.findById(materialId);
    }

    @Override
    public Material addMaterial(Material material) {
        return materialRepository.save(material);
    }

    @Override
    public Material updateMaterial(Long materialId, Material materialDetails) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found"));
        material.setMaterialName(materialDetails.getMaterialName());
        material.setCategory_id(materialDetails.getCategory_id());
        material.setImageSource(materialDetails.getImageSource());
        material.setUnitOfMeasure(materialDetails.getUnitOfMeasure());
        material.setQuantity(materialDetails.getQuantity());
        material.setMinStockLevel(materialDetails.getMinStockLevel());
        material.setShelfLifeDays(materialDetails.getShelfLifeDays());
        material.setUnitCost(materialDetails.getUnitCost());
        material.setStatus(materialDetails.getStatus());
        material.setUpdatedAt(materialDetails.getUpdatedAt());
        return materialRepository.save(material);
    }

    @Override
    public void deleteMaterial(Long materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found"));
        material.setIsDeleted(true);
        materialRepository.save(material);
    }

    @Override
    public List<Material> searchMaterialsByName(String name) {
        return materialRepository.findByMaterialNameContainingIgnoreCase(name);
    }

//    @Override
//    public List<Material> getMaterialsByCategory(Long categoryId) {
//        return materialRepository.findByCategory_id(categoryId);
//    }

    @Override
    public List<Material> getMaterialsByStatus(String status) {
        return materialRepository.findByStatus(status);
    }

    @Override
    public List<Material> getMaterialsByStatusAndQuantity(String status, BigDecimal quantity) {
        return materialRepository.findByStatusAndQuantityGreaterThan(status, quantity);
    }

    @Override
    public List<Material> getAvailableMaterials() {
        return materialRepository.findByIsDeletedFalse();
    }

    @Override
    public List<Material> getMaterialsCreatedAfter(LocalDateTime createdAt) {
        return materialRepository.findByCreatedAtAfter(createdAt);
    }

    @Override
    public List<Material> getMaterialsCreatedBetween(LocalDateTime start, LocalDateTime end) {
        return materialRepository.findByCreatedAtBetween(start, end);
    }

    @Override
    public List<Material> getMaterialsByStockLevel(BigDecimal quantity, BigDecimal minStockLevel) {
        return materialRepository.findByQuantityGreaterThanAndMinStockLevelGreaterThan(quantity, minStockLevel);
    }
}
