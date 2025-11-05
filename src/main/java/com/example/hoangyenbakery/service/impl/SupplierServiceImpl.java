package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.request.CreateSupplierReq;
import com.example.hoangyenbakery.entity.dto.request.SearchDateReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateSupplierReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.SupplierRepository;
import com.example.hoangyenbakery.service.SupplierService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final GeneralService generalService;
    private final EntityManager entityManager;

    @Override
    public ServiceResult<Page<Supplier>> getAllSuppliers(Pageable pageable) {
        Page<Supplier> suppliers = supplierRepository.findAllActive(pageable);
        return ServiceResult.success(suppliers, "Fetched active suppliers successfully");
    }

    @Override
    public ServiceResult<Supplier> getSupplierById(Long id) {
        if (id == null || id <= 0)
            throw new RequestNullException("Supplier ID cannot be null or invalid");

        Supplier supplier = supplierRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Supplier not found or deleted with ID: " + id));

        return ServiceResult.success(supplier, "Fetched supplier successfully");
    }

    @Override
    public ServiceResult<Supplier> createSupplier(CreateSupplierReq supplierReq) {
        if (supplierReq == null)
            throw new RequestNullException("Supplier data cannot be null");
        if (supplierReq.getSupplierName() == null || supplierReq.getSupplierName().trim().isEmpty())
            throw new RequestNullException("Supplier name is required");

        if (supplierRepository.existsBySupplierName(supplierReq.getSupplierName()))
            throw new ResourceExistException("Supplier already exists: " + supplierReq.getSupplierName());

        Supplier supplier = Supplier.builder()
                .supplierCode(generalService.generateSupCode())
                .supplierName(supplierReq.getSupplierName())
                .address(supplierReq.getAddress())
                .contactNumber(supplierReq.getContactNumber())
                .email(supplierReq.getEmail())
                .startDate(supplierReq.getStartDate())
                .endDate(supplierReq.getEndDate())
                .isCurrent(true)
                .createdDate(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getUsername())
                .isDeleted(false)
                .build();

        supplierRepository.save(supplier);
        return ServiceResult.success(supplier, "Supplier created successfully");
    }

    @Override
    public ServiceResult<Supplier> updateSupplier(Long id, UpdateSupplierReq supplier) {
        Supplier existing = supplierRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Supplier not found with ID: " + id));

        if (supplier.getSupplierName() != null && !supplier.getSupplierName().trim().isEmpty()) {
            existing.setSupplierName(supplier.getSupplierName());
        }

        if (supplier.getAddress() != null && !supplier.getAddress().trim().isEmpty())
            existing.setAddress(supplier.getAddress());

        if (supplier.getContactNumber() != null && !supplier.getContactNumber().trim().isEmpty())
            existing.setContactNumber(supplier.getContactNumber());

        if (supplier.getEmail() != null && !supplier.getEmail().trim().isEmpty())
            existing.setEmail(supplier.getEmail());

        if (supplier.getStartDate() != null)
            existing.setStartDate(supplier.getStartDate());

        if (supplier.getEndDate() != null)
            existing.setEndDate(supplier.getEndDate());

        existing.setModifiedDate(LocalDateTime.now());
        Supplier updated = supplierRepository.save(existing);

        return ServiceResult.success(updated, "Supplier updated successfully");
    }

    @Override
    public ServiceResult<String> deleteSupplier(Long id) {
        Supplier existing = supplierRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Supplier not found or already deleted"));

        existing.setIsDeleted(true);
        existing.setModifiedDate(LocalDateTime.now());
        supplierRepository.save(existing);

        return ServiceResult.success("Supplier deleted successfully", "Success");
    }

    @Override
    public ServiceResult<Page<Supplier>> searchSupplier(Pageable pageable, String supplierCode,
                                                        String supplierName, String address, String contactNumber,
                                                        String email, SearchDateReq searchDateReq) {
        StringBuilder sql = new StringBuilder("SELECT * FROM supplier s WHERE s.is_deleted = false");
        Map<String, Object> params = new HashMap<>();

        if (supplierCode != null && !supplierCode.isBlank()) {
            sql.append(" AND LOWER(s.supplier_code) LIKE LOWER(CONCAT('%', :supplierCode, '%'))");
            params.put("supplierCode", supplierCode);
        }
        if (supplierName != null && !supplierName.isBlank()) {
            sql.append(" AND LOWER(s.supplier_name) LIKE LOWER(CONCAT('%', :supplierName, '%'))");
            params.put("supplierName", supplierName);
        }
        if (address != null && !address.isBlank()) {
            sql.append(" AND LOWER(s.address) LIKE LOWER(CONCAT('%', :address, '%'))");
            params.put("address", address);
        }
        if (contactNumber != null && !contactNumber.isBlank()) {
            sql.append(" AND LOWER(s.contactNumber) LIKE LOWER(CONCAT('%', :contactNumber, '%'))");
            params.put("contactNumber", contactNumber);
        }
        if (email != null && !email.isBlank()) {
            sql.append(" AND LOWER(s.email) LIKE LOWER(CONCAT('%', :email, '%'))");
            params.put("email", email);
        }
        if (searchDateReq != null) {
            if (searchDateReq.getStartDate() != null) {
                sql.append(" AND s.created_date >= :startDate");
                params.put("startDate", searchDateReq.getStartDate().atStartOfDay());
            }
            if (searchDateReq.getEndDate() != null) {
                sql.append(" AND s.created_date <= :endDate");
                params.put("endDate", searchDateReq.getEndDate().atTime(23, 59, 59));
            }
        }


        Query query = entityManager.createNativeQuery(sql.toString(), Supplier.class);
        params.forEach(query::setParameter);

        List<Supplier> supplierList = query.getResultList();
        Page<Supplier> result = new PageImpl<>(supplierList,pageable,supplierList.size());

        return ServiceResult.success(result, "Supplier searched successfully");
    }
}
