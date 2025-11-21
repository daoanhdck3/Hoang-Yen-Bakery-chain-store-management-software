package com.example.hoangyenbakery.entity.enums;

public enum ApprovalBeanName {
    PRODUCTION_PLAN_HANDLER("Biên bản kế hoạch sản xuất"),
    IMPORT_MATERIAL("Xác nhận nhập nguyên liệu"),
    PRODUCTION_SUCCESS("Biên bản xác nhận sản xuất thành công"),
    IMPORT_PRODUCT_FROM_PLAN("Biên Bản Ghi Nhận Sản Phẩm Từ Production")
    ;

    private final String description;

    ApprovalBeanName(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
