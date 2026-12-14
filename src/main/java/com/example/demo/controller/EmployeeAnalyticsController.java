package com.example.demo.controller;

import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees/analytics")
public class EmployeeAnalyticsController {

    private final EmployeeAnalyticsService service;

    public EmployeeAnalyticsController(EmployeeAnalyticsService service) {
        this.service = service;
    }

    @GetMapping("/department/{department}")
    public List<EmployeeResponse> byDepartment(@PathVariable String department) {
        return service.filterByDepartment(department);
    }

    @GetMapping("/salary-above/{amount}")
    public List<EmployeeResponse> salaryAbove(@PathVariable double amount) {
        return service.earningMoreThan(amount);
    }

    // /sorted-by-salary?desc=true ; @RequestParam reads the query string, with a default if absent
    @GetMapping("/sorted-by-salary")
    public List<EmployeeResponse> sortedBySalary(@RequestParam(defaultValue = "false") boolean desc) {
        return service.sortedBySalary(desc);
    }

    @GetMapping("/highest-paid")
    public ResponseEntity<EmployeeResponse> highestPaid() {
        return service.highestPaid()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/average-salary")
    public Map<String, Double> averageSalary() {
        return Map.of("averageSalary", service.averageSalary());
    }

    @GetMapping("/group-by-department")
    public Map<String, List<EmployeeResponse>> groupByDepartment() {
        return service.groupByDepartment();
    }
}
