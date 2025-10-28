package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.PermissionAction;
import com.example.hoangyenbakery.entity.enums.PermissionName;
import com.example.hoangyenbakery.entity.dto.request.PermissionUpdateDTOSub;
import com.example.hoangyenbakery.entity.dto.request.UpdatePermissionDTO;
import com.example.hoangyenbakery.exception.NoPermissionException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.RolePermissionRepository;
import com.example.hoangyenbakery.service.PermissionService;
import com.example.hoangyenbakery.service.RolePermissionService;
import com.example.hoangyenbakery.service.RoleService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RolePermissionServiceImpl implements RolePermissionService {

    @Autowired
    private RoleService roleService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private RolePermissionRepository rolePermissionRepository;
    @Autowired
    private JwtService jwtService;

    @Override
    public ServiceResult<Map<String,Integer>> getRolePermissionsByRole(Long roleId) {
        Map<String,Integer> action = new HashMap<>();
       List<RolePermission> rolePermissionList = rolePermissionRepository.findByRole_Id(roleId);

       for (RolePermission rolePermission : rolePermissionList) {
           action.put(rolePermission.getPermission().getName(),rolePermission.getPermissionMask());
       }
       return ServiceResult.success(action,"Get Permissions Success");
    }

    @Override
    public Map<String,Integer> getRolePermissions(Roles role) {
        Map<String,Integer> action = new HashMap<>();
        List<RolePermission> rolePermissionList = rolePermissionRepository.findRolePermissionByRole(role);

        for (RolePermission rolePermission : rolePermissionList) {
            action.put(rolePermission.getPermission().getName(),rolePermission.getPermissionMask());
        }
        return action;
    }

    @Override
    public ServiceResult<List<RolePermission>> updateRolePermissionsMask(UpdatePermissionDTO updatePermissionDTO) {

        Roles role = roleService.findByName(updatePermissionDTO.getRoleName()).orElse(null);
        if (role == null) throw new NotFound("Role Not Found");

        // Lấy danh sách tên permission từ DTO
        List<String> permissionNames = updatePermissionDTO.getPermissionUpdateDTOSub()
                .stream()
                .map(PermissionUpdateDTOSub::getPermission)
                .toList();

        // Lấy toàn bộ Permission từ DB
        List<Permissions> permissions = permissionService.findPermissionsByName(permissionNames);

        // Map name -> Permission cho tiện lookup
        Map<String, Permissions> permissionMap = permissions.stream()
                .collect(Collectors.toMap(Permissions::getName, p -> p));

        List<RolePermission> updatedRolePermissions = new ArrayList<>();

        for (PermissionUpdateDTOSub dtoSub : updatePermissionDTO.getPermissionUpdateDTOSub()) {
            Permissions permission = permissionMap.get(dtoSub.getPermission());
            if (permission == null) continue;

            rolePermissionRepository.findRolePermissionByPermissionAndRole(permission, role)
                    .ifPresent(rp -> {
                        rp.setPermissionMask(dtoSub.getNewPermissionMask());
                        updatedRolePermissions.add(rp);
                    });
        }

        if (!updatedRolePermissions.isEmpty()) {
            rolePermissionRepository.saveAll(updatedRolePermissions);
            return ServiceResult.success(updatedRolePermissions,"Update Permission successfull");
        }
        throw new NoPermissionException("Permission Not Found");
    }

    @Override
    public boolean checkRolePermissions(String token, PermissionAction actionCheck, String permission) {

        Map<String, Integer> permissionMap = jwtService.extractPermissions(token);

        if (!permissionMap.containsKey(permission)) throw new com.example.hoangyenbakery.exception.NoPermissionException("No Permission For Action: " + actionCheck);

        int mask = permissionMap.get(permission);

        int requiredMask = 0;
        switch (actionCheck) {
            case READ:
                requiredMask = 1; // 0001
                break;
            case CREATE:
                requiredMask = 2; // 0010
                break;
            case UPDATE:
                requiredMask = 4; // 0100
                break;
            case DELETE:
                requiredMask = 8; // 1000
                break;
        }

        if ((mask & requiredMask) != 0){
            return true;
        }else throw new NoPermissionException("No Permission for action");
    }
    @Override
    public RolePermission getRolePermissionByPermissionAndRole(Permissions permission,Roles roles) {
        return rolePermissionRepository.findRolePermissionByPermissionAndRole(permission,roles).orElse(null);
    }

}
