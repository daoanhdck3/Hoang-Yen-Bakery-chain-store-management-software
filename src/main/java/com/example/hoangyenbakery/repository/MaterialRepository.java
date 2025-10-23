package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    // Tìm nguyên liệu theo tên
    List<Material> findByMaterialNameContainingIgnoreCase(String materialName);

//    // Tìm nguyên liệu theo danh mục
//    List<Material> findByCategory_id(Long categoryId);

    // Tìm nguyên liệu theo trạng thái
    List<Material> findByStatus(String status);

    // Tìm nguyên liệu có trạng thái cụ thể và số lượng lớn hơn một giá trị
    List<Material> findByStatusAndQuantityGreaterThan(String status, BigDecimal quantity);

    // Tìm nguyên liệu chưa bị xóa
    List<Material> findByIsDeletedFalse();

    // Tìm nguyên liệu theo ngày tạo (sau một ngày cụ thể)
    List<Material> findByCreatedAtAfter(LocalDateTime createdAt);

    // Tìm nguyên liệu được tạo trong một khoảng thời gian
    List<Material> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Tìm nguyên liệu có số lượng lớn hơn mức tồn kho tối thiểu
    List<Material> findByQuantityGreaterThanAndMinStockLevelGreaterThan(BigDecimal quantity, BigDecimal minStockLevel);
}
