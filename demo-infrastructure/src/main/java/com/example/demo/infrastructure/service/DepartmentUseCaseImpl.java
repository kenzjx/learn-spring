package com.example.demo.infrastructure.service;

import com.example.demo.application.usecase.DepartmentUseCase;
import com.example.demo.domain.model.Department;
import com.example.demo.domain.port.DepartmentRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentUseCaseImpl implements DepartmentUseCase {

    private final DepartmentRepositoryPort repository;

    public DepartmentUseCaseImpl(DepartmentRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public Department create(Department department) {
        department.setId(null);
        return repository.save(department);
    }
}
