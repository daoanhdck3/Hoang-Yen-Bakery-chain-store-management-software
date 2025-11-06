package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.UomConversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UomConversionRepository extends JpaRepository<UomConversion, Long> {
    UomConversion findByBaseUomAndTargetUom(String baseUom, String targetUom);

    @Query("""
        select distinct c.baseUom from UomConversion c
        """)
    List<String> findAllUomConversionList();
}
