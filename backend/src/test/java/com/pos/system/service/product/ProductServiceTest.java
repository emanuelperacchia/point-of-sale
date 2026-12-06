package com.pos.system.service.product;

import com.pos.system.dto.product.ProductRequest;
import com.pos.system.dto.product.ProductResponse;
import com.pos.system.entity.product.Product;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.product.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;

    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        productService.productRepository = productRepository;

        product = Product.builder()
                .id(1L)
                .sku("PROD-001")
                .name("Producto Test")
                .description("Descripción de prueba")
                .price(BigDecimal.valueOf(1500))
                .stock(BigDecimal.valueOf(100))
                .tipo(Product.ProductTipo.VENTA)
                .costoProduccion(BigDecimal.valueOf(800))
                .categoryId(1L)
                .active(true)
                .build();
    }

    // =====================
    // createProduct tests
    // =====================

    @Test
    void createProduct_WithValidData_ShouldCreateAndReturnProduct() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.existsBySku("PROD-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // When
        ProductResponse result = productService.createProduct(request);

        // Then
        assertNotNull(result);
        assertEquals("PROD-001", result.getSku());
        assertEquals("Producto Test", result.getName());
        assertEquals(0, BigDecimal.valueOf(1500).compareTo(result.getPrice()));
        assertTrue(result.isActive());
        verify(productRepository).existsBySku("PROD-001");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_WithDuplicateSku_ShouldThrowException() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.existsBySku("PROD-001")).thenReturn(true);

        // When / Then
        assertThrows(RuntimeException.class, () -> productService.createProduct(request));
        verify(productRepository).existsBySku("PROD-001");
        verifyNoInteractions(productRepository);
    }

    // =====================
    // getProductById tests
    // =====================

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        ProductResponse result = productService.getProductById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("PROD-001", result.getSku());
        assertEquals("Producto Test", result.getName());
    }

    @Test
    void getProductById_WhenNotFound_ShouldThrowException() {
        // Given
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
    }

    // =====================
    // getAllProducts tests
    // =====================

    @Test
    void getAllProducts_WhenProductsExist_ShouldReturnList() {
        // Given
        when(productRepository.findAll()).thenReturn(List.of(product));

        // When
        List<ProductResponse> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PROD-001", result.get(0).getSku());
    }

    @Test
    void getAllProducts_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(productRepository.findAll()).thenReturn(List.of());

        // When
        List<ProductResponse> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // updateProduct tests
    // =====================

    @Test
    void updateProduct_WhenExists_ShouldUpdateAndReturn() {
        // Given
        ProductRequest request = buildValidRequest();
        request.setName("Producto Actualizado");
        request.setPrice(BigDecimal.valueOf(2000));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ProductResponse result = productService.updateProduct(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Producto Actualizado", result.getName());
        assertEquals(0, BigDecimal.valueOf(2000).compareTo(result.getPrice()));
    }

    @Test
    void updateProduct_WhenNotFound_ShouldThrowException() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(99L, request));
    }

    // =====================
    // deleteProduct tests
    // =====================

    @Test
    void deleteProduct_WhenExists_ShouldSoftDeleteAndReturn() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ProductResponse result = productService.deleteProduct(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());
    }

    @Test
    void deleteProduct_WhenNotFound_ShouldThrowException() {
        // Given
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(99L));
    }

    // =====================
    // helpers
    // =====================

    private ProductRequest buildValidRequest() {
        ProductRequest request = new ProductRequest();
        request.setSku("PROD-001");
        request.setName("Producto Test");
        request.setDescription("Descripción de prueba");
        request.setPrice(BigDecimal.valueOf(1500));
        request.setStock(BigDecimal.valueOf(100));
        request.setTipo("VENTA");
        request.setCostoProduccion(BigDecimal.valueOf(800));
        request.setCategoryId(1L);
        request.setActive(true);
        return request;
    }
}
