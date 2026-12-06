package com.pos.system.service;

import com.pos.system.dto.response.AuditLogResponse;
import com.pos.system.entity.AuditLog;
import com.pos.system.entity.AuditLog.AuditAction;
import com.pos.system.repository.AuditLogRepository;
import com.pos.system.service.impl.AuditServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock private AuditLogRepository auditLogRepository;

    private AuditServiceImpl auditService;

    private AuditLog auditLog;

    @BeforeEach
    void setUp() {
        auditService = new AuditServiceImpl(auditLogRepository);

        auditLog = AuditLog.builder()
                .id(1L)
                .userId(1L)
                .action(AuditAction.LOGIN)
                .entityType("USER")
                .entityId(1L)
                .oldValue(null)
                .newValue(null)
                .ipAddress("192.168.1.1")
                .userAgent("Mozilla/5.0")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // =====================
    // log tests
    // =====================

    @Test
    void log_WithValidData_ShouldSaveAuditLog() {
        // Given
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(auditLog);

        // When
        auditService.log(1L, AuditAction.LOGIN, "USER", 1L, null, null, "192.168.1.1", "Mozilla/5.0");

        // Then
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    // =====================
    // logLogin tests
    // =====================

    @Test
    void logLogin_ShouldCallLogWithLoginAction() {
        // Given
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(auditLog);

        // When
        auditService.logLogin(1L, "192.168.1.1", "Mozilla/5.0");

        // Then
        verify(auditLogRepository).save(argThat -> {
            AuditLog log = (AuditLog) argThat;
            return log.getAction() == AuditAction.LOGIN
                    && log.getUserId().equals(1L)
                    && log.getEntityType().equals("USER")
                    && log.getIpAddress().equals("192.168.1.1");
        });
    }

    // =====================
    // logLogout tests
    // =====================

    @Test
    void logLogout_ShouldCallLogWithLogoutAction() {
        // Given
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(auditLog);

        // When
        auditService.logLogout(1L, "192.168.1.1");

        // Then
        verify(auditLogRepository).save(argThat -> {
            AuditLog log = (AuditLog) argThat;
            return log.getAction() == AuditAction.LOGOUT
                    && log.getUserId().equals(1L)
                    && log.getEntityType().equals("USER")
                    && log.getIpAddress().equals("192.168.1.1");
        });
    }

    // =====================
    // logFailedLogin tests
    // =====================

    @Test
    void logFailedLogin_ShouldSaveFailedLoginAuditLog() {
        // Given
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(auditLog);

        // When
        auditService.logFailedLogin("usuario@test.com", "192.168.1.1");

        // Then
        verify(auditLogRepository).save(argThat -> {
            AuditLog log = (AuditLog) argThat;
            return log.getAction() == AuditAction.FAILED_LOGIN
                    && log.getUserId() == null
                    && log.getEntityType().equals("USER")
                    && log.getNewValue().equals("usuario@test.com")
                    && log.getIpAddress().equals("192.168.1.1");
        });
    }

    // =====================
    // getAuditLogs tests
    // =====================

    @Test
    void getAuditLogs_WhenLogsExist_ShouldReturnPage() {
        // Given
        Page<AuditLog> page = new PageImpl<>(List.of(auditLog));
        when(auditLogRepository.findWithFilters(
                1L, AuditAction.LOGIN, "USER",
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 1, 31, 23, 59),
                any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<AuditLogResponse> result = auditService.getAuditLogs(
                1L, AuditAction.LOGIN, "USER",
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 1, 31, 23, 59),
                org.springframework.data.domain.Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
        assertEquals(AuditAction.LOGIN, result.getContent().get(0).getAction());
    }

    @Test
    void getAuditLogs_WhenEmpty_ShouldReturnEmptyPage() {
        // Given
        Page<AuditLog> page = new PageImpl<>(List.of());
        when(auditLogRepository.findWithFilters(
                any(Long.class), any(AuditAction.class), anyString(),
                any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<AuditLogResponse> result = auditService.getAuditLogs(
                null, null, null, null, null,
                org.springframework.data.domain.Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
    }

    // =====================
    // helpers
    // =====================

}
