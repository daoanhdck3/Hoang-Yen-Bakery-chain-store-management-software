package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.MaterialStatus;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialCategoryRepository;
import com.example.hoangyenbakery.repository.MaterialRepository;
import com.example.hoangyenbakery.repository.SupplierRepository;
import com.example.hoangyenbakery.service.MaterialService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepository materialRepository;
    private final GeneralService generalService;
    private final SupplierRepository supplierRepository;
    private final MaterialCategoryRepository materialCategoryRepository;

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
        Page<Material> materials = materialRepository.findByIsDeletedIsFalseAndMaterialCodeAndQuantityGreaterThan(materialCode,BigDecimal.ZERO, pageable);
        return ServiceResult.success(materials, "Fetched material successfully");
    }

    @Override
    public ServiceResult<Material> addMaterial(CreateMaterialReq material) {
        if (material == null)
            throw new RequestNullException("Material data cannot be null");
        if (material.getMaterialName() == null || material.getMaterialName().trim().isEmpty())
            throw new RequestNullException("Material name cannot be empty");

        Supplier supplier = supplierRepository.findActiveById(material.getSupplierId())
                .orElseThrow(() -> new NotFound("Supplier not found with ID: " + material.getSupplierId()));

        MaterialCategory materialCategory = materialCategoryRepository.findActiveById(material.getCategoryId())
                .orElseThrow(() -> new NotFound("Category not found with ID: " + material.getCategoryId()));

        Material materialSave = Material.builder()
                .materialName(material.getMaterialName())
                .categoryId(material.getCategoryId())
                .imageSource(material.getImageSource())
                .unitOfMeasure(material.getUnitOfMeasure())
                .quantity(material.getQuantity())
                .quantityImport(material.getQuantity())
                .minStockLevel(material.getMinStockLevel())
                .shelfLifeDays(material.getShelfLifeDays())
                .unitCost(material.getUnitCost())
                .status(MaterialStatus.AVAILABLE.toString())
                .createdAt(LocalDateTime.now())
                .materialCode(material.getMaterialCode())
                .supplierId(material.getSupplierId())
                .supplierName(supplier.getSupplierName())
                .categoryName(materialCategory.getCategoryName())
                .build();

        Material saved = materialRepository.save(materialSave);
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
        //existing.setQuantity(details.getQuantity());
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
    public ServiceResult<List<MaterialCountDto>> searchMaterialsByName(String name) {
        List<MaterialCountDto> list = materialRepository.searchByName(name);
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

    @Override
    @Transactional
    public ServiceResult<List<Material>> updateQuantityMaterial(
            Map<String, BigDecimal> realQuantityMaterial) {

        List<Material> listSave = new ArrayList<>();

        for (Map.Entry<String, BigDecimal> entry : realQuantityMaterial.entrySet()) {

            String materialCode = entry.getKey();
            BigDecimal realQuantity = entry.getValue();

            if (realQuantity == null || realQuantity.compareTo(BigDecimal.ZERO) < 0) {
                continue;
            }

            List<Material> materials =
                    materialRepository
                            .findAllByIsDeletedIsFalseAndStatusAndMaterialCodeAndQuantityGreaterThanOrderByMaterialIdAsc(
                                    MaterialStatus.AVAILABLE.toString(),
                                    materialCode,
                                    BigDecimal.ZERO
                            );

            if (materials.isEmpty()) {
                continue;
            }

            // Tính tổng tồn hiện tại
            BigDecimal totalCurrent = materials.stream()
                    .map(Material::getQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalCurrent.compareTo(realQuantity) < 0) {
                throw new BadRequestException(
                        "Real quantity greater than current stock for materialCode: " + materialCode
                );
            }

            // Phân bổ lại quantity từ cuối → đầu
            BigDecimal remain = realQuantity;

            for (int i = materials.size() - 1; i >= 0; i--) {
                Material material = materials.get(i);
                BigDecimal currentQty = material.getQuantity();

                if (remain.compareTo(BigDecimal.ZERO) <= 0) {
                    material.setQuantity(BigDecimal.ZERO);
                } else if (currentQty.compareTo(remain) <= 0) {
                    material.setQuantity(currentQty);
                    remain = remain.subtract(currentQty);
                } else {
                    material.setQuantity(remain);
                    remain = BigDecimal.ZERO;
                }

                listSave.add(material);
            }
        }

        materialRepository.saveAll(listSave);
        return ServiceResult.success(listSave, "update material successfully");
    }

}
