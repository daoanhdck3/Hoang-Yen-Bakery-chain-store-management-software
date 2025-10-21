package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "approval_request_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequestDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detail_id")
    private Long detailId;

    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "level_id")
    private Long levelId;

    @Column(name = "approver_id")
    private Long approverId;

    @Column(name = "action", length = 20)
    private String action; // APPROVED / REJECTED / SKIPPED

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "action_date")
    private LocalDateTime actionDate;
}