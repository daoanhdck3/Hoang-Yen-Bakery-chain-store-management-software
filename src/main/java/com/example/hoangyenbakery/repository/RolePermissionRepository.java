package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Permissions;
import com.example.hoangyenbakery.entity.RolePermission;
import com.example.hoangyenbakery.entity.RolePermissionId;
import com.example.hoangyenbakery.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
    Optional<RolePermission> findRolePermissionByPermissionAndRole(Permissions permission, Roles role);
    List<RolePermission> findRolePermissionByRole(Roles role);

    List<RolePermission> findByRole_Id(Long roleId);
}
