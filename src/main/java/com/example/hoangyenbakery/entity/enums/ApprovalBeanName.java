package com.example.hoangyenbakery.entity.enums;

public enum ApprovalBeanName {
    PRODUCTION_PLAN_HANDLER("Biên bản kế hoạch sản xuất"),
    PRODUCTION_APPLICATION("Phiếu yêu cầu sản xuất");

    private final String description;

    ApprovalBeanName(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
