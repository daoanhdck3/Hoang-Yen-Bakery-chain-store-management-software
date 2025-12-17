package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MaterialService {
    ServiceResult<Page<MaterialCountDto>> getAllMaterials(Pageable pageable);
    ServiceResult<Material> getMaterialById(Long materialId);
    ServiceResult<Page<Material>> getMaterialByMaterialCode(String materialCode, int page, int size);
    ServiceResult<Material> addMaterial(CreateMaterialReq material);
    ServiceResult<Material> updateMaterial(Long materialId, Material materialDetails);
    ServiceResult<String> deleteMaterial(Long materialId);

    ServiceResult<List<MaterialCountDto>> searchMaterialsByName(String name);
    ServiceResult<List<Material>> getMaterialsByStatus(String status);
    ServiceResult<List<Material>> getMaterialsByStatusAndQuantity(String status, BigDecimal quantity);
    ServiceResult<List<Material>> getLowStockMaterials();
    ServiceResult<List<Material>> getMaterialsCreatedBetween(LocalDateTime start, LocalDateTime end);
    ServiceResult<List<Material>> updateQuantityMaterial(Map<String, BigDecimal> realQuantityMaterial);
}
