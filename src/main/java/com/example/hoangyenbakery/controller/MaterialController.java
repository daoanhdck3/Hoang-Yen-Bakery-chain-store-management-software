package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/materials")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    // Lấy tất cả nguyên liệu
    @GetMapping
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }

    // Lấy nguyên liệu theo ID
    @GetMapping("/{materialId}")
    public ResponseEntity<Material> getMaterialById(@PathVariable Long materialId) {
        Optional<Material> material = materialService.getMaterialById(materialId);
        return material.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Thêm mới nguyên liệu
    @PostMapping
    public Material addMaterial(@RequestBody Material material) {
        return materialService.addMaterial(material);
    }

    // Cập nhật nguyên liệu
    @PutMapping("/{materialId}")
    public Material updateMaterial(@PathVariable Long materialId, @RequestBody Material materialDetails) {
        return materialService.updateMaterial(materialId, materialDetails);
    }

    // Xóa nguyên liệu (soft delete)
    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long materialId) {
        materialService.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }

    // Tìm nguyên liệu theo tên
    @GetMapping("/search")
    public List<Material> searchMaterials(@RequestParam String name) {
        return materialService.searchMaterialsByName(name);
    }

    // Tìm nguyên liệu theo danh mục
//    @GetMapping("/category/{categoryId}")
//    public List<Material> getMaterialsByCategory(@PathVariable Long categoryId) {
//        return materialService.getMaterialsByCategory(categoryId);
//    }

    // Tìm nguyên liệu theo trạng thái
    @GetMapping("/status/{status}")
    public List<Material> getMaterialsByStatus(@PathVariable String status) {
        return materialService.getMaterialsByStatus(status);
    }

    // Tìm nguyên liệu theo trạng thái và số lượng
    @GetMapping("/status/{status}/quantity")
    public List<Material> getMaterialsByStatusAndQuantity(@PathVariable String status, @RequestParam BigDecimal quantity) {
        return materialService.getMaterialsByStatusAndQuantity(status, quantity);
    }

    // Lấy nguyên liệu chưa bị xóa
    @GetMapping("/available")
    public List<Material> getAvailableMaterials() {
        return materialService.getAvailableMaterials();
    }

    // Tìm nguyên liệu theo ngày tạo
    @GetMapping("/createdAfter")
    public List<Material> getMaterialsCreatedAfter(@RequestParam LocalDateTime createdAt) {
        return materialService.getMaterialsCreatedAfter(createdAt);
    }

    // Tìm nguyên liệu trong khoảng thời gian
    @GetMapping("/createdBetween")
    public List<Material> getMaterialsCreatedBetween(@RequestParam LocalDateTime start, @RequestParam LocalDateTime end) {
        return materialService.getMaterialsCreatedBetween(start, end);
    }

    // Tìm nguyên liệu theo số lượng và mức tồn kho
    @GetMapping("/stockLevel")
    public List<Material> getMaterialsByStockLevel(@RequestParam BigDecimal quantity, @RequestParam BigDecimal minStockLevel) {
        return materialService.getMaterialsByStockLevel(quantity, minStockLevel);
    }
}
