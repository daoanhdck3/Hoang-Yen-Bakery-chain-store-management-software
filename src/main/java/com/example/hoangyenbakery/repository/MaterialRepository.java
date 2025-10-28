package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    boolean existsByMaterialNameIgnoreCase(String materialName);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false")
    Page<Material> findAllActive(Pageable pageable);

    @Query("SELECT m FROM Material m WHERE m.materialId = :id AND m.isDeleted = false")
    Optional<Material> findActiveById(@Param("id") Long id);

    @Query("SELECT m FROM Material m WHERE LOWER(m.materialName) LIKE LOWER(CONCAT('%', :name, '%')) AND m.isDeleted = false")
    List<Material> searchByName(@Param("name") String name);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.status = :status")
    List<Material> findByStatus(@Param("status") String status);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.status = :status AND m.quantity > :quantity")
    List<Material> findByStatusAndQuantity(@Param("status") String status, @Param("quantity") BigDecimal quantity);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.quantity < m.minStockLevel")
    List<Material> findLowStockMaterials();

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.createdAt BETWEEN :start AND :end")
    List<Material> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
