package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByCustomerIdAndStatusAndIsDeletedFalse(Long customerId, String Status);

    Optional<Order> findByOrderIdAndStatus(Long orderId, String Status);
}
