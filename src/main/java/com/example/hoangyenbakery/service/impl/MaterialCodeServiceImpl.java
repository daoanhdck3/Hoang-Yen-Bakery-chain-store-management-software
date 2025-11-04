package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialCodeRepository;
import com.example.hoangyenbakery.service.MaterialCodeService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialCodeServiceImpl implements MaterialCodeService {

    private final MaterialCodeRepository repository;
    private final GeneralService generalService;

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
    public ServiceResult<MaterialCode> add(MaterialCode materialCode) {
        if (materialCode == null)
            throw new RequestNullException("MaterialCode cannot be null");

        if (repository.existsByMaterialCodeIgnoreCase(materialCode.getMaterialCode()))
            throw new ResourceExistException("Material code already exists: " + materialCode.getMaterialCode());

        if (repository.existsByMaterialNameIgnoreCase(materialCode.getMaterialName()))
            throw new ResourceExistException("Material name already exists: " + materialCode.getMaterialName());

        var currentUser = generalService.getCurrentUser();
        materialCode.setCreatedBy(currentUser.getUsername());
        materialCode.setCreatedAt(LocalDateTime.now());
        materialCode.setUpdatedAt(LocalDateTime.now());
        materialCode.setIsDeleted(false);

        MaterialCode saved = repository.save(materialCode);
        return ServiceResult.success(saved, "MaterialCode created successfully");
    }

    @Override
    public ServiceResult<MaterialCode> update(Long id, MaterialCode details) {
        MaterialCode existing = repository.findActiveById(id)
                .orElseThrow(() -> new NotFound("MaterialCode not found with ID: " + id));

        if (details.getMaterialCode() != null &&
                !details.getMaterialCode().equalsIgnoreCase(existing.getMaterialCode()) &&
                repository.existsByMaterialCodeIgnoreCase(details.getMaterialCode())) {
            throw new ResourceExistException("Material code already exists");
        }

        if (details.getMaterialName() != null &&
                !details.getMaterialName().equalsIgnoreCase(existing.getMaterialName()) &&
                repository.existsByMaterialNameIgnoreCase(details.getMaterialName())) {
            throw new ResourceExistException("Material name already exists");
        }

        existing.setMaterialCode(details.getMaterialCode());
        existing.setMaterialName(details.getMaterialName());
        existing.setDescription(details.getDescription());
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
}
