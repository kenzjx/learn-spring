package com.example.demo.infrastructure.security;

import com.example.demo.infrastructure.persistence.entity.AppUserEntity;
import com.example.demo.infrastructure.persistence.entity.RoleEntity;
import com.example.demo.infrastructure.persistence.jpa.AppUserJpaRepository;
import com.example.demo.infrastructure.persistence.jpa.RoleJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Tạo user admin mẫu (password admin123) nếu chưa có user nào trong DB.
 */
@Component
@Order(1)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String USER_USERNAME = "user";
    private static final String USER_PASSWORD = "user123";

    private final AppUserJpaRepository userRepository;
    private final RoleJpaRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserJpaRepository userRepository,
                           RoleJpaRepository roleRepository,
                           @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        RoleEntity adminRole = roleRepository.findById(1L).orElse(null);
        RoleEntity userRole = roleRepository.findById(2L).orElse(null);
        if (adminRole == null || userRole == null) {
            log.warn("[DataInitializer] Role chưa có, bỏ qua tạo user.");
            return;
        }
        AppUserEntity admin = new AppUserEntity();
        admin.setUsername(ADMIN_USERNAME);
        admin.setPasswordHash(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setEmail("admin@demo.local");
        admin.setEnabled(true);
        admin.setRoles(Set.of(adminRole));
        admin.setCreatedAt(java.time.Instant.now());
        userRepository.save(admin);

        AppUserEntity user = new AppUserEntity();
        user.setUsername(USER_USERNAME);
        user.setPasswordHash(passwordEncoder.encode(USER_PASSWORD));
        user.setEmail("user@demo.local");
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));
        user.setCreatedAt(java.time.Instant.now());
        userRepository.save(user);

        log.info("[DataInitializer] Đã tạo user admin ({}), user ({}).", ADMIN_PASSWORD, USER_PASSWORD);
    }
}
