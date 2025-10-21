package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.VnPayLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VnPayLogRepository extends JpaRepository<VnPayLog, Long> {
}
