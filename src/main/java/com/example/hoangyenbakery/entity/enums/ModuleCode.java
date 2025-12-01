package com.example.hoangyenbakery.entity.enums;

public enum ModuleCode {
    POS(1),
    PRODUCTION_STAFF_TO_MANAGER(2),
    WAREHOUSE_STAFF_TO_MANAGER(3),
    REQUEST_EXPORT_PRODUCT(4);

    private final int moduleCode;

    ModuleCode(int moduleCode) {
        this.moduleCode = moduleCode;
    }

    public int getModuleCode() {
        return moduleCode;
    }

    public static Long toLong(String name) {
        return (long) ModuleCode.valueOf(name).getModuleCode();
    }
}

