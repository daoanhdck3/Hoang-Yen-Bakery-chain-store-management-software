package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Applications;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationsRepository extends JpaRepository<Applications, Long> {
    Optional<Applications> findByPlanId(Long planId);
    Optional<Applications> findById(Long id);
}
