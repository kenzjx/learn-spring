package com.example.demo.infrastructure.persistence.adapter;

import com.example.demo.domain.model.Department;
import com.example.demo.domain.port.DepartmentRepositoryPort;
import com.example.demo.infrastructure.persistence.entity.DepartmentEntity;
import com.example.demo.infrastructure.persistence.jpa.DepartmentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Component
public class DepartmentRepositoryAdapter implements DepartmentRepositoryPort {

    private final DepartmentJpaRepository jpaRepository;

    public DepartmentRepositoryAdapter(DepartmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Department> findAll() {
        return StreamSupport.stream(jpaRepository.findAll().spliterator(), false)
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Department> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Department> findByCode(String code) {
        return jpaRepository.findByCode(code).map(this::toDomain);
    }

    @Override
    public Department save(Department department) {
        DepartmentEntity entity = toEntity(department);
        entity = jpaRepository.save(entity);
        return toDomain(entity);
    }

    private Department toDomain(DepartmentEntity e) {
        Department d = new Department(e.getName(), e.getCode());
        d.setId(e.getId());
        return d;
    }

    private DepartmentEntity toEntity(Department d) {
        DepartmentEntity e = new DepartmentEntity();
        e.setId(d.getId());
        e.setName(d.getName());
        e.setCode(d.getCode());
        return e;
    }
}
