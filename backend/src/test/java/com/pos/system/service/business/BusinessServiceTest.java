package com.pos.system.service.business;

import com.pos.system.dto.business.BusinessCreateRequest;
import com.pos.system.dto.business.BusinessResponse;
import com.pos.system.entity.business.Branch;
import com.pos.system.entity.business.Branch.BusinessType;
import com.pos.system.entity.business.Branch.SubscriptionPlan;
import com.pos.system.entity.business.Branch.SubscriptionStatus;
import com.pos.system.repository.business.BranchRepository;
import com.pos.system.exception.BusinessException;
import com.pos.system.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    @Mock private BranchRepository branchRepository;

    private BusinessService businessService;

    private Branch branch;

    @BeforeEach
    void setUp() {
        businessService = new BusinessService();
        businessService.branchRepository = branchRepository;

        branch = Branch.builder()
                .id(1L)
                .branchName("Sucursal Test")
                .slug("sucursal-test")
                .address("Calle Falsa 123")
                .phone("123456789")
                .email("test@sucursal.com")
                .taxId("20-12345678-9")
                .businessType(BusinessType.RETAIL)
                .subscriptionPlan(SubscriptionPlan.MENSUAL)
                .subscriptionStatus(SubscriptionStatus.ACTIVE)
                .monthlyFee(BigDecimal.valueOf(5000))
                .active(true)
                .termsAccepted(true)
                .build();
    }

    // =====================
    // createBusiness tests
    // =====================

    @Test
    void createBusiness_WithValidData_ShouldCreateAndReturn() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(branchRepository.existsByBranchName("Sucursal Test")).thenReturn(false);
        when(branchRepository.existsBySlug("sucursal-test")).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> {
            Branch b = invocation.getArgument(0);
            b.setId(1L);
            return b;
        });

        // When
        BusinessResponse result = businessService.createBusiness(request);

        // Then
        assertNotNull(result);
        assertEquals("Sucursal Test", result.getBranchName());
        assertEquals("sucursal-test", result.getSlug());
        assertTrue(result.isActive());
        verify(branchRepository).existsByBranchName("Sucursal Test");
        verify(branchRepository).existsBySlug("sucursal-test");
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void createBusiness_WithDuplicateName_ShouldThrowException() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(branchRepository.existsByBranchName("Sucursal Test")).thenReturn(true);

        // When / Then
        assertThrows(BusinessException.class, () -> businessService.createBusiness(request));
        verify(branchRepository).existsByBranchName("Sucursal Test");
        verifyNoInteractions(branchRepository);
    }

    @Test
    void createBusiness_WithDuplicateSlug_ShouldThrowException() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(branchRepository.existsByBranchName("Sucursal Test")).thenReturn(false);
        when(branchRepository.existsBySlug("sucursal-test")).thenReturn(true);

        // When / Then
        assertThrows(BusinessException.class, () -> businessService.createBusiness(request));
        verify(branchRepository).existsByBranchName("Sucursal Test");
        verify(branchRepository).existsBySlug("sucursal-test");
    }

    // =====================
    // getBusinessById tests
    // =====================

    @Test
    void getBusinessById_WhenExists_ShouldReturn() {
        // Given
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));

        // When
        BusinessResponse result = businessService.getBusinessById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Sucursal Test", result.getBranchName());
    }

    @Test
    void getBusinessById_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> businessService.getBusinessById(99L));
    }

    // =====================
    // getBusinessBySlug tests
    // =====================

    @Test
    void getBusinessBySlug_WhenExists_ShouldReturn() {
        // Given
        when(branchRepository.findBySlug("sucursal-test")).thenReturn(Optional.of(branch));

        // When
        BusinessResponse result = businessService.getBusinessBySlug("sucursal-test");

        // Then
        assertNotNull(result);
        assertEquals("sucursal-test", result.getSlug());
    }

    @Test
    void getBusinessBySlug_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchRepository.findBySlug("inexistente")).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> businessService.getBusinessBySlug("inexistente"));
    }

    // =====================
    // getAllBusinesses tests
    // =====================

    @Test
    void getAllBusinesses_WhenExist_ShouldReturnList() {
        // Given
        when(branchRepository.findAll()).thenReturn(List.of(branch));

        // When
        List<BusinessResponse> result = businessService.getAllBusinesses();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sucursal Test", result.get(0).getBranchName());
    }

    @Test
    void getAllBusinesses_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(branchRepository.findAll()).thenReturn(List.of());

        // When
        List<BusinessResponse> result = businessService.getAllBusinesses();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllBusinessesPaginated_WhenExist_ShouldReturnPage() {
        // Given
        Page<Branch> page = new PageImpl<>(List.of(branch));
        when(branchRepository.findAll(any(Pageable.class))).thenReturn(page);

        // When
        Page<BusinessResponse> result = businessService.getAllBusinesses(Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    // =====================
    // getActiveBusinesses tests
    // =====================

    @Test
    void getActiveBusinesses_WhenExist_ShouldReturnList() {
        // Given
        when(branchRepository.findByActiveTrue()).thenReturn(List.of(branch));

        // When
        List<BusinessResponse> result = businessService.getActiveBusinesses();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
    }

    // =====================
    // updateBusiness tests
    // =====================

    @Test
    void updateBusiness_WhenExists_ShouldUpdateAndReturn() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        request.setBranchName("Sucursal Actualizada");

        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BusinessResponse result = businessService.updateBusiness(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Sucursal Actualizada", result.getBranchName());
    }

    @Test
    void updateBusiness_WhenNotFound_ShouldThrowException() {
        // Given
        BusinessCreateRequest request = buildValidRequest();
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> businessService.updateBusiness(99L, request));
    }

    // =====================
    // deleteBusiness tests
    // =====================

    @Test
    void deleteBusiness_WhenExists_ShouldSoftDeleteAndReturn() {
        // Given
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BusinessResponse result = businessService.deleteBusiness(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());
    }

    @Test
    void deleteBusiness_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> businessService.deleteBusiness(99L));
    }

    // =====================
    // updateSubscription tests
    // =====================

    @Test
    void updateSubscription_WhenExists_ShouldUpdate() {
        // Given
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BusinessResponse result = businessService.updateSubscription(
                1L, SubscriptionPlan.ANUAL, SubscriptionStatus.ACTIVE);

        // Then
        assertNotNull(result);
        assertEquals(SubscriptionPlan.ANUAL.name(), result.getSubscriptionPlan());
        assertEquals(SubscriptionStatus.ACTIVE.name(), result.getSubscriptionStatus());
    }

    @Test
    void updateSubscription_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () ->
                businessService.updateSubscription(99L, SubscriptionPlan.ANUAL, SubscriptionStatus.ACTIVE));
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
