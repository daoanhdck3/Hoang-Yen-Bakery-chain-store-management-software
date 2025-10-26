package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.InventoryThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryThresholdRepository extends JpaRepository<InventoryThreshold, Long> {
    Optional<InventoryThreshold> findByProductIdandWarehouseId(Long productId, Long warehouseId);

    List<InventoryThreshold> findByProductId(Long productId);

    List<InventoryThreshold> findByMaterialIdIn(List<Long> materialIds);

    @Modifying
    @Transactional
    @Query("UPDATE InventoryThreshold i SET i.warnningValue = :newWarnningValue WHERE i.id IN :ids")
    int updateWarningValueForProductByIds(@Param("ids") List<Long> ids,
                                          @Param("newWarnningValue") BigDecimal newwWarnningValue);

}
