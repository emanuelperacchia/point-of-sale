package com.pos.system.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AdminLogControllerTest {

    private AdminLogController adminLogController;

    @BeforeEach
    void setUp() {
        adminLogController = new AdminLogController();
        // Setear logDir a un directorio que no existe para probar el flujo de error
        ReflectionTestUtils.setField(adminLogController, "logDir", "./logs-test-inexistente");
    }

    // =====================
    // getLogs tests
    // =====================

    @Test
    void getLogs_WithInvalidLevel_ShouldReturnBadRequest() {
        // Given
        String nivelInvalido = "INVALIDO";

        // When
        ResponseEntity<Map<String, Object>> result = adminLogController.getLogs(
                nivelInvalido, null, null, 100);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().containsKey("error"));
        assertTrue(result.getBody().get("error").toString().contains("Nivel inválido"));
    }

    @Test
    void getLogs_WithValidLevelAndNoLogDirectory_ShouldReturnEmptyEntries() {
        // Given - logDir apunta a un directorio que no existe

        // When
        ResponseEntity<Map<String, Object>> result = adminLogController.getLogs(
                null, null, null, 100);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().containsKey("entries"));
        assertTrue(result.getBody().containsKey("total"));
        assertEquals(0, result.getBody().get("total"));
        assertTrue(((List<?>) result.getBody().get("entries")).isEmpty());
    }

    @Test
    void getLogs_WithValidLevelError_ShouldReturnOk() {
        // Given

        // When
        ResponseEntity<Map<String, Object>> result = adminLogController.getLogs(
                "ERROR", null, null, 100);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().containsKey("entries"));
        assertTrue(result.getBody().containsKey("total"));
        assertEquals("ERROR", result.getBody().get("nivel"));
    }

    @Test
    void getLogs_WithNullLevel_ShouldReturnAllEntries() {
        // Given

        // When
        ResponseEntity<Map<String, Object>> result = adminLogController.getLogs(
                null, null, null, 100);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("ALL", result.getBody().get("nivel"));
    }

    @Test
    void getLogs_WithLowercaseLevel_ShouldAcceptIt() {
        // Given

        // When
        ResponseEntity<Map<String, Object>> result = adminLogController.getLogs(
                "warn", null, null, 100);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("WARN", result.getBody().get("nivel"));
    }

    // =====================
    // helpers
    // =====================

}
