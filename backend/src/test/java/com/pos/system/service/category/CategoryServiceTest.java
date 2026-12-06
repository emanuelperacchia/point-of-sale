package com.pos.system.service.category;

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;

    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
        categoryService.categoryRepository = categoryRepository;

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
    void createCategory_WithValidData_ShouldCreateAndReturn() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.existsByName("Categoría Test")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        // When
        CategoryResponse result = categoryService.createCategory(request);

        // Then
        assertNotNull(result);
        assertEquals("Categoría Test", result.getName());
        assertEquals("Descripción de prueba", result.getDescription());
        assertTrue(result.isActive());
        verify(categoryRepository).existsByName("Categoría Test");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_WithDuplicateName_ShouldThrowException() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.existsByName("Categoría Test")).thenReturn(true);

        // When / Then
        assertThrows(RuntimeException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository).existsByName("Categoría Test");
        verifyNoInteractions(categoryRepository);
    }

    // =====================
    // getCategoryById tests
    // =====================

    @Test
    void getCategoryById_WhenExists_ShouldReturnCategory() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        // When
        CategoryResponse result = categoryService.getCategoryById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Categoría Test", result.getName());
    }

    @Test
    void getCategoryById_WhenNotFound_ShouldThrowException() {
        // Given
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(99L));
    }

    // =====================
    // getAllCategories tests
    // =====================

    @Test
    void getAllCategories_WhenCategoriesExist_ShouldReturnList() {
        // Given
        when(categoryRepository.findAll()).thenReturn(List.of(category));

        // When
        List<CategoryResponse> result = categoryService.getAllCategories();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Categoría Test", result.get(0).getName());
    }

    @Test
    void getAllCategories_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(categoryRepository.findAll()).thenReturn(List.of());

        // When
        List<CategoryResponse> result = categoryService.getAllCategories();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // updateCategory tests
    // =====================

    @Test
    void updateCategory_WhenExists_ShouldUpdateAndReturn() {
        // Given
        CategoryRequest request = buildValidRequest();
        request.setName("Categoría Actualizada");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CategoryResponse result = categoryService.updateCategory(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Categoría Actualizada", result.getName());
    }

    @Test
    void updateCategory_WhenNotFound_ShouldThrowException() {
        // Given
        CategoryRequest request = buildValidRequest();
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryService.updateCategory(99L, request));
    }

    // =====================
    // deleteCategory tests
    // =====================

    @Test
    void deleteCategory_WhenExists_ShouldSoftDeleteAndReturn() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CategoryResponse result = categoryService.deleteCategory(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());
    }

    @Test
    void deleteCategory_WhenNotFound_ShouldThrowException() {
        // Given
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteCategory(99L));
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
