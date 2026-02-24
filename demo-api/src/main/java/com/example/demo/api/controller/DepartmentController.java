package com.example.demo.api.controller;

import com.example.demo.application.usecase.DepartmentUseCase;
import com.example.demo.domain.model.Department;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

    private final DepartmentUseCase departmentUseCase;

    public DepartmentController(DepartmentUseCase departmentUseCase) {
        this.departmentUseCase = departmentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('departments:read')")
    public List<Department> getAll() {
        return departmentUseCase.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('departments:write')")
    public Department create(@RequestBody Department department) {
        department.setId(null);
        return departmentUseCase.create(department);
    }
}
