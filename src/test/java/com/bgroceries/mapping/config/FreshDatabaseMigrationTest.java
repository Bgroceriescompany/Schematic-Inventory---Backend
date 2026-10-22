package com.bgroceries.mapping.config;

import org.flywaydb.core.Flyway;
import com.bgroceries.mapping.MappingBackendApplication;
import com.bgroceries.mapping.repository.UserRepository;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.DriverManager;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Opt-in PostgreSQL check. Uses and removes only its own isolated schema. */
@EnabledIfEnvironmentVariable(named = "RAILWAY_TEST_DB_URL", matches = "jdbc:postgresql://localhost:5432/mapping_railway_deploy_qa_.*")
class FreshDatabaseMigrationTest {
    @Test
    void migratesAnEmptyDatabaseAndCanRunAgain() throws Exception {
        String schema = "railway_qa_" + UUID.randomUUID().toString().replace("-", "");
        String url = System.getenv("RAILWAY_TEST_DB_URL");
        String user = System.getenv("RAILWAY_TEST_DB_USER");
        String password = System.getenv("RAILWAY_TEST_DB_PASSWORD");
        try (var connection = DriverManager.getConnection(url, user, password);
             var statement = connection.createStatement()) {
            try {
                var flyway = Flyway.configure().dataSource(url, user, password)
                        .schemas(schema).defaultSchema(schema).locations("classpath:db/migration").load();
                assertEquals(11, flyway.migrate().migrationsExecuted);
                assertEquals(0, flyway.migrate().migrationsExecuted);
                // Exercise Hibernate schema updates, MVC, security and administrator
                // bootstrap too: successful SQL migrations alone do not prove startup.
                try (var app = new SpringApplicationBuilder(MappingBackendApplication.class)
                        .profiles("railway").run(
                                "--spring.datasource.url=" + url + "?currentSchema=" + schema,
                                "--spring.datasource.username=" + user,
                                "--spring.datasource.password=" + password,
                                "--server.port=0", "--app.server.nio2=true",
                                "--JWT_SECRET=" + UUID.randomUUID() + UUID.randomUUID(),
                                "--FRONTEND_ORIGINS=http://localhost:8085",
                                "--BOOTSTRAP_ADMIN_PASSWORD=Disposable-test-password-only")) {
                    var admin = app.getBean(UserRepository.class).findByUsername("admin").orElseThrow();
                    assertEquals("ADMIN", admin.getRole());
                    assertTrue(admin.isMustChangePassword());
                }
                try (var result = statement.executeQuery("SELECT count(*) FROM " + schema +
                        ".location_code_registry WHERE id IN ('loc-receiving-stage', 'loc-damage')")) {
                    assertTrue(result.next());
                    assertEquals(2, result.getInt(1));
                }
                try (var result = statement.executeQuery("SELECT count(*) FROM " + schema + ".v_inventory_locations")) {
                    assertTrue(result.next());
                    assertTrue(result.getInt(1) >= 2);
                }
            } finally {
                statement.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
            }
        }
    }
}
