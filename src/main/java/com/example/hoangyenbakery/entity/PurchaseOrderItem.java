package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "purchase_order_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_item_id")
    private Long poItemId;

    @Column(name = "po_id")
    private Long poId;

    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "quantity_ordered", precision = 18, scale = 3, nullable = false)
    private BigDecimal quantityOrdered;

    @Column(name = "uom", length = 50)
    private String uom;

    @Column(name = "unit_price", precision = 18, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "sub_total", precision = 18, scale = 2)
    private BigDecimal subTotal;

    @Column(name = "line_amount", precision = 18, scale = 2)
    private BigDecimal lineAmount;

    @Column(name = "quantity_received", precision = 18, scale = 3)
    private BigDecimal quantityReceived = BigDecimal.ZERO;

    @Column(name = "quantity_minus", precision = 18, scale = 3)
    private BigDecimal quantityMinus = BigDecimal.ZERO;

    @Column(name = "created_date")
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;

    @Column(name = "modified_by", length = 100)
    private String modifiedBy;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "material_code")
    private String materialCode;

    @Column(name = "material_name")
    private String materialName;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "supplier_name")
    private String supplierName;
}