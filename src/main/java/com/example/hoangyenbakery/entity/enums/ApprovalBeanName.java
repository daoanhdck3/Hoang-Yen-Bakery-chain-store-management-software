package com.example.hoangyenbakery.entity.enums;

public enum ApprovalBeanName {
    PRODUCTION_PLAN_HANDLER("Biên bản kế hoạch sản xuất"),
    IMPORT_MATERIAL("Xác nhận nhập nguyên liệu"),
    PRODUCTION_SUCCESS("Biên bản xác nhận sản xuất thành công"),
    IMPORT_PRODUCT_FROM_PLAN("Biên Bản Ghi Nhận Sản Phẩm Từ Production"),
    REQUEST_EXPORT_PRODUCT("Yêu cầu điều chuyển thành phẩm đến các chi nhánh"),
    IMPORT_PRODUCT("Biên bản nhập thành phẩm"),
    CREATE_RECIPE("Tạo mới công thức sản xuất"),
    UPDATE_RECIPE("Cập nhật công thức sản xuất")
    ;

    private final String description;

    ApprovalBeanName(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
