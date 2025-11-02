package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.MaterialCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialCategoryRepository extends JpaRepository<MaterialCategory, Long> {

    boolean existsByCategoryNameIgnoreCase(String categoryName);

    @Query("SELECT c FROM MaterialCategory c WHERE c.isDeleted = false")
    Page<MaterialCategory> findAllActive(Pageable pageable);

    @Query("SELECT c FROM MaterialCategory c WHERE c.isDeleted = false AND c.materialCategoryId = :id")
    Optional<MaterialCategory> findActiveById(@Param("id") Long id);

    @Query("SELECT c FROM MaterialCategory c " +
            "WHERE c.isDeleted = false " +
            "AND LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<MaterialCategory> searchByName(@Param("search") String search, Pageable pageable);

}
