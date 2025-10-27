package com.example.hoangyenbakery.service;


import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.PermissionAction;
import com.example.hoangyenbakery.entity.Permissions;
import com.example.hoangyenbakery.entity.RolePermission;
import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.dto.request.UpdatePermissionDTO;

import java.util.List;
import java.util.Map;

public interface RolePermissionService {
    Map<String,Integer> getRolePermissions(Roles role);

    ServiceResult<List<RolePermission>> updateRolePermissionsMask(UpdatePermissionDTO updatePermissionDTO);

    boolean checkRolePermissions(String token, PermissionAction actionCheck, String permission);

    RolePermission getRolePermissionByPermissionAndRole(Permissions permission, Roles roles);

    ServiceResult<Map<String,Integer>> getRolePermissionsByRole(Long roleId);
}
