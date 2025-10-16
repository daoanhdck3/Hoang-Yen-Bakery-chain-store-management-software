package com.example.hoangyenbakery.entity.dto.request;

public class PermissionUpdateDTOSub {
    private String permission;
    private int newPermissionMask;

    public int getNewPermissionMask() {
        return newPermissionMask;
    }

    public void setNewPermissionMask(int newPermissionMask) {
        this.newPermissionMask = newPermissionMask;
    }

    public String getPermission() {
        return permission;
    }
    public void setPermission(String permission) {
        this.permission = permission;
    }
}
