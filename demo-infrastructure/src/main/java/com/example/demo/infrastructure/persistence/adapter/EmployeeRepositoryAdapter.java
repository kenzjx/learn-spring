package com.example.demo.infrastructure.persistence.adapter;

import com.example.demo.domain.model.Employee;
import com.example.demo.domain.port.PageSlice;
import com.example.demo.domain.port.EmployeeRepositoryPort;
import com.example.demo.infrastructure.persistence.entity.EmployeeEntity;
import com.example.demo.infrastructure.persistence.jpa.EmployeeJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Component
public class EmployeeRepositoryAdapter implements EmployeeRepositoryPort {

    private final EmployeeJpaRepository jpaRepository;

    public EmployeeRepositoryAdapter(EmployeeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Employee> findAll() {
        return StreamSupport.stream(jpaRepository.findAll().spliterator(), false)
                .map(this::toDomain)
                .toList();
    }

    @Override
    public PageSlice<Employee> findPage(int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        var pageResult = jpaRepository.findAll(pageable);
        List<Employee> content = pageResult.getContent().stream().map(this::toDomain).toList();
        return new PageSlice<>(content, pageResult.getTotalElements());
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Employee save(Employee employee) {
        EmployeeEntity entity = toEntity(employee);
        entity = jpaRepository.save(entity);
        return toDomain(entity);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private Employee toDomain(EmployeeEntity e) {
        Employee d = new Employee(e.getName(), e.getEmail());
        d.setId(e.getId());
        d.setCreatedAt(e.getCreatedAt() != null
                ? e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()
                : null);
        return d;
    }

    private EmployeeEntity toEntity(Employee d) {
        EmployeeEntity e = new EmployeeEntity();
        e.setId(d.getId());
        e.setName(d.getName());
        e.setEmail(d.getEmail());
        Instant instant = d.getCreatedAt() != null ? d.getCreatedAt() : Instant.now();
        e.setCreatedAt(instant.atZone(ZoneId.systemDefault()).toLocalDateTime());
        return e;
    }
}
