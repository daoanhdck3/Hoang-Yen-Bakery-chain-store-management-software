package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "uom_conversion",
        indexes = @Index(name = "idx_uom_base_target", columnList = "base_uom, target_uom", unique = true))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UomConversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "uom_id")
    private Long uomId;

    @Column(name = "base_uom", nullable = false, length = 20)
    private String baseUom;

    @Column(name = "target_uom", nullable = false, length = 20)
    private String targetUom;

    @Column(name = "conversion_rate", precision = 18, scale = 6, nullable = false)
    private BigDecimal conversionRate;

    @Column(name = "created_date")
    private LocalDateTime createdDate = LocalDateTime.now();
}

