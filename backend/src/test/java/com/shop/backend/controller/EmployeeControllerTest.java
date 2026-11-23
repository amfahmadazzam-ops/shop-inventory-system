package com.shop.backend.controller;

import com.shop.backend.dto.EmployeeRequest;
import com.shop.backend.model.Employee;
import com.shop.backend.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {
    @Mock EmployeeService service;
    private EmployeeController controller;

    @BeforeEach
    void setup() { controller = new EmployeeController(service); }

    private Employee employee() {
        Employee e = new Employee();
        e.setName("Ahmad");
        e.setPhone("0791234567");
        e.setActive(true);
        return e;
    }

    @Test
    void createEmployee201() {
        when(service.addEmployee("Ahmad", "0791234567")).thenReturn(employee());
        var response = controller.addEmployee(new EmployeeRequest("Ahmad", "0791234567"));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Ahmad", response.getBody().name());
    }

    @Test
    void getAllMapsToResponses() {
        when(service.getAllEmployees()).thenReturn(List.of(employee()));
        assertEquals(1, controller.getAllEmployees().getBody().size());
    }

    @Test
    void getOneMapsToResponse() {
        when(service.getEmployeeById(1L)).thenReturn(employee());
        assertEquals("Ahmad", controller.getEmployeeById(1L).getBody().name());
    }

    @Test
    void updateEmployeeDelegates() {
        when(service.updateEmployee(1L, "Ahmad", "123")).thenReturn(employee());
        assertEquals(HttpStatus.OK,
                controller.updateEmployee(1L, new EmployeeRequest("Ahmad", "123")).getStatusCode());
    }

    @Test
    void deactivateDelegates() {
        when(service.deactivateEmployee(1L)).thenReturn(employee());
        assertEquals(HttpStatus.OK, controller.deactivateEmployee(1L).getStatusCode());
    }

    @Test
    void activateDelegates() {
        when(service.activateEmployee(1L)).thenReturn(employee());
        assertEquals(HttpStatus.OK, controller.activateEmployee(1L).getStatusCode());
    }
}
