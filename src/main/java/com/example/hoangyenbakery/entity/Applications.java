package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Applications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "application_code")
    private String applicationCode;

    @Column(name = "application_name")
    private String applicationName;

    @Column(name = "description")
    private String description;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_date")
    private LocalDateTime updateDate;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted_date")
    private LocalDateTime deleteDate;

    @Column(name = "deleted_by")
    private String deletedBy;

    @Column(name = "company_name")
    private String companyName; // Tên doanh nghiệp

    @Column(name = "address", columnDefinition = "TEXT")
    private String address; // Địa chỉ doanh nghiệp

    @Column(name = "tax_code", length = 50)
    private String taxCode; // Mã số thuế

    @Column(name = "receipt_number", length = 50)
    private String receiptNumber; // Số phiếu xuất nguyên liệu

    @Column(name = "requesting_department")
    private String requestingDepartment; // Bộ phận yêu cầu xuất

    @Column(name = "export_warehouse")
    private String exportWarehouse; // Kho xuất nguyên liệu

    @Column(name = "import_warehouse")
    private String importWarehouse; // Kho nhập nguyên liệu

    @Column(name = "export_reason", columnDefinition = "TEXT")
    private String exportReason; // Lý do xuất kho

    @Column(name = "receiver")
    private String receiver; // Người nhận nguyên liệu

    @Column(name = "total_amount", precision = 18, scale = 2)
    private BigDecimal totalAmount; // Tổng tiền (VNĐ)

    @Column(name = "amount_in_words", columnDefinition = "TEXT")
    private String amountInWords; // Tổng tiền bằng chữ

    @Column(name = "additional_notes", columnDefinition = "TEXT")
    private String additionalNotes; // Ghi chú thêm

    @SuppressWarnings("Không dùng nữa nhé")
    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "entity_name")
    private String entityName;

    @Column(name = "entity_code")
    private String entityCode;

    @Column(name = "bean_name")
    private String beanName;

    @Column(name = "pre_order_ids")
    private String preOrderIds;
}
