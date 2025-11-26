package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductSend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductSendRepository extends JpaRepository<ProductSend,Long> {
}
