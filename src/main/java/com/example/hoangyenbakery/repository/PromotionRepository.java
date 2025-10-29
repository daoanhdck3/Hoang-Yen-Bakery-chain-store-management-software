package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    boolean existsByPromoCodeIgnoreCase(String promoCode);

    @Query("SELECT p FROM Promotion p WHERE p.isDeleted = false")
    Page<Promotion> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Promotion p WHERE p.isDeleted = false AND p.promotionId = :id")
    Optional<Promotion> findActiveById(@Param("id") Long id);

    @Query("SELECT p FROM Promotion p WHERE p.isDeleted = false AND :today BETWEEN p.startDate AND p.endDate")
    Page<Promotion> findCurrentlyActive(@Param("today") LocalDate today, Pageable pageable);
}
