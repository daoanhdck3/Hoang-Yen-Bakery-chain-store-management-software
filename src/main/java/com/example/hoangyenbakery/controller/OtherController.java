package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.RolePermission;
import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.UomConversion;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.UpdatePermissionDTO;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockForProductReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateUom;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.OtherService;
import com.example.hoangyenbakery.service.RolePermissionService;
import com.example.hoangyenbakery.service.RoleService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class OtherController {
    @Autowired
    private OtherService otherService;
    @Autowired
    private RolePermissionService rolePermissionService;
    @Autowired
    private RoleService roleService;

    @PutMapping("/uom/{uomId}")
    public ResponseEntity<ApiResponse<UomConversion>> updateUom(
            @PathVariable Long uomId,
            @RequestBody UpdateUom newRate) {
        ServiceResult<UomConversion> result = otherService.updateUom(uomId, newRate);

        return ResponseEntity
                .ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/uom/{uomId}")
    public ResponseEntity<ApiResponse<Boolean>> deleteUom(@PathVariable Long uomId) {
        ServiceResult<Boolean> result = otherService.deleteUom(uomId);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }
    @PutMapping("/permission")
    public ResponseEntity<ApiResponse<List<RolePermission>>> updateRolePermissionsMask(
            @RequestBody UpdatePermissionDTO updatePermissionDTO) {
        ServiceResult<List<RolePermission>> result =
                rolePermissionService.updateRolePermissionsMask(updatePermissionDTO);

        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/auth/create-new-acc")
    public ResponseEntity<ApiResponse<CreateNewAccDTO>> createNewAcc(@RequestBody CreateNewAccDTO createNewAccDTO) {
        ServiceResult<CreateNewAccDTO> result = otherService.createNewAcc(createNewAccDTO);
        return ResponseEntity.ok(ApiResponse.created(result.getData(),result.getMessage()));
    }

    @PutMapping("/min-of-stock-product")
    public ResponseEntity<ApiResponse<UpdateMinOfStockForProductReq>> updateMinOfStockProduct(@RequestBody UpdateMinOfStockForProductReq updateMinOfStockForProductReq) {
        ServiceResult<UpdateMinOfStockForProductReq> result = otherService.updateMinOfStockForProduct(updateMinOfStockForProductReq);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/permission/role/{roleId}")
    public ResponseEntity<ApiResponse<Map<String,Integer>>> getRolePermissions(@PathVariable Long roleId) {
        ServiceResult<Map<String,Integer>> result = rolePermissionService.getRolePermissionsByRole(roleId);
        return ResponseEntity.ok(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("roles")
    public ResponseEntity<ApiResponse<Page<Roles>>> getAllRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<Roles>> result = roleService.findAllRoles(page,size);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
