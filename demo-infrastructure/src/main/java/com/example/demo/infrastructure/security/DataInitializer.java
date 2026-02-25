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
 * Tạo user admin/user mẫu (password admin123, user123) nếu chưa có.
 * Nếu đã có user do Flyway V5 seed với hash placeholder, sửa lại mật khẩu cho đúng.
 */
@Component
@Order(1)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String USER_USERNAME = "user";
    private static final String USER_PASSWORD = "user123";
    /** Hash placeholder trong V5__seed_sample_data.sql – không khớp admin123. */
    private static final String PLACEHOLDER_HASH = "$2a$10$8K1p/a0dL2LXKZvJQZvJQeK1p/a0dL2LXKZvJQZvJQZvJQZvJQZvJQ";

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
        if (userRepository.count() == 0) {
            createUsers();
            return;
        }
        fixPlaceholderPasswords();
    }

    private void createUsers() {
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
        admin.setCreatedAt(java.time.LocalDateTime.now());
        userRepository.save(admin);

        AppUserEntity user = new AppUserEntity();
        user.setUsername(USER_USERNAME);
        user.setPasswordHash(passwordEncoder.encode(USER_PASSWORD));
        user.setEmail("user@demo.local");
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));
        user.setCreatedAt(java.time.LocalDateTime.now());
        userRepository.save(user);

        log.info("[DataInitializer] Đã tạo user admin ({}), user ({}).", ADMIN_PASSWORD, USER_PASSWORD);
    }

    /** Sửa mật khẩu admin/user nếu đang dùng hash placeholder từ Flyway V5. */
    private void fixPlaceholderPasswords() {
        userRepository.findByUsernameWithRolesAndPolicies(ADMIN_USERNAME).ifPresent(u -> {
            if (PLACEHOLDER_HASH.equals(u.getPasswordHash())) {
                u.setPasswordHash(passwordEncoder.encode(ADMIN_PASSWORD));
                userRepository.save(u);
                log.info("[DataInitializer] Đã cập nhật mật khẩu admin sang '{}'.", ADMIN_PASSWORD);
            }
        });
        userRepository.findByUsernameWithRolesAndPolicies(USER_USERNAME).ifPresent(u -> {
            if (PLACEHOLDER_HASH.equals(u.getPasswordHash())) {
                u.setPasswordHash(passwordEncoder.encode(USER_PASSWORD));
                userRepository.save(u);
                log.info("[DataInitializer] Đã cập nhật mật khẩu user sang '{}'.", USER_PASSWORD);
            }
        });
    }
}
