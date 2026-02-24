package com.example.demo.domain.port;

import com.example.demo.domain.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) cho persistence Employee – implementation ở infrastructure.
 */
public interface EmployeeRepositoryPort {

    List<Employee> findAll();

    /**
     * Phân trang – page (0-based), size, sortBy (field name), ascending.
     * Trả về [content, totalElements] để build PagedResult bên ngoài.
     */
    PageSlice<Employee> findPage(int page, int size, String sortBy, boolean ascending);

    Optional<Employee> findById(Long id);

    Employee save(Employee employee);

    boolean existsById(Long id);

    boolean existsByEmail(String email);

    void deleteById(Long id);
}
