package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier",
        indexes = @Index(name = "idx_supplier_code_current", columnList = "supplier_code, is_current"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long supplierId;

    @Column(name = "supplier_code", length = 100)
    private String supplierCode;

    @Column(name = "supplier_name", length = 255)
    private String supplierName;

    @Column(length = 500)
    private String address;

    @Column(name = "contact_number", length = 50)
    private String contactNumber;

    @Column(length = 200)
    private String email;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;


    @Column(name = "end_date", nullable = false)
    private LocalDate endDate = LocalDate.of(9999, 12, 31);

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = true;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "created_by", length = 200)
    private String createdBy;

    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;

    @Column(name = "modified_by", length = 200)
    private String modifiedBy;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}
