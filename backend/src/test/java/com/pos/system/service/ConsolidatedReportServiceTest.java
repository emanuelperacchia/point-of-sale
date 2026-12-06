package com.pos.system.service;

import com.pos.system.dto.response.ConsolidatedReportResponse;
import com.pos.system.dto.response.ExecutiveDashboardResponse;
import com.pos.system.entity.Branch;
import com.pos.system.entity.StockTransfer;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.StockTransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsolidatedReportServiceTest {

    @Mock private BranchRepository branchRepository;
    @Mock private DashboardService dashboardService;
    @Mock private StockTransferRepository stockTransferRepository;

    private ConsolidatedReportService consolidatedReportService;

    private Branch branch1;
    private Branch branch2;
    private ExecutiveDashboardResponse dashboard1;
    private ExecutiveDashboardResponse dashboard2;

    @BeforeEach
    void setUp() {
        consolidatedReportService = new ConsolidatedReportService(branchRepository, dashboardService, stockTransferRepository);

        branch1 = Branch.builder()
                .id(1L)
                .branchName("Sucursal 1")
                .active(true)
                .build();
        branch2 = Branch.builder()
                .id(2L)
                .branchName("Sucursal 2")
                .active(true)
                .build();

        ExecutiveDashboardResponse.SalesKPI sales1 = new ExecutiveDashboardResponse.SalesKPI();
        sales1.setStatus("OK");
        sales1.setTotalSales(new BigDecimal("10000.00"));
        sales1.setAverageTicket(new BigDecimal("500.00"));
        sales1.setTransactionCount(20);

        ExecutiveDashboardResponse.FinancialKPI fin1 = new ExecutiveDashboardResponse.FinancialKPI();
        fin1.setStatus("OK");
        fin1.setIncome(new BigDecimal("8000.00"));
        fin1.setExpenses(new BigDecimal("3000.00"));

        ExecutiveDashboardResponse.HRKPI hr1 = new ExecutiveDashboardResponse.HRKPI();
        hr1.setAbsenteeismRate(new BigDecimal("5.0"));

        dashboard1 = new ExecutiveDashboardResponse();
        dashboard1.setSales(sales1);
        dashboard1.setFinancial(fin1);
        dashboard1.setHr(hr1);

        ExecutiveDashboardResponse.SalesKPI sales2 = new ExecutiveDashboardResponse.SalesKPI();
        sales2.setStatus("OK");
        sales2.setTotalSales(new BigDecimal("5000.00"));
        sales2.setAverageTicket(new BigDecimal("250.00"));
        sales2.setTransactionCount(10);

        ExecutiveDashboardResponse.FinancialKPI fin2 = new ExecutiveDashboardResponse.FinancialKPI();
        fin2.setStatus("OK");
        fin2.setIncome(new BigDecimal("4000.00"));
        fin2.setExpenses(new BigDecimal("1500.00"));

        ExecutiveDashboardResponse.HRKPI hr2 = new ExecutiveDashboardResponse.HRKPI();
        hr2.setAbsenteeismRate(new BigDecimal("3.0"));

        dashboard2 = new ExecutiveDashboardResponse();
        dashboard2.setSales(sales2);
        dashboard2.setFinancial(fin2);
        dashboard2.setHr(hr2);
    }

    // =====================
    // getSummary tests
    // =====================

    @Test
    void getSummary_WithActiveBranches_ShouldReturnConsolidatedReport() {
        // Given
        when(branchRepository.findByActivaTrue()).thenReturn(List.of(branch1, branch2));
        when(dashboardService.getExecutiveSummary("30d", 1L)).thenReturn(dashboard1);
        when(dashboardService.getExecutiveSummary("30d", 2L)).thenReturn(dashboard2);
        when(stockTransferRepository.findByFechaSolicitudBetweenOrderByFechaSolicitudDesc(any(), any()))
                .thenReturn(List.of());

        // When
        ConsolidatedReportResponse result = consolidatedReportService.getSummary(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals("OK", result.getStatus());
        assertNotNull(result.getTotales());
        assertEquals(2, result.getTotales().getSucursalesActivas());
        assertEquals(new BigDecimal("15000.00"), result.getTotales().getVentas());
        assertNotNull(result.getPorSucursal());
        assertEquals(2, result.getPorSucursal().size());
        assertNotNull(result.getTransferencias());
    }

    @Test
    void getSummary_WithNoActiveBranches_ShouldReturnEmptyReport() {
        // Given
        when(branchRepository.findByActivaTrue()).thenReturn(List.of());
        when(stockTransferRepository.findByFechaSolicitudBetweenOrderByFechaSolicitudDesc(any(), any()))
                .thenReturn(List.of());

        // When
        ConsolidatedReportResponse result = consolidatedReportService.getSummary(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals("OK", result.getStatus());
        assertNotNull(result.getTotales());
        assertEquals(0, result.getTotales().getSucursalesActivas());
        assertEquals(new BigDecimal("0.00"), result.getTotales().getVentas());
        assertNotNull(result.getPorSucursal());
        assertTrue(result.getPorSucursal().isEmpty());
    }

    @Test
    void getSummary_WithException_ShouldReturnErrorStatus() {
        // Given
        when(branchRepository.findByActivaTrue()).thenThrow(new RuntimeException("DB Error"));

        // When
        ConsolidatedReportResponse result = consolidatedReportService.getSummary(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals("ERROR", result.getStatus());
    }

    // =====================
    // getResumenTransferencias tests
    // =====================

    @Test
    void getResumenTransferencias_WhenTransfersExist_ShouldReturnSummary() {
        // Given
        StockTransfer t1 = StockTransfer.builder()
                .id(1L)
                .sucursalOrigenId(1L)
                .sucursalDestinoId(2L)
                .estado(StockTransfer.Estado.RECIBIDA)
                .build();
        StockTransfer t2 = StockTransfer.builder()
                .id(2L)
                .sucursalOrigenId(1L)
                .sucursalDestinoId(2L)
                .estado(StockTransfer.Estado.PENDIENTE)
                .build();
        when(stockTransferRepository.findByFechaSolicitudBetweenOrderByFechaSolicitudDesc(any(), any()))
                .thenReturn(List.of(t1, t2));

        // When
        ConsolidatedReportResponse.ResumenTransferencias result = invokeGetResumenTransferencias(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getTotalTransferencias());
        assertEquals(new BigDecimal("2000.00"), result.getMontoTotalTransferido());
        assertEquals(1L, result.getSucursalMasEnvia());
        assertEquals(2L, result.getSucursalMasRecibe());
    }

    @Test
    void getResumenTransferencias_WhenEmpty_ShouldReturnEmptySummary() {
        // Given
        when(stockTransferRepository.findByFechaSolicitudBetweenOrderByFechaSolicitudDesc(any(), any()))
                .thenReturn(List.of());

        // When
        ConsolidatedReportResponse.ResumenTransferencias result = invokeGetResumenTransferencias(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalTransferencias());
        assertEquals(new BigDecimal("0.00"), result.getMontoTotalTransferido());
        assertNull(result.getSucursalMasEnvia());
        assertNull(result.getSucursalMasRecibe());
    }

    // =====================
    // helpers
    // =====================

    private ConsolidatedReportResponse.ResumenTransferencias invokeGetResumenTransferencias(LocalDate desde, LocalDate hasta) throws Exception {
        java.lang.reflect.Method method = ConsolidatedReportService.class.getDeclaredMethod("getResumenTransferencias", LocalDate.class, LocalDate.class);
        method.setAccessible(true);
        return (ConsolidatedReportResponse.ResumenTransferencias) method.invoke(consolidatedReportService, desde, hasta);
    }

}
