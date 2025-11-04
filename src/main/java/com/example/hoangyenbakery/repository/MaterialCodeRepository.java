package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.MaterialCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialCodeRepository extends JpaRepository<MaterialCode, Long> {
    List<MaterialCode> findByIsDeletedIsFalseAndMaterialCodeIn(List<String> materialCodes);
}
