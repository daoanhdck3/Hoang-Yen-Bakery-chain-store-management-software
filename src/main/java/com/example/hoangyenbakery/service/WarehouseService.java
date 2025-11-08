package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.warehouse.WarehouseRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;

import java.util.List;

public interface WarehouseService {
    Boolean updateWarehouseByOrderId(Long orderId);
    ServiceResult<?> addProductsToWarehouse(List<WarehouseRequest> requests);
    ServiceResult<?> updateWarehouse(WarehouseRequest request);
}
