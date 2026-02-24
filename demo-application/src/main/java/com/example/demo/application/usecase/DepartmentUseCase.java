package com.example.demo.application.usecase;

import com.example.demo.domain.model.Department;

import java.util.List;

/**
 * Use case (port) cho nghiệp vụ Department – implementation ở infrastructure.
 */
public interface DepartmentUseCase {

    List<Department> getAll();

    Department create(Department department);
}
