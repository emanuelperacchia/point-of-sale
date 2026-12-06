package com.pos.system.controller.category;

import com.pos.system.dto.category.CategoryRequest;
import com.pos.system.dto.category.CategoryResponse;
import com.pos.system.entity.category.Category;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.category.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock private CategoryRepository categoryRepository;

    private CategoryController categoryController;

    private Category category;

    @BeforeEach
    void setUp() {
        categoryController = new CategoryController();
        categoryController.categoryRepository = categoryRepository;

        category = Category.builder()
                .id(1L)
                .name("Categoría Test")
                .description("Descripción de prueba")
                .active(true)
                .build();
    }

    // =====================
    // createCategory tests
    // =====================

    @Test
    void createCategory_WithValidData_ShouldReturnCreated() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.existsByName("Categoría Test")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        // When
        ResponseEntity<CategoryResponse> result = categoryController.createCategory(request);

        // Then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Categoría Test", result.getBody().getName());
        verify(categoryRepository).existsByName("Categoría Test");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_WithDuplicateName_ShouldThrowException() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.existsByName("Categoría Test")).thenReturn(true);

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryController.createCategory(request));
        verify(categoryRepository).existsByName("Categoría Test");
        verifyNoInteractions(categoryRepository);
    }

    // =====================
    // getCategoryById tests
    // =====================

    @Test
    void getCategoryById_WhenExists_ShouldReturnOk() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        // When
        ResponseEntity<CategoryResponse> result = categoryController.getCategoryById(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("Categoría Test", result.getBody().getName());
    }

    @Test
    void getCategoryById_WhenNotFound_ShouldThrowException() {
        // Given
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryController.getCategoryById(99L));
    }

    // =====================
    // getAllCategories tests
    // =====================

    @Test
    void getAllCategories_WhenCategoriesExist_ShouldReturnOk() {
        // Given
        when(categoryRepository.findAll()).thenReturn(List.of(category));

        // When
        ResponseEntity<List<CategoryResponse>> result = categoryController.getAllCategories();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals("Categoría Test", result.getBody().get(0).getName());
    }

    @Test
    void getAllCategories_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(categoryRepository.findAll()).thenReturn(List.of());

        // When
        ResponseEntity<List<CategoryResponse>> result = categoryController.getAllCategories();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // updateCategory tests
    // =====================

    @Test
    void updateCategory_WhenExists_ShouldReturnOk() {
        // Given
        CategoryRequest request = buildValidRequest();
        request.setName("Categoría Actualizada");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseEntity<CategoryResponse> result = categoryController.updateCategory(1L, request);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Categoría Actualizada", result.getBody().getName());
    }

    @Test
    void updateCategory_WhenNotFound_ShouldThrowException() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryController.updateCategory(99L, request));
    }

    // =====================
    // deleteCategory tests
    // =====================

    @Test
    void deleteCategory_WhenExists_ShouldReturnOk() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseEntity<Void> result = categoryController.deleteCategory(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(category.isActive());
    }

    @Test
    void deleteCategory_WhenNotFound_ShouldThrowException() {
        // Given
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryController.deleteCategory(99L));
    }

    // =====================
    // helpers
    // =====================

    private CategoryRequest buildValidRequest() {
        CategoryRequest request = new CategoryRequest();
        request.setName("Categoría Test");
        request.setDescription("Descripción de prueba");
        request.setActive(true);
        return request;
    }
}
