
package com.shop.backend.controller;

import com.shop.backend.dto.*;
import com.shop.backend.model.Employee;
import com.shop.backend.service.EmployeeService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> addEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        Employee employee = employeeService.addEmployee(
                request.name(),
                request.phone()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(employee));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {

        List<EmployeeResponse> employees = employeeService.getAllEmployees()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable Long id) {

        Employee employee = employeeService.getEmployeeById(id);

        return ResponseEntity.ok(toResponse(employee));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        Employee employee = employeeService.updateEmployee(
                id,
                request.name(),
                request.phone()
        );

        return ResponseEntity.ok(toResponse(employee));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<EmployeeResponse> deactivateEmployee(
            @PathVariable Long id) {

        Employee employee = employeeService.deactivateEmployee(id);

        return ResponseEntity.ok(toResponse(employee));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<EmployeeResponse> activateEmployee(
            @PathVariable Long id) {

        Employee employee = employeeService.activateEmployee(id);

        return ResponseEntity.ok(toResponse(employee));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getPhone(),
                employee.getActive()
        );
    }
}
