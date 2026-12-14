package com.example.demo.dto;

import com.example.demo.entity.Employee;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        String department,
        double salary,
        String designation
) {

    // Converts a database entity into the shape we send to clients.
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(
                e.getId(), e.getName(), e.getEmail(),
                e.getDepartment(), e.getSalary(), e.getDesignation());
    }
}
