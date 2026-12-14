package com.example.demo.service;

import com.example.demo.client.DepartmentClient;
import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.dto.EmployeeWithDepartmentResponse;
import com.example.demo.entity.Employee;
import com.example.demo.exception.EmployeeNotFoundException;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;
    private final DepartmentClient departmentClient;

    // Constructor injection: Spring passes in the beans this service depends on.
    public EmployeeService(EmployeeRepository repository, DepartmentClient departmentClient) {
        this.repository = repository;
        this.departmentClient = departmentClient;
    }

    public EmployeeWithDepartmentResponse getWithDepartment(Long id) {
        Employee employee = findOrThrow(id);
        return new EmployeeWithDepartmentResponse(
                EmployeeResponse.from(employee),
                departmentClient.findByName(employee.getDepartment()).orElse(null));
    }

    public EmployeeResponse create(EmployeeRequest request) {
        Employee employee = new Employee(
                request.name(), request.email(), request.department(),
                request.salary(), request.designation());
        return EmployeeResponse.from(repository.save(employee));
    }

    public List<EmployeeResponse> getAll() {
        return repository.findAll().stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    public EmployeeResponse getById(Long id) {
        return EmployeeResponse.from(findOrThrow(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findOrThrow(id);
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setSalary(request.salary());
        employee.setDesignation(request.designation());
        return EmployeeResponse.from(repository.save(employee));
    }

    public void delete(Long id) {
        Employee employee = findOrThrow(id);
        repository.delete(employee);
    }

    public List<EmployeeResponse> getByDepartment(String department) {
        return repository.findByDepartment(department).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    // Reused by getById, update and delete: empty Optional -> our exception.
    private Employee findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
