package com.example.demo.service;

import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class EmployeeAnalyticsServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeAnalyticsService service;

    @BeforeEach
    void setUp() {
        lenient().when(repository.findAll()).thenReturn(List.of(
                new Employee("Asha", "a@x.com", "IT", 60000, "Dev"),
                new Employee("Ravi", "r@x.com", "HR", 45000, "Exec"),
                new Employee("Meena", "m@x.com", "IT", 90000, "Lead"),
                new Employee("John", "j@x.com", "Finance", 75000, "Analyst")));
    }

    @Test
    void filterByDepartment_ignoresCase() {
        List<String> names = service.filterByDepartment("it").stream().map(EmployeeResponse::name).toList();
        assertEquals(List.of("Asha", "Meena"), names);
    }

    @Test
    void earningMoreThan_returnsOnlyHigherSalaries() {
        List<String> names = service.earningMoreThan(60000).stream().map(EmployeeResponse::name).toList();
        assertEquals(List.of("Meena", "John"), names);
    }

    @Test
    void sortedBySalary_ascendingAndDescending() {
        assertEquals("Ravi", service.sortedBySalary(false).get(0).name());
        assertEquals("Meena", service.sortedBySalary(true).get(0).name());
    }

    @Test
    void highestPaid_returnsTopEarner() {
        assertEquals("Meena", service.highestPaid().orElseThrow().name());
    }

    @Test
    void highestPaid_whenNoEmployees_returnsEmpty() {
        lenient().when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.highestPaid().isEmpty());
    }

    @Test
    void averageSalary_isMeanOfAllSalaries() {
        assertEquals(67500.0, service.averageSalary());
    }

    @Test
    void averageSalary_whenNoEmployees_isZero() {
        lenient().when(repository.findAll()).thenReturn(List.of());
        assertEquals(0.0, service.averageSalary());
    }

    @Test
    void groupByDepartment_groupsEmployeesUnderEachDepartment() {
        Map<String, List<EmployeeResponse>> grouped = service.groupByDepartment();
        assertEquals(3, grouped.size());
        assertEquals(2, grouped.get("IT").size());
        assertEquals(1, grouped.get("HR").size());
    }
}
