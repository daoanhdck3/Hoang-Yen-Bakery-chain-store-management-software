package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.PermissionUpdateDTOSub;
import com.example.hoangyenbakery.entity.dto.request.UpdatePermissionDTO;
import com.example.hoangyenbakery.entity.enums.PermissionAction;
import com.example.hoangyenbakery.exception.NoPermissionException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.RolePermissionRepository;
import com.example.hoangyenbakery.service.impl.RolePermissionServiceImpl;
import com.example.hoangyenbakery.service.impl.RoleServiceImpl;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RolePermissionServiceImplTest {

    @InjectMocks
    private RolePermissionServiceImpl rolePermissionService;

    @Mock
    private RoleService roleService;

    @Mock
    private PermissionService permissionService;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private JwtService jwtService;

    private Roles mockRole;
    private Permissions mockPermission;
    private RolePermission mockRolePermission;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // mock Role
        mockRole = new Roles();
        mockRole.setId(1L);
        mockRole.setName("ADMIN");

        // mock Permission
        mockPermission = new Permissions();
        mockPermission.setId(1L);
        mockPermission.setName("PERM_A");

        // mock RolePermission với composite key
        mockRolePermission = new RolePermission();
        RolePermissionId rolePermissionId = new RolePermissionId();
        rolePermissionId.setRoleId(mockRole.getId());
        rolePermissionId.setPermissionId(mockPermission.getId());
        mockRolePermission.setId(rolePermissionId);

        mockRolePermission.setRole(mockRole);
        mockRolePermission.setPermission(mockPermission);
        mockRolePermission.setPermissionMask(1);
    }

    // ========================= checkRolePermissions =========================
    @Test
    void testCheckRolePermissions_ReadAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 1)); // mask = 1 => READ allowed

        boolean result = rolePermissionService.checkRolePermissions(token, PermissionAction.READ, "PERM_A");
        assertThat(result).isTrue();
    }

    @Test
    void testCheckRolePermissions_ReadNotAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 2)); // mask = 2 => READ not allowed

        assertThrows(NoPermissionException.class, () ->
                rolePermissionService.checkRolePermissions(token, PermissionAction.READ, "PERM_A"));
    }

    @Test
    void testCheckRolePermissions_CreateAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 2));

        boolean result = rolePermissionService.checkRolePermissions(token, PermissionAction.CREATE, "PERM_A");
        assertThat(result).isTrue();
    }

    @Test
    void testCheckRolePermissions_CreateNotAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 1));

        assertThrows(NoPermissionException.class, () ->
                rolePermissionService.checkRolePermissions(token, PermissionAction.CREATE, "PERM_A"));
    }

    @Test
    void testCheckRolePermissions_UpdateAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 4));

        boolean result = rolePermissionService.checkRolePermissions(token, PermissionAction.UPDATE, "PERM_A");
        assertThat(result).isTrue();
    }

    @Test
    void testCheckRolePermissions_UpdateNotAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 1));

        assertThrows(NoPermissionException.class, () ->
                rolePermissionService.checkRolePermissions(token, PermissionAction.UPDATE, "PERM_A"));
    }

    @Test
    void testCheckRolePermissions_DeleteAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 8));

        boolean result = rolePermissionService.checkRolePermissions(token, PermissionAction.DELETE, "PERM_A");
        assertThat(result).isTrue();
    }

    @Test
    void testCheckRolePermissions_DeleteNotAllowed() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 1));

        assertThrows(NoPermissionException.class, () ->
                rolePermissionService.checkRolePermissions(token, PermissionAction.DELETE, "PERM_A"));
    }

    @Test
    void testCheckRolePermissions_PermissionMissing_ShouldThrow() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of());

        assertThrows(NoPermissionException.class, () ->
                rolePermissionService.checkRolePermissions(token, PermissionAction.READ, "PERM_A"));
    }

    @Test
    void testCheckRolePermissions_MultipleMaskBits() {
        String token = "token";
        when(jwtService.extractPermissions(token)).thenReturn(Map.of("PERM_A", 15)); // 1111 => all allowed

        assertThat(rolePermissionService.checkRolePermissions(token, PermissionAction.READ, "PERM_A")).isTrue();
        assertThat(rolePermissionService.checkRolePermissions(token, PermissionAction.CREATE, "PERM_A")).isTrue();
        assertThat(rolePermissionService.checkRolePermissions(token, PermissionAction.UPDATE, "PERM_A")).isTrue();
        assertThat(rolePermissionService.checkRolePermissions(token, PermissionAction.DELETE, "PERM_A")).isTrue();
    }

    // ========================= updateRolePermissionsMask =========================
    @Test
    void testUpdateRolePermissionsMask_Success() {
        PermissionUpdateDTOSub sub = new PermissionUpdateDTOSub();
        sub.setPermission("PERM_A");
        sub.setNewPermissionMask(2);

        UpdatePermissionDTO dto = new UpdatePermissionDTO();
        dto.setRoleName("ADMIN");
        dto.setPermissionUpdateDTOSub(List.of(sub));

        when(roleService.findByName("ADMIN")).thenReturn(Optional.of(mockRole));
        when(permissionService.findPermissionsByName(List.of("PERM_A"))).thenReturn(List.of(mockPermission));
        when(rolePermissionRepository.findRolePermissionByPermissionAndRole(mockPermission, mockRole))
                .thenReturn(Optional.of(mockRolePermission));
        when(rolePermissionRepository.saveAll(anyList())).thenReturn(List.of(mockRolePermission));

        var result = rolePermissionService.updateRolePermissionsMask(dto);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getPermissionMask()).isEqualTo(2);
    }

    @Test
    void testUpdateRolePermissionsMask_RoleNotFound_ShouldThrow() {
        UpdatePermissionDTO dto = new UpdatePermissionDTO();
        dto.setRoleName("ADMIN");
        dto.setPermissionUpdateDTOSub(List.of());

        when(roleService.findByName("ADMIN")).thenReturn(Optional.empty());

        assertThrows(NotFound.class, () -> rolePermissionService.updateRolePermissionsMask(dto));
    }

    @Test
    void testUpdateRolePermissionsMask_PermissionNotFound_ShouldThrow() {
        PermissionUpdateDTOSub sub = new PermissionUpdateDTOSub();
        sub.setPermission("PERM_X");
        sub.setNewPermissionMask(2);

        UpdatePermissionDTO dto = new UpdatePermissionDTO();
        dto.setRoleName("ADMIN");
        dto.setPermissionUpdateDTOSub(List.of(sub));

        when(roleService.findByName("ADMIN")).thenReturn(Optional.of(mockRole));
        when(permissionService.findPermissionsByName(List.of("PERM_X"))).thenReturn(List.of());

        assertThrows(NoPermissionException.class, () -> rolePermissionService.updateRolePermissionsMask(dto));
    }

}
