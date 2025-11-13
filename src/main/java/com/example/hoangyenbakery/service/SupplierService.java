package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.request.CreateSupplierReq;
import com.example.hoangyenbakery.entity.dto.request.SearchDateReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateSupplierReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierService {
    ServiceResult<Page<Supplier>> getAllSuppliers(Pageable pageable);
    ServiceResult<Supplier> getSupplierById(Long id);
    ServiceResult<Supplier> createSupplier(CreateSupplierReq supplier);
    ServiceResult<Supplier> updateSupplier(Long id, UpdateSupplierReq supplier);
    ServiceResult<String> deleteSupplier(Long id);
    ServiceResult<Page<Supplier>> searchSupplier(Pageable pageable, String supplierCode,
                                                 String supplierName, String address, String contactNumber,
                                                 String email, SearchDateReq  searchDateReq);
}
