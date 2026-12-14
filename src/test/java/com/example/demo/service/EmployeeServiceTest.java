package com.example.demo.service;

import com.example.demo.client.DepartmentClient;
import com.example.demo.dto.DepartmentInfo;
import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.dto.EmployeeWithDepartmentResponse;
import com.example.demo.entity.Employee;
import com.example.demo.exception.DepartmentServiceUnavailableException;
import com.example.demo.exception.EmployeeNotFoundException;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @Mock
    private DepartmentClient departmentClient;

    @InjectMocks
    private EmployeeService service;

    private Employee employee(Long id, String name, String dept, double salary) {
        Employee e = new Employee(name, name.toLowerCase() + "@x.com", dept, salary, "Dev");
        e.setId(id);
        return e;
    }

    @Test
    void create_savesEmployeeAndReturnsResponseWithGeneratedId() {
        EmployeeRequest request = new EmployeeRequest("Asha", "asha@x.com", "IT", 60000, "Dev");
        when(repository.save(any(Employee.class))).thenReturn(employee(1L, "Asha", "IT", 60000));

        EmployeeResponse response = service.create(request);

        assertEquals(1L, response.id());
        assertEquals("Asha", response.name());
        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(captor.capture());
        assertEquals("IT", captor.getValue().getDepartment());
    }

    @Test
    void getAll_returnsAllEmployeesAsResponses() {
        when(repository.findAll()).thenReturn(List.of(
                employee(1L, "Asha", "IT", 60000), employee(2L, "Ravi", "HR", 45000)));

        List<EmployeeResponse> result = service.getAll();

        assertEquals(2, result.size());
        assertEquals("Ravi", result.get(1).name());
    }

    @Test
    void getById_whenExists_returnsEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L, "Asha", "IT", 60000)));

        assertEquals("Asha", service.getById(1L).name());
    }

    @Test
    void getById_whenMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        EmployeeNotFoundException ex =
                assertThrows(EmployeeNotFoundException.class, () -> service.getById(99L));
        assertEquals("Employee not found with id: 99", ex.getMessage());
    }

    @Test
    void update_changesFieldsAndSaves() {
        Employee existing = employee(1L, "Asha", "IT", 60000);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        EmployeeResponse response = service.update(1L,
                new EmployeeRequest("Asha K", "asha@x.com", "IT", 70000, "Senior Dev"));

        assertEquals("Asha K", response.name());
        assertEquals(70000, response.salary());
        assertEquals("Senior Dev", existing.getDesignation());
    }

    @Test
    void update_whenMissing_throwsAndNeverSaves() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.update(99L,
                new EmployeeRequest("X", "x@x.com", "IT", 1, "Dev")));
        verify(repository, never()).save(any());
    }

    @Test
    void delete_whenExists_deletesEmployee() {
        Employee existing = employee(1L, "Asha", "IT", 60000);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_whenMissing_throwsAndNeverDeletes() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).delete(any());
    }

    @Test
    void getByDepartment_returnsOnlyThatDepartment() {
        when(repository.findByDepartment("IT"))
                .thenReturn(List.of(employee(1L, "Asha", "IT", 60000)));

        List<EmployeeResponse> result = service.getByDepartment("IT");

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).department());
    }

    @Test
    void getWithDepartment_combinesEmployeeAndDepartmentInfo() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L, "Asha", "IT", 60000)));
        when(departmentClient.findByName("IT"))
                .thenReturn(Optional.of(new DepartmentInfo("IT", "Bengaluru", "Kavita Rao")));

        EmployeeWithDepartmentResponse result = service.getWithDepartment(1L);

        assertEquals("Asha", result.employee().name());
        assertEquals("Bengaluru", result.department().location());
    }

    @Test
    void getWithDepartment_whenDepartmentUnknown_returnsEmployeeWithNullDepartment() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L, "Asha", "Legal", 60000)));
        when(departmentClient.findByName("Legal")).thenReturn(Optional.empty());

        EmployeeWithDepartmentResponse result = service.getWithDepartment(1L);

        assertEquals("Asha", result.employee().name());
        assertNull(result.department());
    }

    @Test
    void getWithDepartment_whenDepartmentServiceDown_propagatesException() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L, "Asha", "IT", 60000)));
        when(departmentClient.findByName("IT"))
                .thenThrow(new DepartmentServiceUnavailableException("down", new RuntimeException()));

        assertThrows(DepartmentServiceUnavailableException.class, () -> service.getWithDepartment(1L));
    }

    @Test
    void getWithDepartment_whenEmployeeMissing_neverCallsDepartmentService() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.getWithDepartment(99L));
        verify(departmentClient, never()).findByName(any());
    }
}
