package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.UomConversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UomConversionRepository extends JpaRepository<UomConversion, Long> {
    UomConversion findByBaseUomAndTargetUom(String baseUom, String targetUom);
}
