package com.example.demo.infrastructure.persistence.jpa;

import com.example.demo.infrastructure.persistence.entity.AppUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AppUserJpaRepository extends JpaRepository<AppUserEntity, Long> {

    @Query("SELECT u FROM AppUserEntity u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.policies WHERE u.username = :username")
    Optional<AppUserEntity> findByUsernameWithRolesAndPolicies(String username);

    boolean existsByUsername(String username);
}
