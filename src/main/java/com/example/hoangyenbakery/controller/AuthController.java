package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.LoginRequest;
import com.example.hoangyenbakery.entity.dto.request.RegisterRequest;
import com.example.hoangyenbakery.entity.dto.request.UpdatePermissionDTO;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.AuthResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.AuthService;
import com.example.hoangyenbakery.service.RolePermissionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    @Autowired
    private final AuthService authService;
    @Autowired
    private RolePermissionService rolePermissionService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        ServiceResult<AuthResponse> result = authService.login(request, response);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refreshToken(HttpServletRequest request) {
        String newAccestoken = authService.refreshToken(request);
        return ResponseEntity.ok(newAccestoken);
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("This is a test");
    }

    @PutMapping("/permission")
    public ResponseEntity<String> updatePermission(@RequestBody UpdatePermissionDTO updatePermissionDTO, @RequestHeader("Authorization") String authHeader) {

        boolean updated = rolePermissionService.updateRolePermissionsMask(
                updatePermissionDTO,
                authHeader.substring(7)
        );
        if (updated) {
            return ResponseEntity.ok("Permissions updated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to update permissions");
        }
    }

    @PostMapping("/auth/create-new-acc")
    public ResponseEntity<String> createNewAcc(@RequestBody CreateNewAccDTO createNewAccDTO) {
        authService.createNewAcc(createNewAccDTO);
        return ResponseEntity.ok("New acc created successfully");
    }
}
