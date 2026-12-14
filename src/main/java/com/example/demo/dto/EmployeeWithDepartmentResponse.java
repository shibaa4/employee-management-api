package com.example.demo.dto;

// department is null when department-service has no record for the employee's department
public record EmployeeWithDepartmentResponse(EmployeeResponse employee, DepartmentInfo department) {
}
