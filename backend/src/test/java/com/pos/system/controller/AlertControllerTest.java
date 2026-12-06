package com.pos.system.controller;

import com.pos.system.dto.response.AlertResponse;
import com.pos.system.dto.response.LowStockReportResponse;
import com.pos.system.service.AlertService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertControllerTest {

    private AlertController alertController;

    @Mock private AlertService alertService;

    private AlertResponse alertResponse;
    private LowStockReportResponse lowStockReport;

    @BeforeEach
    void setUp() {
        alertController = new AlertController(alertService);

        alertResponse = AlertResponse.builder()
                .id(1L)
                .productId(10L)
                .productName("Producto Test")
                .tipo("STOCK_BAJO")
                .mensaje("Stock bajo mínimo")
                .resuelto(false)
                .build();

        lowStockReport = LowStockReportResponse.builder()
                .productoId(10L)
                .nombreProducto("Producto Test")
                .stockActual(BigDecimal.valueOf(5))
                .stockMinimo(BigDecimal.valueOf(10))
                .build();
    }

    // =====================
    // getActiveAlerts tests
    // =====================

    @Test
    void getActiveAlerts_WhenAlertsExist_ShouldReturnOk() {
        // Given
        Page<AlertResponse> page = new PageImpl<>(List.of(alertResponse));
        when(alertService.getActiveAlerts(any(Pageable.class))).thenReturn(page);

        // When
        ResponseEntity<Page<AlertResponse>> result = alertController.getActiveAlerts(null);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().getTotalElements());
        assertEquals("Producto Test", result.getBody().getContent().get(0).getProductName());
    }

    @Test
    void getActiveAlerts_WhenEmpty_ShouldReturnEmptyPage() {
        // Given
        Page<AlertResponse> page = new PageImpl<>(List.of());
        when(alertService.getActiveAlerts(any(Pageable.class))).thenReturn(page);

        // When
        ResponseEntity<Page<AlertResponse>> result = alertController.getActiveAlerts(null);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // getUnreadAlerts tests
    // =====================

    @Test
    void getUnreadAlerts_WhenAlertsExist_ShouldReturnOk() {
        // Given
        when(alertService.getUnreadAlerts()).thenReturn(List.of(alertResponse));

        // When
        ResponseEntity<List<AlertResponse>> result = alertController.getUnreadAlerts();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals("Producto Test", result.getBody().get(0).getProductName());
    }

    @Test
    void getUnreadAlerts_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(alertService.getUnreadAlerts()).thenReturn(List.of());

        // When
        ResponseEntity<List<AlertResponse>> result = alertController.getUnreadAlerts();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // getAlertCounts tests
    // =====================

    @Test
    void getAlertCounts_ShouldReturnCounts() {
        // Given
        when(alertService.countActiveAlerts()).thenReturn(5L);
        when(alertService.countUnreadAlerts()).thenReturn(3L);

        // When
        ResponseEntity<Map<String, Long>> result = alertController.getAlertCounts();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(5L, result.getBody().get("active"));
        assertEquals(3L, result.getBody().get("unread"));
    }

    // =====================
    // markAsRead tests
    // =====================

    @Test
    void markAsRead_WhenExists_ShouldReturnOk() {
        // Given
        when(alertService.markAsRead(1L)).thenReturn(alertResponse);

        // When
        ResponseEntity<AlertResponse> result = alertController.markAsRead(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        verify(alertService).markAsRead(1L);
    }

    @Test
    void markAsRead_WhenNotFound_ShouldThrowException() {
        // Given
        when(alertService.markAsRead(anyLong())).thenThrow(new RuntimeException("Alerta no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> alertController.markAsRead(99L));
    }

    // =====================
    // resolveAlert tests
    // =====================

    @Test
    void resolveAlert_WhenExists_ShouldReturnOk() {
        // Given
        when(alertService.resolveAlert(anyLong(), anyLong())).thenReturn(alertResponse);

        // When
        ResponseEntity<AlertResponse> result = alertController.resolveAlert(1L, 1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        verify(alertService).resolveAlert(1L, 1L);
    }

    @Test
    void resolveAlert_WhenNotFound_ShouldThrowException() {
        // Given
        when(alertService.resolveAlert(anyLong(), anyLong())).thenThrow(new RuntimeException("Alerta no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> alertController.resolveAlert(99L, 1L));
    }

    // =====================
    // getLowStockReport tests
    // =====================

    @Test
    void getLowStockReport_WhenReportExists_ShouldReturnOk() {
        // Given
        when(alertService.getLowStockReport()).thenReturn(lowStockReport);

        // When
        ResponseEntity<LowStockReportResponse> result = alertController.getLowStockReport();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(10L, result.getBody().getProductoId());
        assertEquals("Producto Test", result.getBody().getNombreProducto());
    }

    // =====================
    // helpers
    // =====================

}
