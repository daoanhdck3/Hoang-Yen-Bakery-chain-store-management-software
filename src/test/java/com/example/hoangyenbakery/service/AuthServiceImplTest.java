package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.RefreshToken;
import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.repository.RefreshTokenRepository;
import com.example.hoangyenbakery.repository.RoleRepository;
import com.example.hoangyenbakery.repository.UserRepository;
import com.example.hoangyenbakery.service.impl.AuthServiceImpl;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private RolePermissionService rolePermissionService;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private GeneralService generalService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthServiceImpl(
                userRepository,
                passwordEncoder,
                jwtService,
                refreshTokenRepository
        );
        // dùng ReflectionTestUtils để inject các field private
        ReflectionTestUtils.setField(authService, "rolePermissionService", rolePermissionService);
        ReflectionTestUtils.setField(authService, "roleRepository", roleRepository);
        ReflectionTestUtils.setField(authService, "generalService", generalService);
    }

    @Test
    void login_Success_ShouldReturnAuthResponse() {

        User user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("encoded_pass");

        Roles role = new Roles();
        role.setName("USER");
        user.setRoles(Set.of(role));

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded_pass")).thenReturn(true);
        when(rolePermissionService.getRolePermissions(any())).thenReturn(Map.of("USER:READ", 1));
        when(jwtService.generateToken(anyString(), anyString(), anyMap())).thenReturn("mock_token");

        HttpServletResponse response = mock(HttpServletResponse.class);

        // when
        var result = authService.login(
                new com.example.hoangyenbakery.entity.dto.request.LoginRequest("testuser", "123456"),
                response
        );

        // then
        assertTrue(result.isSuccess());
        assertNotNull(result.getData().getAccessToken());
        verify(refreshTokenRepository, times(1)).save(any());
    }

    @Test
    void refreshToken_Success_ShouldReturnNewAccessToken() {
        // given
        User user = new User();
        user.setUsername("testuser");

        Roles role = new Roles();
        role.setName("USER");
        user.setRoles(Set.of(role));

        RefreshToken refreshToken = RefreshToken.builder()
                .token("valid_token")
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("valid_token")).thenReturn(Optional.of(refreshToken));
        when(rolePermissionService.getRolePermissions(any())).thenReturn(Map.of("USER:READ", 1));
        when(jwtService.generateToken(anyString(), anyString(), anyMap())).thenReturn("new_token");

        Cookie cookie = new Cookie("refreshToken", "valid_token");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(new Cookie[]{cookie});

        // when
        String newAccessToken = authService.refreshToken(request);

        // then
        assertEquals("new_token", newAccessToken);
        verify(jwtService, times(1)).generateToken(anyString(), anyString(), anyMap());
    }
}
