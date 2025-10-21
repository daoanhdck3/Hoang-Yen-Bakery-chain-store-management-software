package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Table(name = "approval_matrix")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalMatrix {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matrix_id")
    private Long matrixId;

    @Column(name = "module_id")
    private Long moduleId;

    @Column(name = "level_id")
    private Long levelId;

    @Column(name = "role_id")
    private Long roleId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "can_approve")
    private Boolean canApprove = true;

    @Column(name = "can_view")
    private Boolean canView = false;
}
