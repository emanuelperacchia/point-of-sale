package com.pos.system.controller.business;

import com.pos.system.dto.business.BusinessCreateRequest;
import com.pos.system.dto.business.BusinessResponse;
import com.pos.system.entity.business.Branch;
import com.pos.system.entity.business.Branch.BusinessType;
import com.pos.system.entity.business.Branch.SubscriptionPlan;
import com.pos.system.entity.business.Branch.SubscriptionStatus;
import com.pos.system.service.business.BusinessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessControllerTest {

    @Mock private BusinessService businessService;

    private BusinessController businessController;

    private BusinessResponse businessResponse;

    @BeforeEach
    void setUp() {
        businessController = new BusinessController();
        ReflectionTestUtils.setField(businessController, "businessService", businessService);

        businessResponse = BusinessResponse.builder()
                .id(1L)
                .branchName("Sucursal Test")
                .slug("sucursal-test")
                .address("Calle Falsa 123")
                .phone("123456789")
                .email("test@sucursal.com")
                .taxId("20-12345678-9")
                .businessType(BusinessType.RETAIL.name())
                .subscriptionPlan(SubscriptionPlan.MENSUAL.name())
                .subscriptionStatus(SubscriptionStatus.ACTIVE.name())
                .monthlyFee(BigDecimal.valueOf(5000))
                .active(true)
                .termsAccepted(true)
                .build();
    }

    // =====================
    // createBusiness tests
    // =====================

    @Test
    void createBusiness_WithValidData_ShouldReturnCreated() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(businessService.createBusiness(any(BusinessCreateRequest.class))).thenReturn(businessResponse);

        // When
        ResponseEntity<BusinessResponse> result = businessController.createBusiness(request);

        // Then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Sucursal Test", result.getBody().getBranchName());
        verify(businessService).createBusiness(any(BusinessCreateRequest.class));
    }

    // =====================
    // getBusinessById tests
    // =====================

    @Test
    void getBusinessById_WhenExists_ShouldReturnOk() {
        // Given
        when(businessService.getBusinessById(1L)).thenReturn(businessResponse);

        // When
        ResponseEntity<BusinessResponse> result = businessController.getBusinessById(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("Sucursal Test", result.getBody().getBranchName());
    }

    @Test
    void getBusinessById_WhenNotFound_ShouldThrowException() {
        // Given
        when(businessService.getBusinessById(99L)).thenThrow(new RuntimeException("Sucursal no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> businessController.getBusinessById(99L));
    }

    // =====================
    // getBusinessBySlug tests
    // =====================

    @Test
    void getBusinessBySlug_WhenExists_ShouldReturnOk() {
        // Given
        when(businessService.getBusinessBySlug("sucursal-test")).thenReturn(businessResponse);

        // When
        ResponseEntity<BusinessResponse> result = businessController.getBusinessBySlug("sucursal-test");

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("sucursal-test", result.getBody().getSlug());
    }

    @Test
    void getBusinessBySlug_WhenNotFound_ShouldThrowException() {
        // Given
        when(businessService.getBusinessBySlug("inexistente")).thenThrow(new RuntimeException("Sucursal no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> businessController.getBusinessBySlug("inexistente"));
    }

    // =====================
    // getAllBusinesses tests
    // =====================

    @Test
    void getAllBusinesses_WhenExist_ShouldReturnOk() {
        // Given
        when(businessService.getAllBusinesses()).thenReturn(List.of(businessResponse));

        // When
        ResponseEntity<List<BusinessResponse>> result = businessController.getAllBusinesses();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals("Sucursal Test", result.getBody().get(0).getBranchName());
    }

    @Test
    void getAllBusinesses_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(businessService.getAllBusinesses()).thenReturn(List.of());

        // When
        ResponseEntity<List<BusinessResponse>> result = businessController.getAllBusinesses();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().isEmpty());
    }

    // =====================
    // getActiveBusinesses tests
    // =====================

    @Test
    void getActiveBusinesses_WhenExist_ShouldReturnOk() {
        // Given
        when(businessService.getActiveBusinesses()).thenReturn(List.of(businessResponse));

        // When
        ResponseEntity<List<BusinessResponse>> result = businessController.getActiveBusinesses();

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertTrue(result.getBody().get(0).isActive());
    }

    // =====================
    // updateBusiness tests
    // =====================

    @Test
    void updateBusiness_WhenExists_ShouldReturnOk() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(businessService.updateBusiness(any(Long.class), any(BusinessCreateRequest.class))).thenReturn(businessResponse);

        // When
        ResponseEntity<BusinessResponse> result = businessController.updateBusiness(1L, request);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Sucursal Test", result.getBody().getBranchName());
    }

    @Test
    void updateBusiness_WhenNotFound_ShouldThrowException() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(businessService.updateBusiness(any(Long.class), any(BusinessCreateRequest.class)))
                .thenThrow(new RuntimeException("Sucursal no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> businessController.updateBusiness(99L, request));
    }

    // =====================
    // deleteBusiness tests
    // =====================

    @Test
    void deleteBusiness_WhenExists_ShouldReturnNoContent() {
        // Given
        when(businessService.deleteBusiness(1L)).thenReturn(businessResponse);

        // When
        ResponseEntity<Void> result = businessController.deleteBusiness(1L);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(businessService).deleteBusiness(1L);
    }

    @Test
    void deleteBusiness_WhenNotFound_ShouldThrowException() {
        // Given
        when(businessService.deleteBusiness(99L)).thenThrow(new RuntimeException("Sucursal no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> businessController.deleteBusiness(99L));
    }

    // =====================
    // updateSubscription tests
    // =====================

    @Test
    void updateSubscription_WhenValid_ShouldReturnOk() {
        // Given
        when(businessService.updateSubscription(any(Long.class), any(SubscriptionPlan.class), any(SubscriptionStatus.class)))
                .thenReturn(businessResponse);

        // When
        ResponseEntity<BusinessResponse> result = businessController.updateSubscription(1L, "MENSUAL", "ACTIVE");

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        verify(businessService).updateSubscription(1L, SubscriptionPlan.MENSUAL, SubscriptionStatus.ACTIVE);
    }

    @Test
    void updateSubscription_WhenNotFound_ShouldThrowException() {
        // Given
        when(businessService.updateSubscription(any(Long.class), any(SubscriptionPlan.class), any(SubscriptionStatus.class)))
                .thenThrow(new RuntimeException("Sucursal no encontrada"));

        // When / Then
        assertThrows(RuntimeException.class, () -> businessController.updateSubscription(99L, "MENSUAL", "ACTIVE"));
    }

    // =====================
    // helpers
    // =====================

    private BusinessCreateRequest buildValidRequest() {
        BusinessCreateRequest request = new BusinessCreateRequest();
        request.setBusinessName("Sucursal Test");
        request.setSlug("sucursal-test");
        request.setAddress("Calle Falsa 123");
        request.setPhone("123456789");
        request.setEmail("test@sucursal.com");
        request.setTaxId("20-12345678-9");
        request.setBusinessType("RETAIL");
        request.setSubscriptionPlan("MENSUAL");
        request.setMonthlyFee(BigDecimal.valueOf(5000));
        request.setTermsAccepted(true);
        return request;
    }
}
