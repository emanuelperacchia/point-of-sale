package com.pos.system.controller.accounting;

import com.pos.system.dto.response.JournalEntryResponse;
import com.pos.system.service.AccountingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountingControllerTest {

    @Mock private AccountingService accountingService;

    private AccountingController accountingController;

    private JournalEntryResponse entry;

    @BeforeEach
    void setUp() {
        accountingController = new AccountingController();
        ReflectionTestUtils.setField(accountingController, "accountingService", accountingService);

        entry = JournalEntryResponse.builder()
                .id(1L)
                .fecha(LocalDate.now())
                .descripcion("Asiento de prueba")
                .referenciaId(100L)
                .referenciaType("VENTA")
                .estado("GENERADO")
                .build();
    }

    // =====================
    // getAllEntries tests
    // =====================

    @Test
    void getAllEntries_WhenEntriesExist_ShouldReturnOk() {
        // Given
        when(accountingService.getAllEntries()).thenReturn(List.of(entry));

        // When
        ResponseEntity<List<JournalEntryResponse>> result = accountingController.getAllEntries();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals(1L, result.getBody().get(0).getId());
        verify(accountingService).getAllEntries();
    }

    @Test
    void getAllEntries_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(accountingService.getAllEntries()).thenReturn(List.of());

        // When
        ResponseEntity<List<JournalEntryResponse>> result = accountingController.getAllEntries();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // getEntryById tests
    // =====================

    @Test
    void getEntryById_WhenExists_ShouldReturnOk() {
        // Given
        when(accountingService.getEntryById(1L)).thenReturn(entry);

        // When
        ResponseEntity<JournalEntryResponse> result = accountingController.getEntryById(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("VENTA", result.getBody().getReferenciaType());
    }

    @Test
    void getEntryById_WhenNotFound_ShouldThrowException() {
        // Given
        when(accountingService.getEntryById(99L)).thenThrow(new RuntimeException("Asiento no encontrado"));

        // When / Then
        assertThrows(RuntimeException.class, () -> accountingController.getEntryById(99L));
    }

    // =====================
    // helpers
    // =====================

}
