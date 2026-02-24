package com.example.demo.config;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * Chạy Flyway migration ngay khi context bắt đầu khởi tạo (trước khi tạo bất kỳ bean nào).
 * Đảm bảo bảng đã có trước khi Hibernate validate.
 */
public class FlywayInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger log = LoggerFactory.getLogger(FlywayInitializer.class);

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        Environment env = applicationContext.getEnvironment();
        String url = env.getProperty("spring.datasource.url");
        String username = env.getProperty("spring.datasource.username");
        String password = env.getProperty("spring.datasource.password");

        if (url == null || username == null || password == null) {
            log.warn("Flyway: thiếu config datasource, bỏ qua migration.");
            return;
        }

        log.info("Flyway: đang chạy migration...");
        Flyway flyway = Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
        flyway.migrate();
        log.info("Flyway: migration hoàn tất.");
    }
}
