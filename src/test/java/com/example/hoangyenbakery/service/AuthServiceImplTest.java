package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.RefreshToken;
import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.request.LoginRequest;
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

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private RolePermissionService rolePermissionService;
    @Mock private RoleRepository roleRepository;
    @Mock private GeneralService generalService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService, refreshTokenRepository);
        ReflectionTestUtils.setField(authService, "rolePermissionService", rolePermissionService);
        ReflectionTestUtils.setField(authService, "roleRepository", roleRepository);
        ReflectionTestUtils.setField(authService, "generalService", generalService);
    }

    // --- SUCCESS CASE ---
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
        var result = authService.login(new LoginRequest("testuser", "123456"), response);

        assertTrue(result.isSuccess());
        assertNotNull(result.getData().getAccessToken());
        verify(refreshTokenRepository, times(1)).save(any());
    }

    // --- USER NOT FOUND ---
    @Test
    void login_UserNotFound_ShouldThrowException() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        HttpServletResponse response = mock(HttpServletResponse.class);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login(new LoginRequest("ghost", "123"), response));
        assertEquals("wrong user or password", ex.getMessage());
    }

    // --- WRONG PASSWORD ---
    @Test
    void login_WrongPassword_ShouldThrowException() {
        User user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("encoded_pass");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded_pass")).thenReturn(false);
        HttpServletResponse response = mock(HttpServletResponse.class);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login(new LoginRequest("testuser", "wrong"), response));
        assertEquals("wrong user or password", ex.getMessage());
    }

    // --- NO ROLES ---
    @Test
    void login_NoRoles_ShouldThrowNoSuchElementException() {
        User user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("encoded_pass");
        user.setRoles(Collections.emptySet());
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded_pass")).thenReturn(true);
        HttpServletResponse response = mock(HttpServletResponse.class);

        assertThrows(NoSuchElementException.class,
                () -> authService.login(new LoginRequest("testuser", "123456"), response));
    }

    // --- REFRESH TOKEN SUCCESS ---
    @Test
    void refreshToken_Success_ShouldReturnNewAccessToken() {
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

        String newAccessToken = authService.refreshToken(request);

        assertEquals("new_token", newAccessToken);
    }

    // --- NO COOKIES ---
    @Test
    void refreshToken_NoCookies_ShouldThrowException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(null);

        assertThrows(RuntimeException.class, () -> authService.refreshToken(request));
    }

    // --- TOKEN NOT FOUND ---
    @Test
    void refreshToken_TokenNotFound_ShouldThrowException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Cookie cookie = new Cookie("refreshToken", "invalid");
        when(request.getCookies()).thenReturn(new Cookie[]{cookie});
        when(refreshTokenRepository.findByToken("invalid")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.refreshToken(request));
    }

    // --- TOKEN EXPIRED/REVOKED ---
    @Test
    void refreshToken_ExpiredOrRevoked_ShouldThrowException() {
        User user = new User();
        user.setUsername("testuser");

        RefreshToken expiredToken = RefreshToken.builder()
                .token("expired")
                .user(user)
                .expiresAt(LocalDateTime.now().minusDays(1))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByToken("expired")).thenReturn(Optional.of(expiredToken));
        HttpServletRequest request = mock(HttpServletRequest.class);
        Cookie cookie = new Cookie("refreshToken", "expired");
        when(request.getCookies()).thenReturn(new Cookie[]{cookie});

        assertThrows(RuntimeException.class, () -> authService.refreshToken(request));
    }


}
