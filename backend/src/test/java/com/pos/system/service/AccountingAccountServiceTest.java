package com.pos.system.service;

import com.pos.system.dto.request.AccountingAccountRequest;
import com.pos.system.dto.response.AccountingAccountResponse;
import com.pos.system.entity.AccountingAccount;
import com.pos.system.exception.BadRequestException;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.AccountingAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountingAccountServiceTest {

    @Mock private AccountingAccountRepository repository;

    private AccountingAccountService accountingAccountService;

    private AccountingAccount account;

    @BeforeEach
    void setUp() {
        accountingAccountService = new AccountingAccountService(repository);

        account = AccountingAccount.builder()
                .id(1L)
                .codigo("1.1.1")
                .nombre("Caja")
                .tipo(AccountingAccount.Tipo.ACTIVO)
                .nivel(1)
                .activa(true)
                .build();
    }

    // =====================
    // create tests
    // =====================

    @Test
    void create_WithValidData_ShouldCreateAndReturn() {
        // Given
        AccountingAccountRequest request = buildValidRequest();
        when(repository.findByCodigo("1.1.1")).thenReturn(Optional.empty());
        when(repository.save(any(AccountingAccount.class))).thenAnswer(invocation -> {
            AccountingAccount a = invocation.getArgument(0);
            a.setId(1L);
            return a;
        });

        // When
        AccountingAccountResponse result = accountingAccountService.create(request);

        // Then
        assertNotNull(result);
        assertEquals("1.1.1", result.getCodigo());
        assertEquals("Caja", result.getNombre());
        assertEquals("ACTIVO", result.getTipo());
        assertTrue(result.isActiva());
        verify(repository).findByCodigo("1.1.1");
        verify(repository).save(any(AccountingAccount.class));
    }

    @Test
    void create_WithDuplicateCodigo_ShouldThrowException() {
        // Given
        AccountingAccountRequest request = buildValidRequest();
        when(repository.findByCodigo("1.1.1")).thenReturn(Optional.of(account));

        // When / Then
        assertThrows(BadRequestException.class, () -> accountingAccountService.create(request));
        verify(repository).findByCodigo("1.1.1");
        verifyNoInteractions(repository);
    }

    @Test
    void create_WithInvalidTipo_ShouldThrowException() {
        // Given
        AccountingAccountRequest request = buildValidRequest();
        request.setTipo("INVALIDO");
        when(repository.findByCodigo("1.1.1")).thenReturn(Optional.empty());

        // When / Then
        assertThrows(BadRequestException.class, () -> accountingAccountService.create(request));
        verify(repository).findByCodigo("1.1.1");
        verifyNoMoreInteractions(repository);
    }

    @Test
    void create_WithCuentaPadre_ShouldLinkAndSetNivel() {
        // Given
        AccountingAccount cuentaPadre = AccountingAccount.builder()
                .id(10L)
                .codigo("1.1")
                .nombre("Cuenta Padre")
                .tipo(AccountingAccount.Tipo.ACTIVO)
                .nivel(1)
                .activa(true)
                .build();

        AccountingAccountRequest request = buildValidRequest();
        request.setCodigo("1.1.1");
        request.setCuentaPadreId(10L);
        request.setNivel(null);

        when(repository.findByCodigo("1.1.1")).thenReturn(Optional.empty());
        when(repository.findById(10L)).thenReturn(Optional.of(cuentaPadre));
        when(repository.save(any(AccountingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AccountingAccountResponse result = accountingAccountService.create(request);

        // Then
        assertNotNull(result);
        assertEquals(10L, result.getCuentaPadreId());
        assertEquals(Integer.valueOf(2), result.getNivel());
    }

    // =====================
    // listActive tests
    // =====================

    @Test
    void listActive_WhenExist_ShouldReturnList() {
        // Given
        when(repository.findByActivaTrueOrderByCodigo()).thenReturn(List.of(account));

        // When
        List<AccountingAccountResponse> result = accountingAccountService.listActive();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1.1.1", result.get(0).getCodigo());
    }

    @Test
    void listActive_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(repository.findByActivaTrueOrderByCodigo()).thenReturn(List.of());

        // When
        List<AccountingAccountResponse> result = accountingAccountService.listActive();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // getById tests
    // =====================

    @Test
    void getById_WhenExists_ShouldReturn() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        // When
        AccountingAccountResponse result = accountingAccountService.getById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("1.1.1", result.getCodigo());
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        // Given
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> accountingAccountService.getById(99L));
    }

    // =====================
    // update tests
    // =====================

    @Test
    void update_WhenExists_ShouldUpdateAndReturn() {
        // Given
        AccountingAccountRequest request = buildValidRequest();
        request.setNombre("Caja Actualizada");
        request.setActiva(false);

        when(repository.findById(1L)).thenReturn(Optional.of(account));
        when(repository.save(any(AccountingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AccountingAccountResponse result = accountingAccountService.update(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Caja Actualizada", result.getNombre());
        assertFalse(result.isActiva());
    }

    @Test
    void update_WhenNotFound_ShouldThrowException() {
        // Given
        AccountingAccountRequest request = buildValidRequest();
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> accountingAccountService.update(99L, request));
    }

    // =====================
    // helpers
    // =====================

    private AccountingAccountRequest buildValidRequest() {
        AccountingAccountRequest request = new AccountingAccountRequest();
        request.setCodigo("1.1.1");
        request.setNombre("Caja");
        request.setTipo("ACTIVO");
        request.setNivel(1);
        request.setActiva(true);
        return request;
    }
}
