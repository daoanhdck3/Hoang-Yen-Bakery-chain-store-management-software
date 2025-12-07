package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    Optional<OrderDetail> findByOrderIdAndProductIdAndIsDeletedFalse(Long orderId, Long productId);

    @Query("SELECT COALESCE(SUM(d.subtotal), 0) FROM OrderDetail d WHERE d.orderId = :orderId AND d.isDeleted = false")
    BigDecimal calculateTotalAmount(@Param("orderId") Long orderId);

    List<OrderDetail> findAllByOrderIdAndIsDeletedFalse(Long orderId);

    @Query("""
    SELECT COALESCE(SUM(d.quantity), 0)
    FROM OrderDetail d
    WHERE d.orderId = :orderId
      AND d.productId = :productId
      AND d.isDeleted = false
""")
    BigDecimal getCurrentQuantityInCart(
            @Param("orderId") Long orderId,
            @Param("productId") Long productId
    );
}
