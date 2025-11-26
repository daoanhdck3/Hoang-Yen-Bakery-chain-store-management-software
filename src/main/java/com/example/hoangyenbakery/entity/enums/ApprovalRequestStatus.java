package com.example.hoangyenbakery.entity.enums;

public enum ApprovalRequestStatus {
    PENDING,
    APPROVED_FIRST,    // cấp 1 duyệt xong
    WAITING_RECEIVER_EDIT, // chờ người nhận sửa
    RESUBMITTED,       // người nhận đã gửi tiếp
    APPROVED,
    REJECTED
}
