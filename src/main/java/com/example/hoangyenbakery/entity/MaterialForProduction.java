package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private Integer id;

    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "consumable_material")
    private BigDecimal consumableMaterial;

    @Column(name = "material_code")
    private String materialCode;

}
