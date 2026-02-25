package com.example.demo.api.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public final class FlywayRunner {

    private static final Logger log = LoggerFactory.getLogger(FlywayRunner.class);

    @SuppressWarnings("unchecked")
    public static void run() {
        String url = null, username = null, password = null;
        try {
            Yaml yaml = new Yaml();
            try (InputStream in = FlywayRunner.class.getResourceAsStream("/application.yml")) {
                if (in != null) {
                    Map<String, Object> root = yaml.load(in);
                    if (root != null && root.containsKey("spring")) {
                        Map<String, Object> spring = (Map<String, Object>) root.get("spring");
                        if (spring != null && spring.containsKey("datasource")) {
                            Map<String, Object> ds = (Map<String, Object>) spring.get("datasource");
                            if (ds != null) {
                                url = (String) ds.get("url");
                                username = (String) ds.get("username");
                                password = (String) ds.get("password");
                            }
                        }
                    }
                }
            }
            try (InputStream in = FlywayRunner.class.getResourceAsStream("/application-dev.yml")) {
                if (in != null) {
                    Map<String, Object> root = yaml.load(in);
                    if (root != null && root.containsKey("spring")) {
                        Map<String, Object> spring = (Map<String, Object>) root.get("spring");
                        if (spring != null && spring.containsKey("datasource")) {
                            Map<String, Object> ds = (Map<String, Object>) spring.get("datasource");
                            if (ds != null) {
                                if (ds.get("url") != null) url = (String) ds.get("url");
                                if (ds.get("username") != null) username = (String) ds.get("username");
                                if (ds.get("password") != null) password = (String) ds.get("password");
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Flyway: không đọc được config từ yml: {}", e.getMessage());
        }

        if (url == null || username == null || password == null) {
            log.warn("Flyway: thiếu datasource, bỏ qua migration.");
            return;
        }

        log.info("Flyway: đang chạy migration...");
        Flyway flyway = Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
        try {
            flyway.migrate();
        } catch (FlywayValidateException e) {
            log.warn("Flyway: validation failed (checksum mismatch), running repair then migrate again: {}", e.getMessage());
            flyway.repair();
            Flyway.configure()
                    .dataSource(url, username, password)
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .load()
                    .migrate();
        }
        log.info("Flyway: migration hoàn tất.");
    }
}
