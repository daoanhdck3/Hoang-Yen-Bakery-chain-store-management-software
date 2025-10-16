package com.example.hoangyenbakery.entity.dto.request;

import java.util.List;

public class UpdatePermissionDTO {
    private String roleName;
    private List<PermissionUpdateDTOSub> permissionUpdateDTOSub;

    public String getRoleName() {
        return roleName;
    }
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
    public List<PermissionUpdateDTOSub> getPermissionUpdateDTOSub() {
        return permissionUpdateDTOSub;
    }
    public void setPermissionUpdateDTOSub(List<PermissionUpdateDTOSub> permissionUpdateDTOSub) {
        this.permissionUpdateDTOSub = permissionUpdateDTOSub;
    }
}
