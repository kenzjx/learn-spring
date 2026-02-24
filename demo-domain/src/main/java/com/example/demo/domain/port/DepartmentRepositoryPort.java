package com.example.demo.domain.port;

import com.example.demo.domain.model.Department;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) cho persistence Department – implementation ở infrastructure.
 */
public interface DepartmentRepositoryPort {

    List<Department> findAll();

    Optional<Department> findById(Long id);

    Optional<Department> findByCode(String code);

    Department save(Department department);
}
