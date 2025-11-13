package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface MaterialCodeService {

    ServiceResult<Page<MaterialCode>> getAll(Pageable pageable);

    ServiceResult<MaterialCode> getById(Long id);
    ServiceResult<MaterialCode> add(CreateMaterialCodeReq materialCode);
    ServiceResult<MaterialCode> update(Long id, UpdateMaterialCodeReq details);
    ServiceResult<String> delete(Long id);

    ServiceResult<List<MaterialCode>> searchByName(String name);

    ServiceResult<List<MaterialCode>> getCreatedBetween(LocalDateTime start, LocalDateTime end);
    ServiceResult<MaterialCode> findByMaterialCode(String materialCode);

    // New Dynamic Search
    ServiceResult<Page<MaterialCode>> searchMaterialCode(Pageable pageable,
                                                         String materialCode,
                                                         String materialName,
                                                         LocalDateTime startDate,
                                                         LocalDateTime endDate);
}
