package com.pos.system.service;

import com.pos.system.dto.response.JournalEntryResponse;
import com.pos.system.entity.*;
import com.pos.system.exception.BadRequestException;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.AccountingEntryTemplateRepository;
import com.pos.system.repository.AccountingJournalEntryRepository;
import com.pos.system.repository.AccountingJournalLineRepository;
import com.pos.system.service.WebhookDispatcherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountingServiceTest {

    @Mock private AccountingEntryTemplateRepository templateRepository;
    @Mock private AccountingJournalEntryRepository entryRepository;
    @Mock private AccountingJournalLineRepository lineRepository;
    @Mock private WebhookDispatcherService webhookDispatcherService;

    private AccountingService accountingService;

    @BeforeEach
    void setUp() {
        accountingService = new AccountingService(
                templateRepository, entryRepository, lineRepository, webhookDispatcherService
        );
    }

    // =====================
    // getJournal tests
    // =====================

    @Test
    void getJournal_WhenEntriesExist_ShouldReturnList() {
        // Given
        AccountingJournalEntry entry = AccountingJournalEntry.builder()
                .id(1L)
                .fecha(LocalDate.of(2024, 1, 15))
                .descripcion("Asiento de prueba")
                .referenciaId(100L)
                .referenciaType("VENTA")
                .estado("GENERADO")
                .build();
        when(entryRepository.findByFechaBetweenOrderByFechaAsc(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)))
                .thenReturn(List.of(entry));

        // When
        List<JournalEntryResponse> result = accountingService.getJournal(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("VENTA", result.get(0).getReferenciaType());
    }

    @Test
    void getJournal_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(entryRepository.findByFechaBetweenOrderByFechaAsc(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)))
                .thenReturn(List.of());

        // When
        List<JournalEntryResponse> result = accountingService.getJournal(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // findEntryByReferencia tests
    // =====================

    @Test
    void findEntryByReferencia_WhenExists_ShouldReturnEntry() {
        // Given
        AccountingJournalEntry entry = AccountingJournalEntry.builder()
                .id(1L)
                .fecha(LocalDate.now())
                .descripcion("Asiento")
                .referenciaId(100L)
                .referenciaType("VENTA")
                .estado("GENERADO")
                .build();
        when(entryRepository.findByReferencia(100L, "VENTA"))
                .thenReturn(java.util.Optional.of(entry));

        // When
        JournalEntryResponse result = accountingService.findEntryByReferencia(100L, "VENTA");

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("VENTA", result.getReferenciaType());
        assertEquals("GENERADO", result.getEstado());
    }

    @Test
    void findEntryByReferencia_WhenNotFound_ShouldThrowException() {
        // Given
        when(entryRepository.findByReferencia(99L, "VENTA"))
                .thenReturn(java.util.Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> accountingService.findEntryByReferencia(99L, "VENTA"));
    }

    // =====================
    // generateEntry tests
    // =====================

    @Test
    void generateEntry_WhenEntryAlreadyExists_ShouldReturnExisting() {
        // Given
        AccountingJournalEntry existing = AccountingJournalEntry.builder()
                .id(5L)
                .fecha(LocalDate.now())
                .descripcion("Asiento existente")
                .referenciaId(200L)
                .referenciaType("VENTA")
                .estado("GENERADO")
                .build();
        when(entryRepository.existsByReferenciaIdAndReferenciaType(200L, "VENTA")).thenReturn(true);
        when(entryRepository.findByReferencia(200L, "VENTA"))
                .thenReturn(java.util.Optional.of(existing));

        // When
        JournalEntryResponse result = accountingService.generateEntry(
                "VENTA", 200L, "Asiento de venta", Map.of());

        // Then
        assertNotNull(result);
        assertEquals(5L, result.getId());
        verify(entryRepository).existsByReferenciaIdAndReferenciaType(200L, "VENTA");
        verify(entryRepository).findByReferencia(200L, "VENTA");
    }

    @Test
    void generateEntry_WhenEventoInvalido_ShouldThrowException() {
        // Given
        when(entryRepository.existsByReferenciaIdAndReferenciaType(1L, "INVALIDO"))
                .thenReturn(false);

        // When / Then
        assertThrows(BadRequestException.class,
                () -> accountingService.generateEntry("INVALIDO", 1L, "Test", Map.of()));
    }

    @Test
    void generateEntry_WhenTemplateNotFound_ShouldThrowException() {
        // Given
        when(entryRepository.existsByReferenciaIdAndReferenciaType(1L, "VENTA")).thenReturn(false);
        when(templateRepository.findByEventoOrigenAndActivoTrue(
                com.pos.system.entity.AccountingEntryTemplate.EventoOrigen.VENTA))
                .thenReturn(java.util.Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> accountingService.generateEntry("VENTA", 1L, "Test", Map.of()));
    }

    // =====================
    // helpers
    // =====================

}
