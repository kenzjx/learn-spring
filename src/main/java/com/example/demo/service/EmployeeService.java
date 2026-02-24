package com.example.demo.service;

import com.example.demo.entities.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)  // không track, tối ưu cho read (giống AsNoTracking)
    public List<Employee> getAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Employee getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    }

    public Employee create(Employee employee) {
        if (employee.getEmail() != null && repo.existsByEmail(employee.getEmail())) {
            throw new RuntimeException("Email already exists: " + employee.getEmail());
        }
        return repo.save(employee);
    }

    public Employee update(Long id, Employee updatedEmployee) {
        Employee existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));

        existing.setName(updatedEmployee.getName());
        existing.setEmail(updatedEmployee.getEmail());
        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Employee not found: " + id);
        }
        repo.deleteById(id);
    }
}
