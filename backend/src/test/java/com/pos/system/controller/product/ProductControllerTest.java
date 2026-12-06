package com.pos.system.controller.product;

import com.pos.system.dto.product.ProductRequest;
import com.pos.system.dto.product.ProductResponse;
import com.pos.system.entity.product.Product;
import com.pos.system.entity.product.Product.ProductTipo;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.product.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock private ProductRepository productRepository;

    private ProductController productController;

    private Product product;

    @BeforeEach
    void setUp() {
        productController = new ProductController();
        productController.productRepository = productRepository;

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
    void createProduct_WithValidData_ShouldReturnCreated() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.existsBySku("PROD-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // When
        ResponseEntity<ProductResponse> result = productController.createProduct(request);

        // Then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("PROD-001", result.getBody().getSku());
        assertEquals("Producto Test", result.getBody().getName());
        verify(productRepository).existsBySku("PROD-001");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_WithDuplicateSku_ShouldThrowException() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.existsBySku("PROD-001")).thenReturn(true);

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productController.createProduct(request));
        verify(productRepository).existsBySku("PROD-001");
        verifyNoInteractions(productRepository);
    }

    // =====================
    // getProductById tests
    // =====================

    @Test
    void getProductById_WhenExists_ShouldReturnOk() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        ResponseEntity<ProductResponse> result = productController.getProductById(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("PROD-001", result.getBody().getSku());
    }

    @Test
    void getProductById_WhenNotFound_ShouldThrowException() {
        // Given
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productController.getProductById(99L));
    }

    // =====================
    // getAllProducts tests
    // =====================

    @Test
    void getAllProducts_WhenProductsExist_ShouldReturnOk() {
        // Given
        when(productRepository.findAll()).thenReturn(List.of(product));

        // When
        ResponseEntity<List<ProductResponse>> result = productController.getAllProducts();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals("PROD-001", result.getBody().get(0).getSku());
    }

    @Test
    void getAllProducts_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(productRepository.findAll()).thenReturn(List.of());

        // When
        ResponseEntity<List<ProductResponse>> result = productController.getAllProducts();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // updateProduct tests
    // =====================

    @Test
    void updateProduct_WhenExists_ShouldReturnOk() {
        // Given
        ProductRequest request = buildValidRequest();
        request.setName("Producto Actualizado");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseEntity<ProductResponse> result = productController.updateProduct(1L, request);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Producto Actualizado", result.getBody().getName());
    }

    @Test
    void updateProduct_WhenNotFound_ShouldThrowException() {
        // Given
        ProductRequest request = buildValidRequest();
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productController.updateProduct(99L, request));
    }

    // =====================
    // deleteProduct tests
    // =====================

    @Test
    void deleteProduct_WhenExists_ShouldReturnOk() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseEntity<Void> result = productController.deleteProduct(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(product.isActive());
    }

    @Test
    void deleteProduct_WhenNotFound_ShouldThrowException() {
        // Given
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> productController.deleteProduct(99L));
    }

    // =====================
    // getProductsByCategory tests
    // =====================

    @Test
    void getProductsByCategory_WhenProductsExist_ShouldReturnList() {
        // Given
        when(productRepository.findByCategoryId(1L)).thenReturn(List.of(product));

        // When
        List<ProductResponse> result = productController.getProductsByCategory(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PROD-001", result.get(0).getSku());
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
