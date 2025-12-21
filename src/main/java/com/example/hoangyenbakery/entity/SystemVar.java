package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sys_var")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemVar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "var_name")
    private String varName;

    @Column(name = "var_Value")
    private String varValue;
}
