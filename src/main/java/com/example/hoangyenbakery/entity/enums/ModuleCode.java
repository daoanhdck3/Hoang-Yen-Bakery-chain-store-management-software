package com.example.hoangyenbakery.entity.enums;

public enum ModuleCode {
    POS(1),
    PRODUCTION(2),
    WAREHOUSE(3);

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

