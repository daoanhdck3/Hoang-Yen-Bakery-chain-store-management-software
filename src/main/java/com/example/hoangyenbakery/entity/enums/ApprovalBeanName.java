package com.example.hoangyenbakery.entity.enums;

public enum ApprovalBeanName {
    PRODUCTION_PLAN_HANDLER("Biên bản kế hoạch sản xuất"),
    IMPORT_MATERIAL("Xác nhận nhập nguyên liệu"),
    PRODUCTION_SUCCESS("Biên bản xác nhận sản xuất thành công"),
    PRODUCTION_APPLICATION("Phiếu yêu cầu sản xuất");

    private final String description;

    ApprovalBeanName(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
