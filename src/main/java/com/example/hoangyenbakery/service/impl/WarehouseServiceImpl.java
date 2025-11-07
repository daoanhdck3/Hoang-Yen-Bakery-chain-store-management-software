package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.OrderDetail;
import com.example.hoangyenbakery.entity.Warehouse;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.OrderDetailRepository;
import com.example.hoangyenbakery.repository.OrderRepository;
import com.example.hoangyenbakery.repository.WarehouseRepository;
import com.example.hoangyenbakery.service.WarehouseService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.example.hoangyenbakery.entity.enums.OrderStatus.DONE;

@Service
@AllArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    @Override
    @Transactional
    public Boolean updateWarehouseByOrderId(Long orderId){
        if(orderId == null)
            throw new RequestNullException("orderId is null");
        Order order = orderRepository.findByOrderIdAndStatus(orderId, String.valueOf(DONE)).orElse(null);
        if(order == null)
            throw new RequestNullException("order is null");
        List<OrderDetail> orderDetails = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(orderId);
        if(orderDetails.isEmpty())
            throw new RequestNullException("orderDetail is empty");

        for (OrderDetail detail : orderDetails) {
            Warehouse warehouse = warehouseRepository
                    .findByBranchIdAndProductIdAndIsDeletedFalse(order.getBranchId(), detail.getProductId())
                    .orElseThrow(() -> new RequestNullException(
                            "No warehouse record found for productId " + detail.getProductId() +
                                    " in branchId " + order.getBranchId()));

            // You should have a quantity field in warehouse (e.g. stockQuantity)
            BigDecimal currentStock = warehouse.getQuantity();
            if (currentStock == null) currentStock = BigDecimal.ZERO;

            // Ensure warehouse has enough stock
            if (currentStock.compareTo(detail.getQuantity()) < 0) {
                throw new RequestNullException("Not enough stock for productId " + detail.getProductId());
            }

            // 4️⃣ Subtract quantity
            warehouse.setQuantity(currentStock.subtract(detail.getQuantity()));
            warehouse.setModifiedDate(LocalDateTime.now());
            warehouse.setModifiedBy("SYSTEM"); // or order.getCustomerId()

            warehouseRepository.save(warehouse);
        }

        return true;
    }
}
