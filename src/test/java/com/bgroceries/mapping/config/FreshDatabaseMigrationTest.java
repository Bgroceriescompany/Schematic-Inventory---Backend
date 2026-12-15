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
                assertEquals(13, flyway.migrate().migrationsExecuted);
                assertEquals(0, flyway.migrate().migrationsExecuted);
                // Exercise Hibernate schema updates, MVC, security and administrator
                // bootstrap too: successful SQL migrations alone do not prove startup.
                try (var app = new SpringApplicationBuilder(MappingBackendApplication.class)
                        .profiles("railway").run(
                                "--spring.datasource.url=" + url + "?currentSchema=" + schema,
                                "--spring.datasource.username=" + user,
                                "--spring.datasource.password=" + password,
                                "--server.port=0", "--app.server.nio2=true", "--telegram.enabled=false",
                                "--JWT_SECRET=" + UUID.randomUUID() + UUID.randomUUID(),
                                "--FRONTEND_ORIGINS=http://localhost:8085",
                                "--BOOTSTRAP_ADMIN_PASSWORD=Disposable-test-password-only")) {
                    var admin = app.getBean(UserRepository.class).findByUsername("admin").orElseThrow();
                    assertEquals("ADMIN", admin.getRole());
                    assertTrue(admin.isMustChangePassword());
                    assertEquals(5, admin.getSessionTimeoutMinutes());
                    verifyAccountSessions(app, statement, schema);
                    verifySafeImport(app);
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

    private void verifyAccountSessions(org.springframework.context.ConfigurableApplicationContext app,
            java.sql.Statement sql, String schema) throws Exception {
        var context = (org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext) app;
        String base = "http://localhost:" + context.getWebServer().getPort();
        var mapper = app.getBean(com.fasterxml.jackson.databind.ObjectMapper.class);
        var admin = app.getBean(UserRepository.class).findByUsername("admin").orElseThrow();
        for (int minutes : new int[]{1, 5, 10}) {
            var login = send(base, "/api/auth/login", "POST", null,
                    "{\"username\":\"admin\",\"password\":\"Disposable-test-password-only\"}");
            assertEquals(200, login.statusCode(), login.body());
            String token = mapper.readTree(login.body()).path("data").path("token").asText();
            assertFalse(token.isBlank());
            var update = send(base, "/api/users/" + admin.getId(), "PUT", token,
                    "{\"sessionTimeoutMinutes\":" + minutes + "}");
            assertEquals(200, update.statusCode(), update.body());
            assertEquals(minutes, mapper.readTree(update.body()).path("data").path("sessionTimeoutMinutes").asInt());
            var invalid = send(base, "/api/users/" + admin.getId(), "PUT", token,
                    "{\"sessionTimeoutMinutes\":2}");
            assertEquals(400, invalid.statusCode());

            sql.executeUpdate("UPDATE " + schema + ".auth_sessions SET last_activity = CURRENT_TIMESTAMP - INTERVAL '" + (minutes * 60 - 15) + " seconds'");
            java.sql.Timestamp before;
            try (var rs = sql.executeQuery("SELECT max(last_activity) FROM " + schema + ".auth_sessions")) { rs.next(); before = rs.getTimestamp(1); }
            assertEquals(200, send(base, "/api/auth/me", "GET", token, null).statusCode());
            try (var rs = sql.executeQuery("SELECT max(last_activity) FROM " + schema + ".auth_sessions")) { rs.next(); assertEquals(before, rs.getTimestamp(1), "Polling must not extend the deadline"); }
            assertEquals(200, send(base, "/api/auth/activity", "POST", token, null).statusCode());
            try (var rs = sql.executeQuery("SELECT max(last_activity) FROM " + schema + ".auth_sessions")) { rs.next(); assertTrue(rs.getTimestamp(1).after(before)); }

            sql.executeUpdate("UPDATE " + schema + ".auth_sessions SET last_activity = CURRENT_TIMESTAMP - INTERVAL '" + (minutes * 60 + 1) + " seconds'");
            assertEquals(401, send(base, "/api/auth/me", "GET", token, null).statusCode());
            assertEquals(401, send(base, "/api/auth/activity", "POST", token, null).statusCode());
        }
        var login = send(base, "/api/auth/login", "POST", null,
                "{\"username\":\"admin\",\"password\":\"Disposable-test-password-only\"}");
        String token = mapper.readTree(login.body()).path("data").path("token").asText();
        assertEquals(200, send(base, "/api/auth/logout", "POST", token, null).statusCode());
        assertEquals(401, send(base, "/api/auth/me", "GET", token, null).statusCode());
        assertEquals(401, send(base, "/api/products", "GET", null, null).statusCode());
    }

    private record TestResponse(int statusCode, String body) {}

    private void verifySafeImport(org.springframework.context.ConfigurableApplicationContext app) throws Exception {
        var context = (org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext) app;
        String base = "http://localhost:" + context.getWebServer().getPort();
        var mapper = app.getBean(com.fasterxml.jackson.databind.ObjectMapper.class);
        var login = send(base, "/api/auth/login", "POST", null,
                "{\"username\":\"admin\",\"password\":\"Disposable-test-password-only\"}");
        String token = mapper.readTree(login.body()).path("data").path("token").asText();
        var location = send(base, "/api/locations/main-store", "POST", token,
                "{\"area\":\"STORE\",\"code\":\"MAIN-STORE\",\"status\":\"ACTIVE\"}");
        assertEquals(200, location.statusCode(), location.body());
        String path = "/api/admin/products/safe-import/confirm";
        String rice = """
                {"product":{"code":"QA-RICE","name":"Rice","uom":"G","barCode":"000101"},"qty":1250,"reference":"QA-1"}
                """.trim();
        String tea = """
                {"product":{"code":"QA-TEA","name":"Tea","uom":"BOX","barCode":"000102"},"qty":3,"reference":"QA-2"}
                """.trim();
        var repo = app.getBean(com.bgroceries.mapping.repository.ProductRepository.class);
        // Force the second insert to fail after the first receipt has been posted in the transaction.
        assertTrue(send(base, path, "POST", token, "[" + rice + "," + tea.replace("QA-TEA","T".repeat(101)) + "]").statusCode() >= 400);
        assertFalse(repo.existsBySku("QA-RICE"));
        String batch = "[" + rice + "," + tea + "]";
        var saved = send(base, path, "POST", token, batch);
        assertEquals(200, saved.statusCode(), saved.body());
        assertEquals(2, mapper.readTree(saved.body()).path("data").asInt());
        assertEquals(400, send(base, path, "POST", token, batch).statusCode());
        var product = repo.findBySku("QA-RICE").orElseThrow();
        assertEquals("MAIN-STORE", product.getMainStoreLocationCode());
        assertEquals(1250, product.getStockQty());
    }

    private TestResponse send(String base,
            String path, String method, String token, String body) throws Exception {
        var connection = (java.net.HttpURLConnection) java.net.URI.create(base + path).toURL().openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(15000); connection.setReadTimeout(15000);
            connection.setRequestProperty("Content-Type", "application/json");
            if (token != null) connection.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                connection.setDoOutput(true);
                try (var stream = connection.getOutputStream()) { stream.write(body.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
            }
            int status = connection.getResponseCode();
            var stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            try (stream) {
                return new TestResponse(status, stream == null ? "" : new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } finally { connection.disconnect(); }
    }
}
