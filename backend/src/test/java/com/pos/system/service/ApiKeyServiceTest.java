package com.pos.system.service;

import com.pos.system.dto.request.ApiKeyRequest;
import com.pos.system.dto.response.ApiKeyResponse;
import com.pos.system.entity.ApiKey;
import com.pos.system.exception.ResourceNotFoundException;
import com.pos.system.repository.ApiKeyRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock private ApiKeyRepository apiKeyRepository;

    private ApiKeyService apiKeyService;

    private ApiKey apiKey;

    @BeforeEach
    void setUp() {
        apiKeyService = new ApiKeyService();
        apiKeyService.apiKeyRepository = apiKeyRepository;

        apiKey = ApiKey.builder()
                .id(1L)
                .code("API-KEY-TEST-001")
                .businessName("Negocio Test")
                .active(true)
                .rateLimit("60")
                .expirationInterval("30d")
                .build();
    }

    // =====================
    // createApiKey tests
    // =====================

    @Test
    void createApiKey_WithValidData_ShouldCreateAndReturn() {
        // Given
        ApiKeyRequest request = buildValidRequest();
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(invocation -> {
            ApiKey k = invocation.getArgument(0);
            k.setId(1L);
            return k;
        });

        // When
        ApiKeyResponse result = apiKeyService.createApiKey(request);

        // Then
        assertNotNull(result);
        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    // =====================
    // getApiKeyById tests
    // =====================

    @Test
    void getApiKeyById_WhenExists_ShouldReturnApiKey() {
        // Given
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));

        // When
        ApiKeyResponse result = apiKeyService.getApiKeyById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("API-KEY-TEST-001", result.getKeyPrefix());
        assertTrue(result.isActivo());
    }

    @Test
    void getApiKeyById_WhenNotFound_ShouldThrowException() {
        // Given
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> apiKeyService.getApiKeyById(99L));
    }

    // =====================
    // getAllApiKeys tests
    // =====================

    @Test
    void getAllApiKeys_WhenExist_ShouldReturnList() {
        // Given
        when(apiKeyRepository.findAll()).thenReturn(List.of(apiKey));

        // When
        List<ApiKeyResponse> result = apiKeyService.getAllApiKeys();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("API-KEY-TEST-001", result.get(0).getKeyPrefix());
    }

    @Test
    void getAllApiKeys_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(apiKeyRepository.findAll()).thenReturn(List.of());

        // When
        List<ApiKeyResponse> result = apiKeyService.getAllApiKeys();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // updateApiKey tests
    // =====================

    @Test
    void updateApiKey_WhenExists_ShouldUpdateAndReturn() {
        // Given
        ApiKeyRequest request = buildValidRequest();
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ApiKeyResponse result = apiKeyService.updateApiKey(1L, request);

        // Then
        assertNotNull(result);
        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    @Test
    void updateApiKey_WhenNotFound_ShouldThrowException() {
        // Given
        ApiKeyRequest request = buildValidRequest();
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> apiKeyService.updateApiKey(99L, request));
    }

    // =====================
    // deleteApiKey tests
    // =====================

    @Test
    void deleteApiKey_WhenExists_ShouldDelete() {
        // Given
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));
        doNothing().when(apiKeyRepository).delete(any(ApiKey.class));

        // When
        apiKeyService.deleteApiKey(1L);

        // Then
        verify(apiKeyRepository).delete(any(ApiKey.class));
    }

    @Test
    void deleteApiKey_WhenNotFound_ShouldThrowException() {
        // Given
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> apiKeyService.deleteApiKey(99L));
    }

    // =====================
    // helpers
    // =====================

    private ApiKeyRequest buildValidRequest() {
        ApiKeyRequest request = new ApiKeyRequest();
        request.setNombre("Mi API Key");
        request.setDescripcion("Descripción de prueba");
        request.setActivo(true);
        request.setRateLimit(60);
        request.setExpiracion(LocalDateTime.now().plusDays(30));
        return request;
    }
}
