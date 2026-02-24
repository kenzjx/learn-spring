package com.example.demo.config;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;

/**
 * Không còn dùng làm bean (Flyway đã chạy trong FlywayRunner.run() trước Spring).
 * Giữ class để tránh lỗi reference nếu có; có thể xóa file nếu không cần.
 */
// @Component("flywayMigrationRunner")  // tắt: không cần bean, tránh lỗi thiếu bean Flyway
public class FlywayMigrationRunner implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(FlywayMigrationRunner.class);

    private final Flyway flyway;

    public FlywayMigrationRunner(Flyway flyway) {
        this.flyway = flyway;
    }

    @Override
    public void afterPropertiesSet() {
        log.info("Flyway: đang chạy migration...");
        flyway.migrate();
        log.info("Flyway: migration hoàn tất.");
    }
}
