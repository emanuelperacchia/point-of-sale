package com.pos.system.service;

import com.pos.system.entity.Employee;
import com.pos.system.entity.Payroll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankFileExportServiceTest {

    @Mock private EmployeeService employeeService;

    private BankFileExportService bankFileExportService;

    @BeforeEach
    void setUp() {
        bankFileExportService = new BankFileExportService(employeeService);
    }

    // =====================
    // generateCsv tests
    // =====================

    @Test
    void generateCsv_WithEmptyList_ShouldReturnHeaderOnly() {
        // Given
        List<Payroll> payrolls = List.of();

        // When
        byte[] result = bankFileExportService.generateCsv(payrolls);

        // Then
        String csv = new String(result, StandardCharsets.UTF_8);
        assertEquals("CUIL;Apellido;Nombre;Importe;Concepto;Mes;Anio\n", csv);
    }

    @Test
    void generateCsv_WithOnePayroll_ShouldGenerateCsvRow() {
        // Given
        Employee employee = Employee.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .dni("12345678")
                .cuil("20-12345678-9")
                .build();

        Payroll payroll = Payroll.builder()
                .id(1L)
                .employeeId(1L)
                .mes(1)
                .anio(2024)
                .netoApagar(new BigDecimal("150000.00"))
                .build();

        when(employeeService.getById(1L)).thenReturn(employee);

        // When
        byte[] result = bankFileExportService.generateCsv(List.of(payroll));

        // Then
        String csv = new String(result, StandardCharsets.UTF_8);
        assertTrue(csv.startsWith("CUIL;Apellido;Nombre;Importe;Concepto;Mes;Anio\n"));
        assertTrue(csv.contains("20-12345678-9;Pérez;Juan;150000.00;Sueldo 1/2024;1;2024\n"));
        verify(employeeService).getById(1L);
    }

    @Test
    void generateCsv_WithEmployeeWithoutCuil_ShouldUseEmptyString() {
        // Given
        Employee employee = Employee.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .dni("12345678")
                .cuil(null)
                .build();

        Payroll payroll = Payroll.builder()
                .id(1L)
                .employeeId(1L)
                .mes(1)
                .anio(2024)
                .netoApagar(new BigDecimal("150000.00"))
                .build();

        when(employeeService.getById(1L)).thenReturn(employee);

        // When
        byte[] result = bankFileExportService.generateCsv(List.of(payroll));

        // Then
        String csv = new String(result, StandardCharsets.UTF_8);
        assertTrue(csv.contains(";Pérez;Juan;150000.00;Sueldo 1/2024;1;2024\n"));
        // Verify cuil is empty (first field)
        String[] lines = csv.split("\n");
        String[] fields = lines[1].split(";");
        assertEquals("", fields[0]);
    }

    @Test
    void generateCsv_WithMultiplePayrolls_ShouldGenerateMultipleRows() {
        // Given
        Employee emp1 = Employee.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .cuil("20-12345678-9")
                .build();
        Employee emp2 = Employee.builder()
                .id(2L)
                .nombre("María")
                .apellido("González")
                .cuil("20-98765432-1")
                .build();

        Payroll p1 = Payroll.builder()
                .id(1L)
                .employeeId(1L)
                .mes(1)
                .anio(2024)
                .netoApagar(new BigDecimal("150000.00"))
                .build();
        Payroll p2 = Payroll.builder()
                .id(2L)
                .employeeId(2L)
                .mes(1)
                .anio(2024)
                .netoApagar(new BigDecimal("200000.00"))
                .build();

        when(employeeService.getById(1L)).thenReturn(emp1);
        when(employeeService.getById(2L)).thenReturn(emp2);

        // When
        byte[] result = bankFileExportService.generateCsv(List.of(p1, p2));

        // Then
        String csv = new String(result, StandardCharsets.UTF_8);
        String[] lines = csv.split("\n");
        assertEquals(3, lines.length); // header + 2 rows
        assertTrue(lines[1].contains("20-12345678-9;Pérez;Juan;150000.00;"));
        assertTrue(lines[2].contains("20-98765432-1;González;María;200000.00;"));
    }

    @Test
    void generateCsv_WithNullNetoApagar_ShouldUseZero() {
        // Given
        Employee employee = Employee.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .cuil("20-12345678-9")
                .build();

        Payroll payroll = Payroll.builder()
                .id(1L)
                .employeeId(1L)
                .mes(1)
                .anio(2024)
                .netoApagar(null)
                .build();

        when(employeeService.getById(1L)).thenReturn(employee);

        // When
        byte[] result = bankFileExportService.generateCsv(List.of(payroll));

        // Then
        String csv = new String(result, StandardCharsets.UTF_8);
        assertTrue(csv.contains(";0.00;Sueldo 1/2024;1;2024\n"));
    }

    // =====================
    // escapeCsv tests (via reflection)
    // =====================

    @Test
    void escapeCsv_WithNullValue_ShouldReturnEmptyString() throws Exception {
        // Given
        java.lang.reflect.Method method = BankFileExportService.class.getDeclaredMethod("escapeCsv", String.class);
        method.setAccessible(true);

        // When
        String result = (String) method.invoke(bankFileExportService, null);

        // Then
        assertEquals("", result);
    }

    @Test
    void escapeCsv_WithSimpleValue_ShouldReturnSameValue() throws Exception {
        // Given
        java.lang.reflect.Method method = BankFileExportService.class.getDeclaredMethod("escapeCsv", String.class);
        method.setAccessible(true);

        // When
        String result = (String) method.invoke(bankFileExportService, "Pérez");

        // Then
        assertEquals("Pérez", result);
    }

    @Test
    void escapeCsv_WithSemicolon_ShouldWrapInQuotes() throws Exception {
        // Given
        java.lang.reflect.Method method = BankFileExportService.class.getDeclaredMethod("escapeCsv", String.class);
        method.setAccessible(true);

        // When
        String result = (String) method.invoke(bankFileExportService, "Pérez;González");

        // Then
        assertEquals("\"Pérez;González\"", result);
    }

    @Test
    void escapeCsv_WithQuote_ShouldEscapeAndWrap() throws Exception {
        // Given
        java.lang.reflect.Method method = BankFileExportService.class.getDeclaredMethod("escapeCsv", String.class);
        method.setAccessible(true);

        // When
        String result = (String) method.invoke(bankFileExportService, "O'Neil");

        // Then
        assertEquals("\"O'Neil\"", result);
    }

    // =====================
    // helpers
    // =====================

}
