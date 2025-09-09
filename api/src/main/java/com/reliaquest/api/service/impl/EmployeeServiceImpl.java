package com.reliaquest.api.service.impl;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.DeleteEmployeeRequest;
import com.reliaquest.api.model.DeleteEmployeeResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeListResponse;
import com.reliaquest.api.model.EmployeeResponse;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.api.utils.RestTemplateHelper;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private RestTemplate restTemplate;

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    @Override
    public List<Employee> getAllEmployees() {
        log.debug("Inside getAllEmployees");
        try {
            ResponseEntity<EmployeeListResponse> response =
                    restTemplate.getForEntity(BASE_URL, EmployeeListResponse.class);
            return response.getBody().getData();
        } catch (HttpClientErrorException.NotFound ex) {
            log.error("No employees found.");
            throw new EmployeeNotFoundException("No employees found.");
        } catch (RestClientException ex) {
            log.error("Failed to fetch employees", ex);
            throw new EmployeeServiceException("Unable to fetch employee data", ex);
        }
    }

    @Override
    public List<Employee> getEmployeesByNameSearch(String empName) {
        log.debug("Searching employees with name: {}", empName);
        List<Employee> employees = getAllEmployees().stream()
                .filter(e -> e.getEmployee_name().toLowerCase().contains(empName.toLowerCase()))
                .collect(Collectors.toList());

        if (employees.isEmpty()) {
            log.warn("No matching employees with name : {}", empName);
            throw new EmployeeNotFoundException("Employee with name '" + empName + "' not found.");
        }

        return employees;
    }

    @Override
    public Employee getEmployeeById(String id) {
        String url = BASE_URL + "/" + id;
        try {
            ResponseEntity<EmployeeResponse> response = restTemplate.getForEntity(url, EmployeeResponse.class);
            return response.getBody().getData();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new EmployeeNotFoundException("Employee with ID " + id + " not found.");
        } catch (RestClientException ex) {
            log.error("Error retrieving employee by ID", ex);
            throw new EmployeeServiceException("Unable to fetch employee with ID " + id, ex);
        }
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        return getAllEmployees().stream()
                .max(Comparator.comparing(Employee::getEmployee_salary))
                .map(Employee::getEmployee_salary)
                .orElseThrow(() -> new EmployeeNotFoundException("No employees found to determine highest salary."));
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        return getAllEmployees().stream()
                .sorted(Comparator.comparing(Employee::getEmployee_salary).reversed())
                .limit(10)
                .map(Employee::getEmployee_name)
                .collect(Collectors.toList());
    }

    @Override
    public Employee createEmployee(CreateEmployeeRequest employeeInput) {
        try {
            log.debug("Creating employee with req:{}", employeeInput);
            HttpEntity<CreateEmployeeRequest> request = RestTemplateHelper.buildJsonRequest(employeeInput);
            ResponseEntity<EmployeeResponse> response =
                    restTemplate.postForEntity(BASE_URL, request, EmployeeResponse.class);
            return response.getBody().getData();
        } catch (RestClientException ex) {
            log.error("Failed to create employee", ex);
            throw new EmployeeServiceException("Employee creation failed", ex);
        }
    }

    @Override
    public String deleteEmployeeById(String id) {
        log.debug("Employee id to be deleted : {}", id);
        Employee empToBeDeleted = getEmployeeById(id);
        log.debug("Found Employee to be deleted : {}", empToBeDeleted);
        try {
            DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest(empToBeDeleted.getEmployee_name());
            HttpEntity<DeleteEmployeeRequest> request = RestTemplateHelper.buildJsonRequest(deleteRequest);
            restTemplate.exchange(BASE_URL, HttpMethod.DELETE, request, DeleteEmployeeResponse.class);
            log.info("Deleted employee with name : {}", empToBeDeleted.getEmployee_name());
            return empToBeDeleted.getEmployee_name();
        } catch (RestClientException ex) {
            log.error("Failed to delete employee with ID {}", id, ex);
            throw new EmployeeServiceException("Unable to delete employee with ID " + id, ex);
        }
    }
}
