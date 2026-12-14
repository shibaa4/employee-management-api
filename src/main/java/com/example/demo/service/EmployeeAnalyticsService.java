package com.example.demo.service;

import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmployeeAnalyticsService {

    private final EmployeeRepository repository;

    public EmployeeAnalyticsService(EmployeeRepository repository) {
        this.repository = repository;
    }

    // filter: keep only elements for which the Predicate (lambda returning boolean) is true
    public List<EmployeeResponse> filterByDepartment(String department) {
        return repository.findAll().stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(department))
                .map(EmployeeResponse::from)
                .toList();
    }

    public List<EmployeeResponse> earningMoreThan(double minSalary) {
        return repository.findAll().stream()
                .filter(e -> e.getSalary() > minSalary)
                .map(EmployeeResponse::from)
                .toList();
    }

    // sorted: takes a Comparator, which says how to compare two employees
    public List<EmployeeResponse> sortedBySalary(boolean descending) {
        Comparator<Employee> bySalary = Comparator.comparingDouble(Employee::getSalary);
        if (descending) {
            bySalary = bySalary.reversed();
        }
        return repository.findAll().stream()
                .sorted(bySalary)
                .map(EmployeeResponse::from)
                .toList();
    }

    // max returns an Optional because the list could be empty
    public Optional<EmployeeResponse> highestPaid() {
        return repository.findAll().stream()
                .max(Comparator.comparingDouble(Employee::getSalary))
                .map(EmployeeResponse::from);
    }

    // mapToDouble turns Stream<Employee> into a DoubleStream; average() gives OptionalDouble
    public double averageSalary() {
        return repository.findAll().stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0);
    }

    // groupingBy builds a Map: key = department, value = list of employees in it
    public Map<String, List<EmployeeResponse>> groupByDepartment() {
        return repository.findAll().stream()
                .map(EmployeeResponse::from)
                .collect(Collectors.groupingBy(EmployeeResponse::department));
    }
}
