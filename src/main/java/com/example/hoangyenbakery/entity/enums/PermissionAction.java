package com.example.hoangyenbakery.entity.enums;

public enum PermissionAction {
    READ(1),    // 2^0
    CREATE(2),  // 2^1
    UPDATE(4),  // 2^2
    DELETE(8);  // 2^3

    private final int mask;

    PermissionAction(int mask) {
        this.mask = mask;
    }

    public int getMask() {
        return mask;
    }
}
