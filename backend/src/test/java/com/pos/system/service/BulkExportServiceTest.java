package com.pos.system.service;

import com.pos.system.entity.Client;
import com.pos.system.entity.Employee;
import com.pos.system.entity.Product;
import com.pos.system.entity.Sale;
import com.pos.system.repository.ClientRepository;
import com.pos.system.repository.EmployeeRepository;
import com.pos.system.repository.ProductRepository;
import com.pos.system.repository.SaleRepository;
import com.pos.system.service.BulkExportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BulkExportServiceTest {

    @Mock private SaleRepository saleRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private NotificationService notificationService;

    private BulkExportService bulkExportService;

    @BeforeEach
    void setUp() {
        bulkExportService = new BulkExportService(saleRepository, productRepository, clientRepository, employeeRepository, notificationService);
    }

    // =====================
    // createJob tests
    // =====================

    @Test
    void createJob_ShouldReturnJobWithUniqueId() {
        // When
        BulkExportService.ExportJob job1 = bulkExportService.createJob();
        BulkExportService.ExportJob job2 = bulkExportService.createJob();

        // Then
        assertNotNull(job1);
        assertNotNull(job2);
        assertNotEquals(job1.jobId, job2.jobId);
        assertEquals("PROCESSING", job1.status);
        assertNotNull(UUID.fromString(job1.jobId));
    }

    // =====================
    // getJob tests
    // =====================

    @Test
    void getJob_WhenExists_ShouldReturnJob() {
        // Given
        BulkExportService.ExportJob created = bulkExportService.createJob();

        // When
        BulkExportService.ExportJob result = bulkExportService.getJob(created.jobId);

        // Then
        assertNotNull(result);
        assertEquals(created.jobId, result.jobId);
        assertEquals("PROCESSING", result.status);
    }

    @Test
    void getJob_WhenNotExists_ShouldReturnNull() {
        // When
        BulkExportService.ExportJob result = bulkExportService.getJob("nonexistent-id");

        // Then
        assertNull(result);
    }

    // =====================
    // loadSales tests
    // =====================

    @Test
    void loadSales_WithDateRange_ShouldReturnSalesInRange() {
        // Given
        Sale sale1 = Sale.builder()
                .id(1L)
                .client(null)
                .total(new BigDecimal("1000.00"))
                .createdAt(LocalDateTime.of(2024, 1, 15, 10, 30))
                .status(Sale.Estado.COMPLETED)
                .build();
        Sale sale2 = Sale.builder()
                .id(2L)
                .client(null)
                .total(new BigDecimal("2000.00"))
                .createdAt(LocalDateTime.of(2024, 1, 20, 14, 0))
                .status(Sale.Estado.COMPLETED)
                .build();
        when(saleRepository.findByCreatedAtBetween(
                java.time.LocalDateTime.of(2024, 1, 1, 0, 0, 0),
                java.time.LocalDateTime.of(2024, 1, 31, 23, 59, 59)))
                .thenReturn(List.of(sale1, sale2));

        // When
        List<String[]> rows = invokeLoadSales(java.time.LocalDate.of(2024, 1, 1), java.time.LocalDate.of(2024, 1, 31));

        // Then
        assertNotNull(rows);
        assertEquals(3, rows.size()); // header + 2 sales
        assertEquals("ID", rows.get(0)[0]);
        assertEquals("1", rows.get(1)[0]);
        assertEquals("1000.00", rows.get(1)[2]);
        assertEquals("2", rows.get(2)[0]);
        assertEquals("2000.00", rows.get(2)[2]);
    }

    // =====================
    // loadProducts tests
    // =====================

    @Test
    void loadProducts_WhenProductsExist_ShouldReturnRows() {
        // Given
        Product product1 = Product.builder()
                .id(1L)
                .sku("PROD-001")
                .name("Producto 1")
                .price(new BigDecimal("100.00"))
                .active(true)
                .build();
        Product product2 = Product.builder()
                .id(2L)
                .sku("PROD-002")
                .name("Producto 2")
                .price(new BigDecimal("200.00"))
                .active(false)
                .build();
        when(productRepository.findAll()).thenReturn(List.of(product1, product2));

        // When
        List<String[]> rows = invokeLoadProducts();

        // Then
        assertNotNull(rows);
        assertEquals(3, rows.size()); // header + 2 products
        assertEquals("ID", rows.get(0)[0]);
        assertEquals("1", rows.get(1)[0]);
        assertEquals("PROD-001", rows.get(1)[1]);
        assertEquals("Producto 1", rows.get(1)[2]);
        assertEquals("100.00", rows.get(1)[3]);
        assertEquals("Sí", rows.get(1)[4]);
        assertEquals("2", rows.get(2)[0]);
        assertEquals("PROD-002", rows.get(2)[1]);
        assertEquals("Producto 2", rows.get(2)[2]);
        assertEquals("200.00", rows.get(2)[3]);
        assertEquals("No", rows.get(2)[4]);
    }

    // =====================
    // loadClients tests
    // =====================

    @Test
    void loadClients_WhenClientsExist_ShouldReturnRows() {
        // Given
        Client client1 = Client.builder()
                .id(1L)
                .name("Juan Pérez")
                .documentNumber("12345678")
                .email("juan@test.com")
                .phone("123456789")
                .build();
        Client client2 = Client.builder()
                .id(2L)
                .name("María González")
                .documentNumber("98765432")
                .email(null)
                .phone(null)
                .build();
        when(clientRepository.findAll()).thenReturn(List.of(client1, client2));

        // When
        List<String[]> rows = invokeLoadClients();

        // Then
        assertNotNull(rows);
        assertEquals(3, rows.size()); // header + 2 clients
        assertEquals("ID", rows.get(0)[0]);
        assertEquals("1", rows.get(1)[0]);
        assertEquals("Juan Pérez", rows.get(1)[1]);
        assertEquals("12345678", rows.get(1)[2]);
        assertEquals("juan@test.com", rows.get(1)[3]);
        assertEquals("123456789", rows.get(1)[4]);
        assertEquals("2", rows.get(2)[0]);
        assertEquals("María González", rows.get(2)[1]);
        assertEquals("98765432", rows.get(2)[2]);
        assertEquals("", rows.get(2)[3]);
        assertEquals("", rows.get(2)[4]);
    }

    // =====================
    // loadEmployees tests
    // =====================

    @Test
    void loadEmployees_WhenEmployeesExist_ShouldReturnRows() {
        // Given
        Employee emp1 = Employee.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .dni("12345678")
                .cargo("Vendedor")
                .departamento("Ventas")
                .activo(true)
                .build();
        Employee emp2 = Employee.builder()
                .id(2L)
                .nombre("María")
                .apellido("González")
                .dni("98765432")
                .cargo("Cajera")
                .departamento("Caja")
                .activo(true)
                .build();
        when(employeeRepository.findByActivoTrue()).thenReturn(List.of(emp1, emp2));

        // When
        List<String[]> rows = invokeLoadEmployees();

        // Then
        assertNotNull(rows);
        assertEquals(3, rows.size()); // header + 2 employees
        assertEquals("ID", rows.get(0)[0]);
        assertEquals("1", rows.get(1)[0]);
        assertEquals("Juan", rows.get(1)[1]);
        assertEquals("Pérez", rows.get(1)[2]);
        assertEquals("12345678", rows.get(1)[3]);
        assertEquals("Vendedor", rows.get(1)[4]);
        assertEquals("Ventas", rows.get(1)[5]);
        assertEquals("2", rows.get(2)[0]);
        assertEquals("María", rows.get(2)[1]);
        assertEquals("González", rows.get(2)[2]);
        assertEquals("98765432", rows.get(2)[3]);
        assertEquals("Cajera", rows.get(2)[4]);
        assertEquals("Caja", rows.get(2)[5]);
    }

    // =====================
    // escapeCsv tests (via reflection)
    // =====================

    @Test
    void escapeCsv_WithNullValue_ShouldReturnEmptyString() throws Exception {
        // Given
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("escapeCsv", String[].class);
        method.setAccessible(true);

        // When
        String[] result = (String[]) method.invoke(bulkExportService, (String[]) null);

        // Then
        assertArrayEquals(new String[]{""}, result);
    }

    @Test
    void escapeCsv_WithSimpleValue_ShouldReturnSameValue() throws Exception {
        // Given
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("escapeCsv", String[].class);
        method.setAccessible(true);

        // When
        String[] result = (String[]) method.invoke(bulkFileExportService, new String[]{"Simple", "Value"});

        // Then
        assertArrayEquals(new String[]{"Simple", "Value"}, result);
    }

    @Test
    void escapeCsv_WithComma_ShouldWrapInQuotes() throws Exception {
        // Given
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("escapeCsv", String[].class);
        method.setAccessible(true);

        // When
        String[] result = (String[]) method.invoke(bulkFileExportService, new String[]{"Value, with comma"});

        // Then
        assertArrayEquals(new String[]{"\"Value, with comma\""}, result);
    }

    // =====================
    // helpers
    // =====================

    private List<String[]> invokeLoadSales(LocalDate desde, LocalDate hasta) throws Exception {
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("loadSales", LocalDate.class, LocalDate.class);
        method.setAccessible(true);
        return (List<String[]>) method.invoke(bulkExportService, desde, hasta);
    }

    private List<String[]> invokeLoadProducts() throws Exception {
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("loadProducts");
        method.setAccessible(true);
        return (List<String[]>) method.invoke(bulkExportService);
    }

    private List<String[]> invokeLoadClients() throws Exception {
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("loadClients");
        method.setAccessible(true);
        return (List<String[]>) method.invoke(bulkExportService);
    }

    private List<String[]> invokeLoadEmployees() throws Exception {
        java.lang.reflect.Method method = BulkExportService.class.getDeclaredMethod("loadEmployees");
        method.setAccessible(true);
        return (List<String[]>) method.invoke(bulkExportService);
    }

}
