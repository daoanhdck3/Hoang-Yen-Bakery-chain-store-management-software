package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.MaterialCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface MaterialCodeRepository extends JpaRepository<MaterialCode, Long> {

    boolean existsByMaterialCodeIgnoreCase(String materialCode);
    boolean existsByMaterialNameIgnoreCase(String materialName);

    @Query("SELECT m FROM MaterialCode m WHERE m.isDeleted = false")
    Page<MaterialCode> findAllActive(Pageable pageable);

    @Query("SELECT m FROM MaterialCode m WHERE m.id = :id AND m.isDeleted = false")
    Optional<MaterialCode> findActiveById(@Param("id") Long id);

    @Query("SELECT m FROM MaterialCode m WHERE LOWER(m.materialName) LIKE LOWER(CONCAT('%', :name, '%')) AND m.isDeleted = false")
    List<MaterialCode> searchByName(@Param("name") String name);

    @Query("SELECT m FROM MaterialCode m WHERE m.isDeleted = false AND m.createdAt BETWEEN :start AND :end")
    List<MaterialCode> findByCreatedBetween(@Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    List<MaterialCode> findByIsDeletedIsFalseAndMaterialCodeIn(List<String> materialCodes);

    Optional<MaterialCode> findByIsDeletedIsFalseAndMaterialCode(String materialCode);

    List<MaterialCode> findByMaterialCodeIn(Set<String> materialCodes);

    List<MaterialCode> findAllByIsDeletedIsFalseAndMaterialCodeIn(List<String> materialCodes);
}
