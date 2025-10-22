package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.repository.SupplierRepository;
import com.example.hoangyenbakery.service.SupplierService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id " + id));
    }

    @Override
    public Supplier createSupplier(Supplier supplier) {
        if (supplierRepository.existsBySupplierName(supplier.getSupplierName())) {
            throw new RuntimeException("Supplier already exists with name: " + supplier.getSupplierName());
        }
        return supplierRepository.save(supplier);
    }

    @Override
    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existing = getSupplierById(id);

        // Kiểm tra và cập nhật các trường thông tin của nhà cung cấp
        if (supplier.getSupplierName() != null && !supplier.getSupplierName().isEmpty()) {
            existing.setSupplierName(supplier.getSupplierName());
        }

        if (supplier.getSupplierName() != null && !supplier.getSupplierName().isEmpty()) {
            existing.setSupplierName(supplier.getSupplierName());
        }

        if (supplier.getContactNumber() != null && !supplier.getContactNumber().isEmpty()) {
            existing.setContactNumber(supplier.getContactNumber());
        }
        if (supplier.getEmail() != null && !supplier.getEmail().isEmpty()) {
            existing.setEmail(supplier.getEmail());
        }

        if (supplier.getAddress() != null && !supplier.getAddress().isEmpty()) {
            existing.setAddress(supplier.getAddress());
        }

        if (supplier.getStartDate() != null) {
            existing.setStartDate(supplier.getStartDate());
        }

        if (supplier.getEndDate() != null) {
            existing.setEndDate(supplier.getEndDate());
        }
        return supplierRepository.save(existing);
    }
}
