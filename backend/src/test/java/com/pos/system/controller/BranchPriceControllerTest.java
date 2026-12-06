package com.pos.system.controller;

import com.pos.system.dto.request.BranchPriceRequest;
import com.pos.system.dto.response.BranchPriceResponse;
import com.pos.system.security.UserDetailsImpl;
import com.pos.system.service.BranchPriceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchPriceControllerTest {

    @Mock private BranchPriceService branchPriceService;

    private BranchPriceController branchPriceController;

    private BranchPriceResponse priceResponse;

    @BeforeEach
    void setUp() {
        branchPriceController = new BranchPriceController(branchPriceService);

        priceResponse = BranchPriceResponse.builder()
                .id(1L)
                .branchId(1L)
                .productId(1L)
                .productName("Producto Test")
                .productSku("PROD-001")
                .precio(new BigDecimal("1200.00"))
                .precioGlobal(new BigDecimal("1000.00"))
                .vigenciaDesde(LocalDate.of(2024, 1, 1))
                .vigenciaHasta(LocalDate.of(2024, 12, 31))
                .activo(true)
                .build();
    }

    // =====================
    // create tests
    // =====================

    @Test
    void create_WithValidData_ShouldReturnCreated() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .email("admin@test.com")
                .password("password")
                .build();
        when(branchPriceService.create(1L, request, 1L)).thenReturn(priceResponse);

        // When
        ResponseEntity<BranchPriceResponse> result = branchPriceController.create(1L, request, userDetails);

        // Then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals(1L, result.getBody().getBranchId());
        verify(branchPriceService).create(1L, request, 1L);
    }

    // =====================
    // getByBranch tests
    // =====================

    @Test
    void getByBranch_WhenExist_ShouldReturnOk() {
        // Given
        when(branchPriceService.getByBranch(1L)).thenReturn(List.of(priceResponse));

        // When
        ResponseEntity<List<BranchPriceResponse>> result = branchPriceController.getByBranch(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals(1L, result.getBody().get(0).getId());
    }

    @Test
    void getByBranch_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(branchPriceService.getByBranch(1L)).thenReturn(List.of());

        // When
        ResponseEntity<List<BranchPriceResponse>> result = branchPriceController.getByBranch(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // getById tests
    // =====================

    @Test
    void getById_WhenExists_ShouldReturnOk() {
        // Given
        when(branchPriceService.getById(1L, 1L)).thenReturn(priceResponse);

        // When
        ResponseEntity<BranchPriceResponse> result = branchPriceController.getById(1L, 1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchPriceService.getById(1L, 99L)).thenThrow(new RuntimeException("Precio no encontrado"));

        // When / Then
        assertThrows(RuntimeException.class, () -> branchPriceController.getById(1L, 99L));
    }

    // =====================
    // update tests
    // =====================

    @Test
    void update_WhenValidData_ShouldReturnOk() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        when(branchPriceService.update(1L, 1L, request)).thenReturn(priceResponse);

        // When
        ResponseEntity<BranchPriceResponse> result = branchPriceController.update(1L, 1L, request);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        verify(branchPriceService).update(1L, 1L, request);
    }

    // =====================
    // delete tests
    // =====================

    @Test
    void delete_WhenExists_ShouldReturnNoContent() {
        // Given
        // No setup needed for void method

        // When
        ResponseEntity<Void> result = branchPriceController.delete(1L, 1L);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(branchPriceService).delete(1L, 1L);
    }

    @Test
    void delete_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchPriceService.delete(1L, 99L)).thenThrow(new RuntimeException("Precio no encontrado"));

        // When / Then
        assertThrows(RuntimeException.class, () -> branchPriceController.delete(1L, 99L));
    }

    // =====================
    // syncGlobal tests
    // =====================

    @Test
    void syncGlobal_ShouldReturnOk() {
        // Given
        // No setup needed for void method

        // When
        ResponseEntity<Void> result = branchPriceController.syncGlobal(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(branchPriceService).syncGlobal(1L);
    }

    // =====================
    // helpers
    // =====================

    private BranchPriceRequest buildValidRequest() {
        BranchPriceRequest request = new BranchPriceRequest();
        request.setProductId(1L);
        request.setPrecio(new BigDecimal("1200.00"));
        request.setVigenciaDesde(LocalDate.of(2024, 1, 1));
        request.setVigenciaHasta(LocalDate.of(2024, 12, 31));
        return request;
    }

}
