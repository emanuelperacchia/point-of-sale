package com.pos.system.service.impl;

import com.pos.system.dto.request.BranchPriceRequest;
import com.pos.system.dto.response.BranchPriceResponse;
import com.pos.system.entity.BranchPrice;
import com.pos.system.entity.Product;
import com.pos.system.exception.BadRequestException;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.BranchPriceRepository;
import com.pos.system.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchPriceServiceImplTest {

    @Mock private BranchPriceRepository branchPriceRepository;
    @Mock private ProductRepository productRepository;

    private BranchPriceServiceImpl branchPriceService;

    private BranchPrice branchPrice;
    private Product product;

    @BeforeEach
    void setUp() {
        branchPriceService = new BranchPriceServiceImpl(branchPriceRepository, productRepository);

        product = Product.builder()
                .id(1L)
                .sku("PROD-001")
                .name("Producto Test")
                .price(BigDecimal.valueOf("1000.00"))
                .build();

        branchPrice = BranchPrice.builder()
                .id(1L)
                .branchId(1L)
                .productId(1L)
                .precio(new BigDecimal("1200.00"))
                .vigenciaDesde(LocalDate.of(2024, 1, 1))
                .vigenciaHasta(LocalDate.of(2024, 12, 31))
                .creadoPor(1L)
                .activo(true)
                .build();
    }

    // =====================
    // create tests
    // =====================

    @Test
    void create_WithValidData_ShouldCreateAndReturn() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));
        when(branchPriceRepository.findByBranchIdAndProductIdAndActivoTrue(1L, 1L)).thenReturn(Optional.empty());
        when(branchPriceRepository.save(any(BranchPrice.class))).thenAnswer(invocation -> {
            BranchPrice bp = invocation.getArgument(0);
            bp.setId(1L);
            return bp;
        });

        // When
        BranchPriceResponse result = branchPriceService.create(1L, request, 1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getBranchId());
        assertEquals(1L, result.getProductId());
        assertEquals(new BigDecimal("1200.00"), result.getPrecio());
        verify(branchPriceRepository).save(any(BranchPrice.class));
    }

    @Test
    void create_WhenProductNotFound_ShouldThrowException() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> branchPriceService.create(1L, request, 1L));
    }

    @Test
    void create_WhenVigenciaHastaBeforeVigenciaDesde_ShouldThrowException() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        request.setVigenciaDesde(LocalDate.of(2024, 12, 31));
        request.setVigenciaHasta(LocalDate.of(2024, 1, 1));
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));

        // When / Then
        assertThrows(BadRequestException.class,
                () -> branchPriceService.create(1L, request, 1L));
    }

    @Test
    void create_WhenExistingActivePrice_ShouldThrowException() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));
        when(branchPriceRepository.findByBranchIdAndProductIdAndActivoTrue(1L, 1L))
                .thenReturn(Optional.of(branchPrice));

        // When / Then
        assertThrows(BadRequestException.class,
                () -> branchPriceService.create(1L, request, 1L));
    }

    // =====================
    // getById tests
    // =====================

    @Test
    void getById_WhenExistsAndBelongsToBranch_ShouldReturn() {
        // Given
        when(branchPriceRepository.findById(1L)).thenReturn(Optional.of(branchPrice));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        BranchPriceResponse result = branchPriceService.getById(1L, 1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getBranchId());
        assertEquals(1L, result.getProductId());
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchPriceRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> branchPriceService.getById(1L, 99L));
    }

    @Test
    void getById_WhenBelongsToAnotherBranch_ShouldThrowException() {
        // Given
        BranchPrice otherBranchPrice = BranchPrice.builder()
                .id(1L)
                .branchId(2L)
                .productId(1L)
                .build();
        when(branchPriceRepository.findById(1L)).thenReturn(Optional.of(otherBranchPrice));

        // When / Then
        assertThrows(BadRequestException.class,
                () -> branchPriceService.getById(1L, 1L));
    }

    // =====================
    // getByBranch tests
    // =====================

    @Test
    void getByBranch_WhenExist_ShouldReturnList() {
        // Given
        when(branchPriceRepository.findByBranchIdAndActivoTrue(1L)).thenReturn(List.of(branchPrice));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        List<BranchPriceResponse> result = branchPriceService.getByBranch(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(1L, result.get(0).getBranchId());
    }

    @Test
    void getByBranch_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(branchPriceRepository.findByBranchIdAndActivoTrue(1L)).thenReturn(List.of());

        // When
        List<BranchPriceResponse> result = branchPriceService.getByBranch(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // update tests
    // =====================

    @Test
    void update_WhenExistsAndBelongsToBranch_ShouldUpdate() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        request.setPrecio(new BigDecimal("1500.00"));
        when(branchPriceRepository.findById(1L)).thenReturn(Optional.of(branchPrice));
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));
        when(branchPriceRepository.save(any(BranchPrice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BranchPriceResponse result = branchPriceService.update(1L, 1L, request);

        // Then
        assertNotNull(result);
        assertEquals(new BigDecimal("1500.00"), result.getPrecio());
        verify(branchPriceRepository).save(any(BranchPrice.class));
    }

    @Test
    void update_WhenNotFound_ShouldThrowException() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        when(branchPriceRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> branchPriceService.update(1L, 99L, request));
    }

    @Test
    void update_WhenBelongsToAnotherBranch_ShouldThrowException() {
        // Given
        BranchPriceRequest request = buildValidRequest();
        BranchPrice otherBranchPrice = BranchPrice.builder()
                .id(1L)
                .branchId(2L)
                .productId(1L)
                .build();
        when(branchPriceRepository.findById(1L)).thenReturn(Optional.of(otherBranchPrice));

        // When / Then
        assertThrows(BadRequestException.class,
                () -> branchPriceService.update(1L, 1L, request));
    }

    // =====================
    // delete tests
    // =====================

    @Test
    void delete_WhenExists_ShouldSoftDelete() {
        // Given
        when(branchPriceRepository.findById(1L)).thenReturn(Optional.of(branchPrice));
        when(branchPriceRepository.save(any(BranchPrice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        branchPriceService.delete(1L, 1L);

        // Then
        verify(branchPriceRepository).save(any(BranchPrice.class));
    }

    @Test
    void delete_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchPriceRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class,
                () -> branchPriceService.delete(1L, 99L));
    }

    // =====================
    // syncGlobal tests
    // =====================

    @Test
    void syncGlobal_ShouldDeactivateAllPricesForBranch() {
        // Given
        when(branchPriceRepository.desactivarTodosPorBranch(1L)).thenReturn(3);

        // When
        branchPriceService.syncGlobal(1L);

        // Then
        verify(branchPriceRepository).desactivarTodosPorBranch(1L);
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
