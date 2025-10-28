package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierService {
    ServiceResult<Page<Supplier>> getAllSuppliers(Pageable pageable);
    ServiceResult<Supplier> getSupplierById(Long id);
    ServiceResult<Supplier> createSupplier(Supplier supplier);
    ServiceResult<Supplier> updateSupplier(Long id, Supplier supplier);
    ServiceResult<String> deleteSupplier(Long id);
}
