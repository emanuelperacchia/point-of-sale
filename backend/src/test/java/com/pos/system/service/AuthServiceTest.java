package com.pos.system.service;

import com.pos.system.dto.request.LoginRequest;
import com.pos.system.dto.request.RefreshTokenRequest;
import com.pos.system.dto.request.RegisterRequest;
import com.pos.system.dto.response.AuthResponse;
import com.pos.system.dto.response.UserResponse;
import com.pos.system.entity.Role;
import com.pos.system.entity.User;
import com.pos.system.exception.AuthenticationException;
import com.pos.system.exception.BadRequestException;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.RoleRepository;
import com.pos.system.repository.UserBranchRepository;
import com.pos.system.repository.UserRepository;
import com.pos.system.security.UserDetailsImpl;
import com.pos.system.service.impl.AuthServiceImpl;
import com.pos.system.service.JwtService;
import com.pos.system.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private AuditService auditService;
    @Mock private BranchRepository branchRepository;
    @Mock private UserBranchRepository userBranchRepository;

    private AuthServiceImpl authService;

    private User user;
    private Role roleCajero;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository, roleRepository, jwtService, refreshTokenService,
                passwordEncoder, authenticationManager, auditService,
                branchRepository, userBranchRepository
        );

        user = User.builder()
                .id(1L)
                .email("admin@test.com")
                .password("encoded")
                .firstName("Admin")
                .lastName("User")
                .active(true)
                .emailVerified(true)
                .termsAccepted(true)
                .build();

        roleCajero = Role.builder()
                .id(1L)
                .name(Role.RoleName.CAJERO)
                .build();
    }

    // =====================
    // register tests
    // =====================

    @Test
    void register_WithValidData_ShouldCreateUser() {
        // Given
        RegisterRequest request = buildValidRegisterRequest();
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName(Role.RoleName.CAJERO)).thenReturn(Optional.of(roleCajero));
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(branchRepository.findByActivaTrue()).thenReturn(List.of());
        when(jwtService.generateToken(any(User.class), any(Long.class))).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn("refresh-token");

        // When
        AuthResponse result = authService.register(request);

        // Then
        assertNotNull(result);
        assertEquals("access-token", result.getAccessToken());
        assertEquals("refresh-token", result.getRefreshToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(1L, result.getUserId());
        assertEquals("admin@test.com", result.getEmail());
        verify(userRepository).findByEmail("admin@test.com");
        verify(roleRepository).findByName(Role.RoleName.CAJERO);
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_WithExistingEmail_ShouldThrowException() {
        // Given
        RegisterRequest request = buildValidRegisterRequest();
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(user));

        // When / Then
        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository).findByEmail("admin@test.com");
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(userRepository);
    }

    // =====================
    // logout tests
    // =====================

    @Test
    void logout_WithValidToken_ShouldRevokeToken() {
        // Given
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("valid-token");

        // When
        authService.logout(request, 1L, "192.168.1.1");

        // Then
        verify(refreshTokenService).findByToken("valid-token");
        verify(auditService).logLogout(1L, "192.168.1.1");
    }

    @Test
    void logout_WithNullToken_ShouldNotCallRevoke() {
        // Given
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(null);

        // When
        authService.logout(request, null, "192.168.1.1");

        // Then
        verifyNoInteractions(refreshTokenService);
        verifyNoInteractions(auditService);
    }

    // =====================
    // helpers
    // =====================

    private RegisterRequest buildValidRegisterRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("admin@test.com");
        request.setPassword("password123");
        request.setFirstName("Admin");
        request.setLastName("User");
        request.setPhone("123456789");
        request.setTermsAccepted(true);
        return request;
    }
}
