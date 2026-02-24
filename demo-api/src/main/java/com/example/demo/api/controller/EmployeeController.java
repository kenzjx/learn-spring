package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import com.example.demo.application.dto.EmployeeCreateRequest;
import com.example.demo.application.dto.EmployeeUpdateRequest;
import com.example.demo.application.dto.PagedResult;
import com.example.demo.application.usecase.EmployeeUseCase;
import com.example.demo.domain.model.Employee;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "name", "email", "createdAt");

    private final EmployeeUseCase employeeUseCase;

    public EmployeeController(EmployeeUseCase employeeUseCase) {
        this.employeeUseCase = employeeUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('employees:read')")
    public List<Employee> getAll() {
        return employeeUseCase.getAll();
    }

    /**
     * Phân trang chuẩn Spring: ?page=0&size=10&sort=name,asc
     * Trả về PagedResult (content, number, size, totalElements, totalPages, first, last).
     */
    @GetMapping("/paged")
    @PreAuthorize("hasAuthority('employees:read')")
    public ApiResponse<PagedResult<Employee>> getPaged(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();
        String sortBy = "id";
        boolean ascending = true;
        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next();
            String property = order.getProperty();
            if (ALLOWED_SORT_FIELDS.contains(property)) {
                sortBy = property;
            }
            ascending = order.isAscending();
        }
        PagedResult<Employee> result = employeeUseCase.getPage(page, size, sortBy, ascending);
        return ApiResponse.ok(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('employees:read')")
    public Employee getById(@PathVariable Long id) {
        return employeeUseCase.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('employees:write')")
    public Employee create(@Valid @RequestBody EmployeeCreateRequest request) {
        Employee employee = new Employee(request.name, request.email);
        return employeeUseCase.create(employee);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('employees:write')")
    public Employee update(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        Employee employee = new Employee(request.name, request.email);
        return employeeUseCase.update(id, employee);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('employees:write')")
    public void delete(@PathVariable Long id) {
        employeeUseCase.delete(id);
    }
}
