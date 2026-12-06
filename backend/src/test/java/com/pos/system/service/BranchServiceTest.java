package com.pos.system.service;

import com.pos.system.entity.Branch;
import com.pos.system.entity.UserBranch;
import com.pos.system.entity.business.Branch.BusinessType;
import com.pos.system.entity.business.Branch.SubscriptionPlan;
import com.pos.system.entity.business.Branch.SubscriptionStatus;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.UserBranchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {

    @Mock private BranchRepository branchRepository;
    @Mock private UserBranchRepository userBranchRepository;

    private BranchService branchService;

    private Branch branch;

    @BeforeEach
    void setUp() {
        branchService = new BranchService(branchRepository, userBranchRepository);

        branch = Branch.builder()
                .id(1L)
                .branchName("Sucursal Test")
                .slug("sucursal-test")
                .address("Calle Falsa 123")
                .phone("123456789")
                .email("test@sucursal.com")
                .taxId("20-12345678-9")
                .businessType(BusinessType.RETAIL)
                .subscriptionPlan(SubscriptionPlan.BASIC)
                .subscriptionStatus(SubscriptionStatus.ACTIVE)
                .monthlyFee(BigDecimal.valueOf(5000))
                .active(true)
                .termsAccepted(true)
                .build();
    }

    // =====================
    // findAll tests
    // =====================

    @Test
    void findAll_WhenBranchesExist_ShouldReturnList() {
        // Given
        when(branchRepository.findAll()).thenReturn(List.of(branch));

        // When
        List<Branch> result = branchService.findAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sucursal Test", result.get(0).getBranchName());
    }

    @Test
    void findAll_WhenEmpty_ShouldReturnEmptyList() {
        // Given
        when(branchRepository.findAll()).thenReturn(List.of());

        // When
        List<Branch> result = branchService.findAll();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =====================
    // findActive tests
    // =====================

    @Test
    void findActive_WhenBranchesExist_ShouldReturnActiveBranches() {
        // Given
        when(branchRepository.findByActivaTrue()).thenReturn(List.of(branch));

        // When
        List<Branch> result = branchService.findActive();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
    }

    // =====================
    // findById tests
    // =====================

    @Test
    void findById_WhenExists_ShouldReturnBranch() {
        // Given
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));

        // When
        Branch result = branchService.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Sucursal Test", result.getBranchName());
    }

    @Test
    void findById_WhenNotFound_ShouldThrowException() {
        // Given
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(RuntimeException.class, () -> branchService.findById(99L));
    }

    // =====================
    // create tests
    // =====================

    @Test
    void create_WithValidBranch_ShouldSaveAndReturn() {
        // Given
        Branch newBranch = Branch.builder()
                .branchName("Nueva Sucursal")
                .slug("nueva-sucursal")
                .active(true)
                .build();
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> {
            Branch b = invocation.getArgument(0);
            b.setId(2L);
            return b;
        });

        // When
        Branch result = branchService.create(newBranch);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Nueva Sucursal", result.getBranchName());
        verify(branchRepository).save(any(Branch.class));
    }

    // =====================
    // update tests
    // =====================

    @Test
    void update_WhenExists_ShouldUpdateAndReturn() {
        // Given
        Branch update = Branch.builder()
                .branchName("Sucursal Actualizada")
                .address("Nueva Dirección")
                .build();
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Branch result = branchService.update(1L, update);

        // Then
        assertNotNull(result);
        assertEquals("Sucursal Actualizada", result.getBranchName());
        assertEquals("Nueva Dirección", result.getAddress());
    }

    @Test
    void update_WhenNotFound_ShouldThrowException() {
        // Given
        Branch update = Branch.builder()
                .branchName("Sucursal Actualizada")
                .build();
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(RuntimeException.class, () -> branchService.update(99L, update));
    }

    // =====================
    // assignUser tests
    // =====================

    @Test
    void assignUser_WhenNotAssigned_ShouldCreateUserBranch() {
        // Given
        when(userBranchRepository.existsByIdUserIdAndIdBranchId(1L, 1L)).thenReturn(false);

        // When
        branchService.assignUser(1L, 1L);

        // Then
        verify(userBranchRepository).existsByIdUserIdAndIdBranchId(1L, 1L);
        verify(userBranchRepository).save(any(UserBranch.class));
    }

    @Test
    void assignUser_WhenAlreadyAssigned_ShouldNotCreate() {
        // Given
        when(userBranchRepository.existsByIdUserIdAndIdBranchId(1L, 1L)).thenReturn(true);

        // When
        branchService.assignUser(1L, 1L);

        // Then
        verify(userBranchRepository).existsByIdUserIdAndIdBranchId(1L, 1L);
        verifyNoInteractions(userBranchRepository);
        // verify no save was called
        verify(userBranchRepository, never()).save(any(UserBranch.class));
    }

    // =====================
    // removeUser tests
    // =====================

    @Test
    void removeUser_ShouldDeleteUserBranch() {
        // Given
        // No setup needed - deleteById doesn't need to find first

        // When
        branchService.removeUser(1L, 1L);

        // Then
        verify(userBranchRepository).deleteById(new UserBranch.UserBranchId(1L, 1L));
    }

    // =====================
    // getUserBranchIds tests
    // =====================

    @Test
    void getUserBranchIds_WhenUserHasBranches_ShouldReturnIds() {
        // Given
        when(userBranchRepository.findActiveBranchIdsByUserId(1L)).thenReturn(List.of(1L, 2L, 3L));

        // When
        List<Long> result = branchService.getUserBranchIds(1L);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(1L));
        assertTrue(result.contains(2L));
        assertTrue(result.contains(3L));
    }

    @Test
    void getUserBranchIds_WhenUserHasNoBranches_ShouldReturnEmptyList() {
        // Given
        when(userBranchRepository.findActiveBranchIdsByUserId(1L)).thenReturn(List.of());

        // When
        List<Long> result = branchService.getUserBranchIds(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

}
