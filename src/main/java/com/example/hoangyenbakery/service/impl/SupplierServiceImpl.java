package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.SupplierRepository;
import com.example.hoangyenbakery.service.SupplierService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Override
    public Page<Supplier> getAllSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }

    @Override
    public Supplier getSupplierById(Long id) {
        if (id == null || id <= 0)
            throw new RequestNullException("Supplier ID cannot be null or invalid");
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFound("Supplier not found with ID: " + id));
    }

    @Override
    public Supplier createSupplier(Supplier supplier) {
        if (supplier == null)
            throw new RequestNullException("Supplier data cannot be null");
        if (supplier.getSupplierName() == null || supplier.getSupplierName().trim().isEmpty())
            throw new RequestNullException("Supplier name is required");

        if (supplierRepository.existsBySupplierName(supplier.getSupplierName()))
            throw new ResourceExistException("Supplier already exists: " + supplier.getSupplierName());

        supplier.setCreatedDate(LocalDateTime.now());
        supplier.setModifiedDate(LocalDateTime.now());
        supplier.setIsDeleted(false);
        supplier.setIsCurrent(true);
        return supplierRepository.save(supplier);
    }

    @Override
    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existing = getSupplierById(id);

        if (supplier.getSupplierName() != null && !supplier.getSupplierName().trim().isEmpty()) {
            if (!supplier.getSupplierName().equalsIgnoreCase(existing.getSupplierName()) &&
                    supplierRepository.existsBySupplierName(supplier.getSupplierName())) {
                throw new ResourceExistException("Supplier name already exists: " + supplier.getSupplierName());
            }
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
        return supplierRepository.save(existing);
    }
}
