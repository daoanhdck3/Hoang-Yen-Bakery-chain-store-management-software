package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.MaterialCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialCategoryRepository extends JpaRepository<MaterialCategory, Long> {

    // Tìm danh mục nguyên liệu theo tên
    List<MaterialCategory> findByCategoryNameContainingIgnoreCase(String categoryName);

    // Tìm danh mục nguyên liệu chưa bị xóa
    List<MaterialCategory> findByIsDeletedFalse();

    // Tìm danh mục nguyên liệu đã bị xóa
    List<MaterialCategory> findByIsDeletedTrue();
}
