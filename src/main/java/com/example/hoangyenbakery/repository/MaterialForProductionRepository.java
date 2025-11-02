package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.MaterialForProduction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialForProductionRepository extends JpaRepository<MaterialForProduction, Long> {
}
