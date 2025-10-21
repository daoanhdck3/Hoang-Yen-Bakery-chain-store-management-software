package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.RefreshToken;
import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.LoginRequest;
import com.example.hoangyenbakery.entity.dto.request.RegisterRequest;
import com.example.hoangyenbakery.entity.dto.response.AuthResponse;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.RefreshTokenRepository;
import com.example.hoangyenbakery.repository.UserRepository;
import com.example.hoangyenbakery.service.AuthService;
import com.example.hoangyenbakery.service.RolePermissionService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private RolePermissionService rolePermissionService;

    @Override
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        Map<String,Integer> rolePermission = new HashMap<>();
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        Set<Roles> roles = user.getRoles();

        //hiện tại 1user chỉ có 1 role
        roles.stream().findFirst().ifPresent(role -> {
            rolePermission.putAll(rolePermissionService.getRolePermissions(role));
        });

        String accessToken = jwtService.generateToken(user.getUsername(),roles.stream().findFirst().get().getName(),rolePermission);
        String refreshTokenStr = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenStr)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshTokenStr)
                .httpOnly(true)
                .secure(true) // bật khi chạy HTTPS
                .path("/")
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();
        response.addHeader("Set-Cookie", cookie.toString());

        return new AuthResponse(accessToken, refreshTokenStr);
    }

    @Transactional
    @Override
    public void register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());

        userRepository.save(user);

        //tạo các dữ liệu liên quan đến ma trận phê duyệt
        
    }

    @Override
    public String refreshToken(HttpServletRequest request) {
        Map<String,Integer> rolePermission = new HashMap<>();
        String refreshTokenStr = Arrays.stream(request.getCookies())
                .filter(c -> c.getName().equals("refreshToken"))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token expired or revoked");
        }

        User user = refreshToken.getUser();
        Set<Roles> roles = user.getRoles();

        //hiện tại 1user chỉ có 1 role
        roles.stream().findFirst().ifPresent(role -> {
            rolePermission.putAll(rolePermissionService.getRolePermissions(role));
        });

        return jwtService.generateToken(refreshToken.getUser().getUsername(),roles.stream().findFirst().get().getName(),rolePermission);
    }

    @Override
    public CreateNewAccDTO createNewAcc(CreateNewAccDTO createNewAccDTO) {

        User user = new User();

        if (createNewAccDTO.getUserName() != null) {
            if (!userRepository.existsUserByUsername(createNewAccDTO.getUserName())) {
                user.setUsername(createNewAccDTO.getUserName());
            } else throw new ResourceExistException("Username already exists");
        }

        user.setPasswordHash(passwordEncoder.encode(createNewAccDTO.getPassword()));

        user.setEmail(createNewAccDTO.getEmail());


        return null;
    }
}
