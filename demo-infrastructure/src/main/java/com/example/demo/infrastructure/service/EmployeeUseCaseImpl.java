package com.example.demo.infrastructure.service;

import com.example.demo.application.dto.PagedResult;
import com.example.demo.application.usecase.EmployeeUseCase;
import com.example.demo.domain.model.Employee;
import com.example.demo.domain.port.EmployeeRepositoryPort;
import com.example.demo.domain.port.PageSlice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeUseCaseImpl implements EmployeeUseCase {

    private final EmployeeRepositoryPort repository;

    public EmployeeUseCaseImpl(EmployeeRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Employee> getPage(int page, int size, String sortBy, boolean ascending) {
        PageSlice<Employee> slice = repository.findPage(page, size, sortBy, ascending);
        return PagedResult.of(slice.content(), page, size, slice.totalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    }

    @Override
    @Transactional
    public Employee create(Employee employee) {
        if (employee.getEmail() != null && repository.existsByEmail(employee.getEmail())) {
            throw new RuntimeException("Email already exists: " + employee.getEmail());
        }
        return repository.save(employee);
    }

    @Override
    @Transactional
    public Employee update(Long id, Employee updatedEmployee) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
        existing.setName(updatedEmployee.getName());
        existing.setEmail(updatedEmployee.getEmail());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Employee not found: " + id);
        }
        repository.deleteById(id);
    }
}
