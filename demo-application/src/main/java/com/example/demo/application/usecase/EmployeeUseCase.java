package com.example.demo.application.usecase;

import com.example.demo.application.dto.PagedResult;
import com.example.demo.domain.model.Employee;

import java.util.List;

/**
 * Use case (port) cho nghiệp vụ Employee – implementation ở infrastructure.
 */
public interface EmployeeUseCase {

    List<Employee> getAll();

    /**
     * Phân trang chuẩn – page (0-based), size, sortBy (field: name, email, id, createdAt), ascending.
     */
    PagedResult<Employee> getPage(int page, int size, String sortBy, boolean ascending);

    Employee getById(Long id);

    Employee create(Employee employee);

    Employee update(Long id, Employee employee);

    void delete(Long id);
}
