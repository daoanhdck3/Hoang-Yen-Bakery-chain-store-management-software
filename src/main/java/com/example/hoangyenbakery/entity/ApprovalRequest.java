package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "approval_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "module_id")
    private Long moduleId;

    @Column(name = "record_id", nullable = false)
    private Long recordId;

    @Column(name = "requester_id")
    private Long requesterId;

    @Column(name = "status", length = 20)
    private String status = "PENDING"; // PENDING / APPROVED / REJECTED

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "bean_name")
    private String beanName;

    @Column(name ="title")
    private String title;
}