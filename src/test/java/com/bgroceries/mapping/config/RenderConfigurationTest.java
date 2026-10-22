package com.bgroceries.mapping.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class RenderConfigurationTest {
    @Test
    void renderLoadsProductionSecurityThenNeonWithoutRailwayDatabaseVariables() {
        new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withPropertyValues("spring.profiles.active=render", "PORT=10000",
                        "NEON_PASSWORD=configuration-test-only",
                        "JWT_SECRET=configuration-test-signing-key-at-least-32-characters",
                        "FRONTEND_ORIGINS=https://store.example")
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    var env = context.getEnvironment();
                    assertTrue(Arrays.asList(env.getActiveProfiles()).containsAll(Arrays.asList("railway", "neon")));
                    assertEquals("10000", env.getProperty("server.port"));
                    assertEquals("0.0.0.0", env.getProperty("server.address"));
                    assertEquals("true", env.getProperty("app.security.require-auth"));
                    String applicationUrl = env.getProperty("spring.datasource.url");
                    String migrationUrl = env.getProperty("spring.flyway.url");
                    assertTrue(applicationUrl.startsWith("jdbc:postgresql://"));
                    assertTrue(applicationUrl.contains("-pooler."));
                    assertTrue(applicationUrl.contains("channelBinding=require"));
                    assertFalse(migrationUrl.contains("-pooler."));
                });
    }
}
