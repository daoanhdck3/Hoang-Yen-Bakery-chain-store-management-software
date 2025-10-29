package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialRepository;
import com.example.hoangyenbakery.service.MaterialService;
import com.example.hoangyenbakery.utils.GeneralService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepository materialRepository;
    private final GeneralService generalService;

    public MaterialServiceImpl(MaterialRepository materialRepository, GeneralService generalService) {
        this.materialRepository = materialRepository;
        this.generalService = generalService;
    }

    @Override
    public ServiceResult<Page<MaterialCountDto>> getAllMaterials(Pageable pageable) {
        Page<MaterialCountDto> materials = materialRepository.findAllActive(pageable);
        return ServiceResult.success(materials, "Fetched all active materials successfully");
    }

    @Override
    public ServiceResult<Material> getMaterialById(Long materialId) {
        if (materialId == null || materialId <= 0)
            throw new RequestNullException("Invalid material ID");

        Material material = materialRepository.findActiveById(materialId)
                .orElseThrow(() -> new NotFound("Material not found or deleted with ID: " + materialId));

        return ServiceResult.success(material, "Fetched material successfully");
    }
    @Override
    public ServiceResult<Page<Material>> getMaterialByMaterialCode(String materialCode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Material> materials = materialRepository.findByIsDeletedIsFalseAndMaterialCode(materialCode, pageable);
        return ServiceResult.success(materials, "Fetched material successfully");
    }

    @Override
    public ServiceResult<Material> addMaterial(Material material) {
        if (material == null)
            throw new RequestNullException("Material data cannot be null");
        if (material.getMaterialName() == null || material.getMaterialName().trim().isEmpty())
            throw new RequestNullException("Material name cannot be empty");

        if (materialRepository.existsByMaterialNameIgnoreCase(material.getMaterialName()))
            throw new ResourceExistException("Material already exists: " + material.getMaterialName());

        var currentUser = generalService.getCurrentUser();
        System.out.println("Created by: " + currentUser.getUsername());

        material.setCreatedAt(LocalDateTime.now());
        material.setUpdatedAt(LocalDateTime.now());
        material.setIsDeleted(false);
        Material saved = materialRepository.save(material);
        return ServiceResult.success(saved, "Material created successfully");
    }

    @Override
    public ServiceResult<Material> updateMaterial(Long materialId, Material details) {
        Material existing = materialRepository.findActiveById(materialId)
                .orElseThrow(() -> new NotFound("Material not found with ID: " + materialId));

        if (details.getMaterialName() != null && !details.getMaterialName().trim().isEmpty()) {
            if (!details.getMaterialName().equalsIgnoreCase(existing.getMaterialName()) &&
                    materialRepository.existsByMaterialNameIgnoreCase(details.getMaterialName())) {
                throw new ResourceExistException("Material name already exists");
            }
            existing.setMaterialName(details.getMaterialName());
        }

        existing.setCategoryId(details.getCategoryId());
        existing.setImageSource(details.getImageSource());
        existing.setUnitOfMeasure(details.getUnitOfMeasure());
        existing.setQuantity(details.getQuantity());
        existing.setMinStockLevel(details.getMinStockLevel());
        existing.setShelfLifeDays(details.getShelfLifeDays());
        existing.setUnitCost(details.getUnitCost());
        existing.setStatus(details.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());

        Material updated = materialRepository.save(existing);
        return ServiceResult.success(updated, "Material updated successfully");
    }

    @Override
    public ServiceResult<String> deleteMaterial(Long materialId) {
        Material material = materialRepository.findActiveById(materialId)
                .orElseThrow(() -> new NotFound("Material not found or already deleted"));
        material.setIsDeleted(true);
        material.setUpdatedAt(LocalDateTime.now());
        materialRepository.save(material);
        return ServiceResult.success("Material deleted successfully", "Success");
    }

    @Override
    public ServiceResult<List<Material>> searchMaterialsByName(String name) {
        List<Material> list = materialRepository.searchByName(name);
        if (list.isEmpty()) throw new NotFound("No materials found with name: " + name);
        return ServiceResult.success(list, "Fetched materials successfully");
    }

    @Override
    public ServiceResult<List<Material>> getMaterialsByStatus(String status) {
        List<Material> list = materialRepository.findByStatus(status);
        return ServiceResult.success(list, "Fetched materials by status successfully");
    }

    @Override
    public ServiceResult<List<Material>> getMaterialsByStatusAndQuantity(String status, BigDecimal quantity) {
        List<Material> list = materialRepository.findByStatusAndQuantity(status, quantity);
        return ServiceResult.success(list, "Fetched materials by status & quantity successfully");
    }

    @Override
    public ServiceResult<List<Material>> getLowStockMaterials() {
        List<Material> list = materialRepository.findLowStockMaterials();
        return ServiceResult.success(list, "Fetched low-stock materials successfully");
    }

    @Override
    public ServiceResult<List<Material>> getMaterialsCreatedBetween(LocalDateTime start, LocalDateTime end) {
        List<Material> list = materialRepository.findByCreatedAtBetween(start, end);
        return ServiceResult.success(list, "Fetched materials by date range successfully");
    }
}
