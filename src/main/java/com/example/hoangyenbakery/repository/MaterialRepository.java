package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    boolean existsByMaterialNameIgnoreCase(String materialName);

    @Query("""
            SELECT new com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto(
                m.materialCode,
                m.materialName,
                m.unitOfMeasure,
                SUM(m.quantity) 
            )
            FROM Material m
            WHERE m.isDeleted = false AND m.status = 'AVAILABLE'
            GROUP BY m.materialCode, m.materialName, m.unitOfMeasure
            """)
    Page<MaterialCountDto> findAllActive(Pageable pageable);

    Page<Material> findByIsDeletedIsFalseAndMaterialCodeAndQuantityGreaterThan(String materialCode,BigDecimal quantity,Pageable pageable);

    @Query("SELECT m FROM Material m WHERE m.materialId = :id AND m.isDeleted = false")
    Optional<Material> findActiveById(@Param("id") Long id);

    @Query("""
            SELECT new com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto(
                m.materialCode,
                m.materialName,
                m.unitOfMeasure,
                SUM(m.quantity) 
            )
            FROM Material m
            WHERE m.isDeleted = false AND m.status = 'AVAILABLE' And 
                        LOWER(m.materialName) LIKE LOWER(CONCAT('%', :name, '%'))
            GROUP BY m.materialCode, m.materialName, m.unitOfMeasure
            """)
    List<MaterialCountDto> searchByName(@Param("name") String name);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.status = :status")
    List<Material> findByStatus(@Param("status") String status);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.status = :status AND m.quantity > :quantity")
    List<Material> findByStatusAndQuantity(@Param("status") String status, @Param("quantity") BigDecimal quantity);

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.quantity < m.minStockLevel")
    List<Material> findLowStockMaterials();

    @Query("SELECT m FROM Material m WHERE m.isDeleted = false AND m.createdAt BETWEEN :start AND :end")
    List<Material> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
            SELECT new com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto(
                m.materialCode,
                m.materialName,
                m.unitOfMeasure,
                SUM(m.quantity) 
            )
            FROM Material m
            WHERE m.isDeleted = false AND m.status = 'AVAILABLE' AND m.materialCode in :materialCodes
            GROUP BY m.materialCode, m.materialName, m.unitOfMeasure
            """)
    List<MaterialCountDto> findAllActiveByMaterialCodeIn(@Param("materialCodes") Collection<String> materialCodes);

    @Query("""
        select c
            from Material c
            where c.materialCode = :materialCode
                and c.quantity > 0
                order by c.createdAt asc 
    """)
    List<Material> findLotsFIFO(@Param("materialCode") String materialCode);

    List<Material> findAllByIsDeletedIsFalseAndStatusAndMaterialCodeAndQuantityGreaterThanOrderByMaterialIdAsc(
            String status,
            String materialCode,
            BigDecimal quantity
    );


}
