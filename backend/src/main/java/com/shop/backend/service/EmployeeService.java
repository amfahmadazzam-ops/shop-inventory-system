
package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Employee;
import com.shop.backend.repository.EmployeeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public Employee addEmployee(String name, String phone) {
        validateEmployee(name, phone);

        Employee employee = new Employee();
        employee.setName(name.trim());
        employee.setPhone(phone);
        employee.setActive(true);

        return employeeRepository.save(employee);
    }

    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found: " + id
                        ));
    }

    @Transactional
    public Employee updateEmployee(Long id, String name, String phone) {
        validateEmployee(name, phone);

        Employee employee = getEmployeeById(id);

        employee.setName(name.trim());
        employee.setPhone(phone);

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee deactivateEmployee(Long id) {
        Employee employee = getEmployeeById(id);

        employee.setActive(false);

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee activateEmployee(Long id) {
        Employee employee = getEmployeeById(id);

        employee.setActive(true);

        return employeeRepository.save(employee);
    }

    private void validateEmployee(String name, String phone) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Invalid employee name");
        }

        if (phone != null && phone.length() > 20) {
            throw new IllegalArgumentException("Invalid phone number");
        }
    }
}
