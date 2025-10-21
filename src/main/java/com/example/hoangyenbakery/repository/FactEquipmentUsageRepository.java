package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.FactEquipmentUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactEquipmentUsageRepository extends JpaRepository<FactEquipmentUsage, Long> {
}
