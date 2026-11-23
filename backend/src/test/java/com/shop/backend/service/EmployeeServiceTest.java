package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Employee;
import com.shop.backend.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() { service = new EmployeeService(repository); }

    private Employee existing() {
        Employee e = new Employee();
        e.setName("Mohammad");
        e.setPhone("0791234567");
        e.setActive(true);
        return e;
    }

    private void returnSavedEmployee() {
        when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createEmployeeActiveByDefault() {
        returnSavedEmployee();
        Employee result = service.addEmployee("  Mohammad ", "0791234567");
        assertEquals("Mohammad", result.getName());
        assertTrue(result.getActive());
        verify(repository).save(result);
    }

    @Test
    void nullPhoneAllowed() {
        returnSavedEmployee();
        assertNull(service.addEmployee("Mohammad", null).getPhone());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void invalidEmployeeNamesRejected(String name) {
        assertThrows(IllegalArgumentException.class, () -> service.addEmployee(name, "0"));
        verify(repository, never()).save(any());
    }

    @Test
    void employeeName100Allowed101Rejected() {
        returnSavedEmployee();
        assertEquals(100, service.addEmployee("A".repeat(100), null).getName().length());
        assertThrows(IllegalArgumentException.class,
                () -> service.addEmployee("A".repeat(101), null));
    }

    @Test
    void phoneMax20AllowedAnd21Rejected() {
        returnSavedEmployee();
        assertEquals(20, service.addEmployee("A", "1".repeat(20)).getPhone().length());
        assertThrows(IllegalArgumentException.class,
                () -> service.addEmployee("A", "1".repeat(21)));
    }

    @Test
    void fetchAllEmployees() {
        Employee employee = existing();
        when(repository.findAll()).thenReturn(List.of(employee));
        assertEquals(List.of(employee), service.getAllEmployees());
    }

    @Test
    void findExistingEmployee() {
        Employee employee = existing();
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        assertSame(employee, service.getEmployeeById(1L));
    }

    @Test
    void missingEmployeeReturns404TypeException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getEmployeeById(999L));
    }

    @Test
    void updateEmployeeChangesBothFields() {
        Employee employee = existing();
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        returnSavedEmployee();
        Employee updated = service.updateEmployee(1L, " Ahmad ", "123");
        assertEquals("Ahmad", updated.getName());
        assertEquals("123", updated.getPhone());
    }

    @Test
    void invalidUpdateFailsBeforeSaving() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateEmployee(1L, " ", "123"));
        verify(repository, never()).save(any());
    }

    @Test
    void deactivateEmployee() {
        Employee employee = existing();
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        returnSavedEmployee();
        assertFalse(service.deactivateEmployee(1L).getActive());
    }

    @Test
    void reactivateEmployee() {
        Employee employee = existing();
        employee.setActive(false);
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        returnSavedEmployee();
        assertTrue(service.activateEmployee(1L).getActive());
    }
}
