package com.pos.system.service;

import com.pos.system.entity.SystemBackup;
import com.pos.system.repository.SystemBackupRepository;
import com.pos.system.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BackupServiceTest {

    @Mock private SystemBackupRepository systemBackupRepository;
    @Mock private NotificationService notificationService;

    private BackupService backupService;

    @BeforeEach
    void setUp() {
        backupService = new BackupService(systemBackupRepository, notificationService);
        ReflectionTestUtils.setField(backupService, "dbUrl", "jdbc:postgresql://localhost:5432/pos_db");
        ReflectionTestUtils.setField(backupService, "dbUser", "pos_user");
        ReflectionTestUtils.setField(backupService, "dbPassword", "pos_pass");
        ReflectionTestUtils.setField(backupService, "backupDir", "./backups-test");
    }

    // =====================
    // extractDbName tests
    // =====================

    @Test
    void extractDbName_WithStandardUrl_ShouldExtractDbName() {
        // Given
        ReflectionTestUtils.setField(backupService, "dbUrl", "jdbc:postgresql://localhost:5432/pos_db");

        // When
        String dbName = invokeExtractDbName("jdbc:postgresql://localhost:5432/pos_db");

        // Then
        assertEquals("pos_db", dbName);
    }

    @Test
    void extractDbName_WithQueryParams_ShouldExtractDbNameBeforeQuery() {
        // Given
        // When
        String dbName = invokeExtractDbName("jdbc:postgresql://localhost:5432/pos_db?options=...);

        // Then
        assertEquals("pos_db", dbName);
    }

    @Test
    void extractDbName_WithNoSlash_ShouldReturnDefault() {
        // Given
        // When
        String dbName = invokeExtractDbName("invalid-url");

        // Then
        assertEquals("pos_db", dbName);
    }

    // =====================
    // listarBackups tests
    // =====================

    @Test
    void listarBackups_WhenBackupsExist_ShouldReturnList() {
        // Given
        SystemBackup backup = SystemBackup.builder()
                .id(1L)
                .filename("pos_backup_20240115_120000.sql.gz")
                .fileSize(1024L)
                .ubicacion("./backups-test/pos_backup_20240115_120000.sql.gz")
                .tipoStorage("LOCAL")
                .creadoPor(1L)
                .build();
        when(systemBackupRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(backup));

        // When
        List<SystemBackup> result = backupService.listarBackups();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("pos_backup_20240115_120000.sql.gz", result.get(0).getFilename());
        assertEquals("LOCAL", result.get(0).getTipoStorage());
    }

    @Test
    void listarBackups_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(systemBackupRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

        // When
        List<SystemBackup> result = backupService.listarBackups();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // scheduledBackup tests
    // =====================

    @Test
    void scheduledBackup_ShouldCallEjecutarBackup() {
        // Given
        SystemBackup backup = SystemBackup.builder()
                .id(1L)
                .filename("pos_backup_20240115_120000.sql.gz")
                .fileSize(1024L)
                .build();
        when(backupService.ejecutarBackup("SCHEDULED", null)).thenReturn(backup);

        // When
        backupService.scheduledBackup();

        // Then
        verify(backupService).ejecutarBackup("SCHEDULED", null);
    }

    // =====================
    // helpers
    // =====================

    private String invokeExtractDbName(String url) {
        try {
            java.lang.reflect.Method method = BackupService.class.getDeclaredMethod("extractDbName", String.class);
            method.setAccessible(true);
            return (String) method.invoke(backupService, url);
        } catch (Exception e) {
            throw new RuntimeException("Error invoking extractDbName", e);
        }
    }

}
