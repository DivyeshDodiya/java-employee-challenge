package com.reliaquest.api.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.DeleteEmployeeRequest;
import com.reliaquest.api.model.DeleteEmployeeResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeListResponse;
import com.reliaquest.api.model.EmployeeResponse;
import com.reliaquest.api.service.impl.EmployeeServiceImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService = new EmployeeServiceImpl();

    private EmployeeListResponse employeeListResponse;
    private final String baseUrl = "http://localhost:8112/api/v1/employee";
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
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000005"), "Jay", 400000, 52, "SPE", "test5@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000006"),
                "Akshay",
                35000,
                24,
                "SE1",
                "test6@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000007"),
                "Prathmesh",
                40000,
                26,
                "SE2",
                "test7@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000008"),
                "Abhishek",
                65000,
                28,
                "SSE",
                "test8@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000009"),
                "Vjay",
                200000,
                45,
                "Manager",
                "test9@email.com"));
        employees.add(new Employee(
                UUID.fromString("00000000-0000-0000-0000-000000000010"), "Amit", 45000, 35, "SPE", "test10@email.com"));
        employeeListResponse = new EmployeeListResponse(employees, "Success");
    }

    @Test
    public void testGetAllEmployees() throws Exception {
        when(restTemplate.getForEntity(baseUrl, EmployeeListResponse.class))
                .thenReturn(ResponseEntity.ok(employeeListResponse));
        List<Employee> employeeList = employeeService.getAllEmployees();
        assertEquals(employeeList.size(), 11);
        assertEquals(employeeList.get(0).getEmployee_name(), "Karan");
        assertEquals(employeeList.get(2).getEmployee_name(), "Sam");
    }

    @Test
    void getAllEmployees_httpError_throwsException() {
        HttpClientErrorException exception =
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, null, null);
        when(restTemplate.getForEntity(anyString(), eq(EmployeeListResponse.class)))
                .thenThrow(exception);

        assertThatThrownBy(() -> employeeService.getAllEmployees()).isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    public void testGetEmployeesByNameSearch() throws Exception {
        when(restTemplate.getForEntity(baseUrl, EmployeeListResponse.class))
                .thenReturn(ResponseEntity.ok(employeeListResponse));
        List<Employee> employeeList = employeeService.getEmployeesByNameSearch("Asad");
        assertEquals(employeeList.size(), 1);
        assertEquals(employeeList.get(0).getEmployee_name(), "Asad");
    }

    @Test
    void getEmployeesByNameSearch_notFound() {
        when(restTemplate.getForEntity(anyString(), eq(EmployeeListResponse.class)))
                .thenReturn(ResponseEntity.ok(employeeListResponse));

        assertThatThrownBy(() -> employeeService.getEmployeesByNameSearch("bob"))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    public void testGetEmployeeById() throws Exception {
        String id = "00000000-0000-0000-0000-000000000000";
        EmployeeResponse employeeResponse = new EmployeeResponse(employees.get(0), "Success");
        when(restTemplate.getForEntity(baseUrl + "/" + id, EmployeeResponse.class))
                .thenReturn(ResponseEntity.ok(employeeResponse));

        Employee employee = employeeService.getEmployeeById(id);

        assertEquals(employee.getEmployee_name(), employeeResponse.getData().getEmployee_name());
    }

    @Test
    void getEmployeeById_notFound_throwsException() {

        HttpClientErrorException exception =
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, null, null);

        when(restTemplate.getForEntity(contains("/1"), eq(EmployeeResponse.class)))
                .thenThrow(exception);

        assertThatThrownBy(() -> employeeService.getEmployeeById("1")).isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    public void testGetHighestSalaryOfEmployees() throws Exception {
        when(restTemplate.getForEntity(baseUrl, EmployeeListResponse.class))
                .thenReturn(ResponseEntity.ok(employeeListResponse));
        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();

        assertEquals(highestSalary, Integer.valueOf(500000));
    }

    @Test
    public void testGetTopTenHighestEarningEmployeeNames() throws Exception {
        when(restTemplate.getForEntity(baseUrl, EmployeeListResponse.class))
                .thenReturn(ResponseEntity.ok(employeeListResponse));
        List<String> topTenSalariesEmployee = employeeService.getTopTenHighestEarningEmployeeNames();
        assertEquals(topTenSalariesEmployee.contains("John"), true);
        assertEquals(topTenSalariesEmployee.contains("Jay"), true);
        assertEquals(topTenSalariesEmployee.contains("Akshay"), false);
        assertEquals(topTenSalariesEmployee.size(), 10);
    }

    @Test
    public void testCreateEmployee() throws Exception {
        CreateEmployeeRequest createEmployeeRequest = new CreateEmployeeRequest("Karan", 50000, 31, "SE3");
        EmployeeResponse employeeResponse = new EmployeeResponse(employees.get(0), "Success");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateEmployeeRequest> request = new HttpEntity<>(createEmployeeRequest, headers);

        when(restTemplate.postForEntity(eq(baseUrl), eq(request), eq(EmployeeResponse.class)))
                .thenReturn(ResponseEntity.ok(employeeResponse));

        Employee employee = employeeService.createEmployee(createEmployeeRequest);
        assertEquals(employee.getEmployee_name(), "Karan");
    }

    @Test
    public void testDeleteEmployee() throws Exception {
        String id = "00000000-0000-0000-0000-000000000000";
        EmployeeResponse empToBeDeleted = new EmployeeResponse(employees.get(0), "Success");
        when(restTemplate.getForEntity(baseUrl + "/" + id, EmployeeResponse.class))
                .thenReturn(ResponseEntity.ok(empToBeDeleted));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DeleteEmployeeRequest> request = new HttpEntity<>(
                new DeleteEmployeeRequest(empToBeDeleted.getData().getEmployee_name()), headers);

        DeleteEmployeeResponse deleteEmployeeResponse = new DeleteEmployeeResponse(true, "Success");
        when(restTemplate.exchange(eq(baseUrl), eq(HttpMethod.DELETE), eq(request), eq(DeleteEmployeeResponse.class)))
                .thenReturn(ResponseEntity.ok(deleteEmployeeResponse));

        assertEquals(
                employeeService.deleteEmployeeById(id), empToBeDeleted.getData().getEmployee_name());
    }
}
