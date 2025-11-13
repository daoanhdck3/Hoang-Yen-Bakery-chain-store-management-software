package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "material_for_production")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialForProduction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id; // ID nguyên liệu trong phiếu xuất

    @Column(name = "material_code")
    private String materialCode; // Mã nguyên liệu

    @Column(name = "material_name")
    private String materialName; // Tên nguyên liệu

    @Column(name = "unit")
    private String unit; // Đơn vị tính

    @Column(name = "requested_quantity", precision = 18, scale = 2)
    private BigDecimal requestedQuantity; // Số lượng yêu cầu

    @Column(name = "exported_quantity", precision = 18, scale = 2)
    private BigDecimal exportedQuantity; // Số lượng xuất

    @Column(name = "unit_price", precision = 18, scale = 2)
    private BigDecimal unitPrice; // Đơn giá

    @Column(name = "total_price", precision = 18, scale = 2)
    private BigDecimal totalPrice; // Thành tiền

    @Column(name = "note")
    private String note; // Ghi chú

    @Column(name = "application_id")
    private Long applicationId; // ID của phiếu xuất (liên kết đến bảng applications)

    @Column(name = "plan_id")
    private Long planId; // ID kế hoạch sản xuất (nếu có)

    @Column(name = "consumable_material", precision = 18, scale = 2)
    private BigDecimal consumableMaterial; // Lượng nguyên liệu tiêu hao (nếu có)
}
