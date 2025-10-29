package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductCodeRepository extends JpaRepository<ProductCode, Long> {
}
