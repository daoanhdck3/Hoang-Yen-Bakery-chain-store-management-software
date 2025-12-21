package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.SystemVar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemVarRepository extends JpaRepository<SystemVar, Long> {
    Optional<SystemVar> findByVarName(String varName);
}
