package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialCodeRepository;
import com.example.hoangyenbakery.service.MaterialCodeService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MaterialCodeServiceImpl implements MaterialCodeService {

    private final MaterialCodeRepository repository;
    private final GeneralService generalService;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ServiceResult<Page<MaterialCode>> getAll(Pageable pageable) {
        Page<MaterialCode> list = repository.findAllActive(pageable);
        return ServiceResult.success(list, "Fetched all material codes successfully");
    }

    @Override
    public ServiceResult<MaterialCode> getById(Long id) {
        if (id == null || id <= 0)
            throw new RequestNullException("Invalid ID");

        MaterialCode code = repository.findActiveById(id)
                .orElseThrow(() -> new NotFound("MaterialCode not found with ID: " + id));
        return ServiceResult.success(code, "Fetched material code successfully");
    }

    @Override
    public ServiceResult<MaterialCode> add(CreateMaterialCodeReq materialCodeReq) {
        if (materialCodeReq == null)
            throw new RequestNullException("MaterialCode cannot be null");

        if (repository.existsByMaterialNameIgnoreCase(materialCodeReq.getMaterialName()))
            throw new ResourceExistException("Material name already exists: " + materialCodeReq.getMaterialName());

        MaterialCode materialCode = MaterialCode.builder()
                .materialCode(generalService.generateMaterialCode())
                .materialName(materialCodeReq.getMaterialName())
                .description(materialCodeReq.getDescription())
                .minValue(materialCodeReq.getMinValue())
                .uom(materialCodeReq.getUom())
                .createdAt(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getUsername())
                .isDeleted(false)
                .build();

        MaterialCode saved = repository.save(materialCode);
        return ServiceResult.success(saved, "MaterialCode created successfully");
    }

    @Override
    public ServiceResult<MaterialCode> update(Long id, UpdateMaterialCodeReq materialCodeReq) {
        MaterialCode existing = repository.findActiveById(id)
                .orElseThrow(() -> new NotFound("MaterialCode not found with ID: " + id));

        existing.setMaterialName(materialCodeReq.getMaterialName());
        existing.setDescription(materialCodeReq.getDescription());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setUpdatedBy(generalService.getCurrentUser().getUsername());

        MaterialCode updated = repository.save(existing);
        return ServiceResult.success(updated, "MaterialCode updated successfully");
    }

    @Override
    public ServiceResult<String> delete(Long id) {
        MaterialCode code = repository.findActiveById(id)
                .orElseThrow(() -> new NotFound("MaterialCode not found or already deleted"));
        code.setIsDeleted(true);
        code.setUpdatedAt(LocalDateTime.now());
        repository.save(code);
        return ServiceResult.success("Deleted successfully", "Success");
    }

    @Override
    public ServiceResult<List<MaterialCode>> searchByName(String name) {
        List<MaterialCode> list = repository.searchByName(name);
        if (list.isEmpty()) throw new NotFound("No MaterialCode found with name: " + name);
        return ServiceResult.success(list, "Fetched material codes successfully");
    }

    @Override
    public ServiceResult<List<MaterialCode>> getCreatedBetween(LocalDateTime start, LocalDateTime end) {
        List<MaterialCode> list = repository.findByCreatedBetween(start, end);
        return ServiceResult.success(list, "Fetched by date range successfully");
    }

    @Override
    public ServiceResult<MaterialCode> findByMaterialCode(String materialCode) {
        MaterialCode result = repository.findByIsDeletedIsFalseAndMaterialCode(materialCode).orElseThrow(() -> new NotFound("Not Found Material"));
        return  ServiceResult.success(result, "Fetched material code successfully");
    }

    // 🔍 Dynamic Search (like searchSupplier)
    @Override
    public ServiceResult<Page<MaterialCode>> searchMaterialCode(
            Pageable pageable,
            String materialCode,
            String materialName,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        StringBuilder sql = new StringBuilder("SELECT m FROM MaterialCode m WHERE m.isDeleted = false");
        Map<String, Object> params = new HashMap<>();

        if (materialCode != null && !materialCode.isBlank()) {
            sql.append(" AND LOWER(m.materialCode) LIKE LOWER(CONCAT('%', :materialCode, '%'))");
            params.put("materialCode", materialCode);
        }

        if (materialName != null && !materialName.isBlank()) {
            sql.append(" AND LOWER(m.materialName) LIKE LOWER(CONCAT('%', :materialName, '%'))");
            params.put("materialName", materialName);
        }

        if (startDate != null && endDate != null) {
            sql.append(" AND m.createdAt BETWEEN :startDate AND :endDate");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        }

        sql.append(" ORDER BY m.createdAt DESC");

        Query query = entityManager.createQuery(sql.toString(), MaterialCode.class);
        params.forEach(query::setParameter);

        int total = query.getResultList().size();
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<MaterialCode> results = query.getResultList();
        Page<MaterialCode> page = new PageImpl<>(results, pageable, total);

        if (results.isEmpty()) throw new NotFound("Không tìm thấy material code phù hợp với điều kiện tìm kiếm");
        return ServiceResult.success(page, "Tìm kiếm MaterialCode thành công");
    }
}
