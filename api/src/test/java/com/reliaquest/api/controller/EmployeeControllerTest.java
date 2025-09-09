package com.reliaquest.api.controller;

import com.reliaquest.api.controller.impl.EmployeeController;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(EmployeeController.class)
@ContextConfiguration(classes = {EmployeeController.class})
public class EmployeeControllerTest {

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private WebTestClient webTestClient;

    private final List<Employee> employees = new ArrayList<>();

    @BeforeEach
    public void setup() {
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000000"), "Karan", 50000, 31, "SE3", "test0@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000001"), "John", 500000, 58, "VP", "test1@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000002"), "Sam", 48000, 36, "STO", "test2@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000003"), "Asad", 60000, 39, "SSE", "test3@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000004"), "Jay", 450000, 56, "SPE", "test4@email.com"));
    }

    @Test
    void testGetAllEmployees() {

        Mockito.when(employeeService.getAllEmployees()).thenReturn(employees);

        webTestClient
                .get()
                .uri("/employee")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(Employee.class)
                .hasSize(5)
                .contains(employees.get(0), employees.get(1), employees.get(2), employees.get(3), employees.get(4));
    }

    @Test
    void testGetEmployeeById() {
        Employee employee = new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000012"),
                "Shruti",
                55000,
                30,
                "SE3",
                "test11@email.com");

        Mockito.when(employeeService.getEmployeeById("00000000-0000-0000-0000-000000000012"))
                .thenReturn(employee);

        webTestClient
                .get()
                .uri("/employee/00000000-0000-0000-0000-000000000012")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Employee.class)
                .isEqualTo(employee);
    }

    @Test
    void testGetEmployeesByNameSearch() {
        List<Employee> result = List.of(employees.get(1));
        Mockito.when(employeeService.getEmployeesByNameSearch("John")).thenReturn(result);

        webTestClient
                .get()
                .uri("/employee/search/John")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(Employee.class)
                .hasSize(1);
    }

    @Test
    void testGetHighestSalary() {
        Mockito.when(employeeService.getHighestSalaryOfEmployees()).thenReturn(500000);

        webTestClient
                .get()
                .uri("/employee/highestSalary")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Integer.class)
                .isEqualTo(500000);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        List<String> names = List.of("John", "Jay", "Asad");
        Mockito.when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

        webTestClient
                .get()
                .uri("/employee/topTenHighestEarningEmployeeNames")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(String.class);
    }

    @Test
    void testCreateEmployee() {
        CreateEmployeeRequest request = new CreateEmployeeRequest("Prasad", 400000, 52, "Product Manager");
        Employee employee = new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000013"),
                "Prasad",
                400000,
                52,
                "Product Manager",
                "test12@email.com");

        Mockito.when(employeeService.createEmployee(request)).thenReturn(employee);

        webTestClient
                .post()
                .uri("/employee")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Employee.class)
                .isEqualTo(employee);
    }

    @Test
    void testDeleteEmployeeById() {
        Mockito.when(employeeService.deleteEmployeeById("00000000-0000-0000-0000-000000000009"))
                .thenReturn("Deleted");

        webTestClient
                .delete()
                .uri("/employee/00000000-0000-0000-0000-000000000009")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(String.class)
                .isEqualTo("Deleted");
    }
}
