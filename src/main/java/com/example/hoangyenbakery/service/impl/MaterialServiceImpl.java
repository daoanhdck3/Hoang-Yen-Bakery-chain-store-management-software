package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialRepository;
import com.example.hoangyenbakery.service.MaterialService;
import com.example.hoangyenbakery.utils.GeneralService;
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

    @Autowired
    private GeneralService generalService;
    ///TODO: kiem tra tu token owr getcurrent userr xem nguoi dung co dung role khong
    @Override
    public List<Material> getAllMaterials() {
        return materialRepository.findAll();
    }

    @Override
    public Material getMaterialById(Long materialId) {
        if (materialId == null || materialId <= 0)
            throw new RequestNullException("Invalid material ID");

        return materialRepository.findById(materialId)
                .orElseThrow(() -> new NotFound("No ingredient found with ID: " + materialId));
    }

    @Override
    public Material addMaterial(Material material) {
        if (material == null) {
            throw new RequestNullException("Material data cannot be null");
        }

        if (material.getMaterialName() == null || material.getMaterialName().trim().isEmpty()) {
            throw new RequestNullException("Material name cannot be empty");
        }

        if (material.getUnitOfMeasure() == null || material.getUnitOfMeasure().trim().isEmpty()) {
            throw new RequestNullException("Unit of measure cannot be empty");
        }

        if (material.getQuantity() == null || material.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Quantity must be greater than or equal to 0");
        }

        if (material.getUnitCost() == null || material.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Unit cost must be greater than or equal to 0");
        }

        if (material.getMinStockLevel() != null &&
                material.getMinStockLevel().compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Minimum stock level must be greater than or equal to 0");
        }

        if (material.getShelfLifeDays() != null && material.getShelfLifeDays() < 0) {
            throw new RequestNullException("Shelf life days must be greater than or equal to 0");
        }

        // Check for duplicate name (not deleted)
        boolean exists = materialRepository.findByMaterialNameContainingIgnoreCase(material.getMaterialName())
                .stream().anyMatch(m -> !m.getIsDeleted());
        if (exists) {
            throw new ResourceExistException("Material already exists in the system");
        }

        // Optionally record who created it
        var currentUser = generalService.getCurrentUser();
        System.out.println("Created by: " + currentUser.getUsername());

        material.setCreatedAt(LocalDateTime.now());
        material.setUpdatedAt(LocalDateTime.now());
        material.setIsDeleted(false);
        return materialRepository.save(material);
    }


    @Override
    public Material updateMaterial(Long materialId, Material materialDetails) {
        if (materialId == null || materialId <= 0) {
            throw new RequestNullException("Invalid material ID");
        }

        if (materialDetails == null) {
            throw new RequestNullException("Material details cannot be null");
        }

        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new NotFound("Material not found with ID: " + materialId));

        // Validate update data
        if (materialDetails.getMaterialName() == null || materialDetails.getMaterialName().trim().isEmpty()) {
            throw new RequestNullException("Material name cannot be empty");
        }

        if (materialDetails.getUnitOfMeasure() == null || materialDetails.getUnitOfMeasure().trim().isEmpty()) {
            throw new RequestNullException("Unit of measure cannot be empty");
        }

        if (materialDetails.getQuantity() == null || materialDetails.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Quantity must be greater than or equal to 0");
        }

        if (materialDetails.getUnitCost() == null || materialDetails.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Unit cost must be greater than or equal to 0");
        }

        // Update values
        material.setMaterialName(materialDetails.getMaterialName());
        material.setCategory_id(materialDetails.getCategory_id());
        material.setImageSource(materialDetails.getImageSource());
        material.setUnitOfMeasure(materialDetails.getUnitOfMeasure());
        material.setQuantity(materialDetails.getQuantity());
        material.setMinStockLevel(materialDetails.getMinStockLevel());
        material.setShelfLifeDays(materialDetails.getShelfLifeDays());
        material.setUnitCost(materialDetails.getUnitCost());
        material.setStatus(materialDetails.getStatus());
        material.setUpdatedAt(LocalDateTime.now());

        return materialRepository.save(material);
    }

    @Override
    public void deleteMaterial(Long materialId) {
        if (materialId == null || materialId <= 0) {
            throw new RequestNullException("Invalid material ID");
        }

        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new NotFound("No material found with ID: " + materialId));

        if (Boolean.TRUE.equals(material.getIsDeleted())) {
            throw new ResourceExistException("Material is already deleted");
        }

        material.setIsDeleted(true);
        material.setUpdatedAt(LocalDateTime.now());
        materialRepository.save(material);
    }

    public List<Material> searchMaterialsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new RequestNullException("Search keyword cannot be empty");
        }

        List<Material> materials = materialRepository.findByMaterialNameContainingIgnoreCase(name);
        if (materials.isEmpty()) {
            throw new NotFound("No materials found with name containing: " + name);
        }
        return materials;
    }

    @Override
    public List<Material> getMaterialsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new RequestNullException("Status cannot be empty");
        }
        return materialRepository.findByStatus(status);
    }

    public List<Material> getMaterialsByStatusAndQuantity(String status, BigDecimal quantity) {
        if (status == null || status.trim().isEmpty()) {
            throw new RequestNullException("Status cannot be empty");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Quantity must be greater than or equal to 0");
        }
        return materialRepository.findByStatusAndQuantityGreaterThan(status, quantity);
    }

    @Override
    public List<Material> getAvailableMaterials() {
        List<Material> list = materialRepository.findByIsDeletedFalse();
        if (list.isEmpty()) {
            throw new NotFound("No available materials found");
        }
        return list;
    }

    @Override
    public List<Material> getMaterialsCreatedAfter(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new RequestNullException("CreatedAt date cannot be null");
        }
        return materialRepository.findByCreatedAtAfter(createdAt);
    }

    @Override
    public List<Material> getMaterialsCreatedBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new RequestNullException("Start and end dates cannot be null");
        }
        if (start.isAfter(end)) {
            throw new RequestNullException("Start date cannot be after end date");
        }
        return materialRepository.findByCreatedAtBetween(start, end);
    }

    @Override
    public List<Material> getMaterialsByStockLevel(BigDecimal quantity, BigDecimal minStockLevel) {
        if (quantity == null || minStockLevel == null) {
            throw new RequestNullException("Quantity and minimum stock level cannot be null");
        }
        if (quantity.compareTo(BigDecimal.ZERO) < 0 || minStockLevel.compareTo(BigDecimal.ZERO) < 0) {
            throw new RequestNullException("Quantity and minimum stock level must be >= 0");
        }
        return materialRepository.findByQuantityGreaterThanAndMinStockLevelGreaterThan(quantity, minStockLevel);
    }
}
