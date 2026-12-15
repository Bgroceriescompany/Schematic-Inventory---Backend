package com.bgroceries.mapping.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.Profiles;

import static org.junit.jupiter.api.Assertions.*;

class UbuntuConfigurationTest {
    @Test
    void ubuntuLoadsTelegramFromContainerEnvironment() {
        new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withInitializer(context -> context.getEnvironment().getPropertySources().addFirst(
                        new org.springframework.core.env.SystemEnvironmentPropertySource("dockerTelegram", java.util.Map.of(
                                "TELEGRAM_ENABLED", "true", "TELEGRAM_BOT_TOKEN", "test-only-token",
                                "TELEGRAM_CHAT_ID", "-100123456789", "TELEGRAM_ACTIVITY_ENABLED", "true",
                                "TELEGRAM_TIMEZONE", "Asia/Bangkok"))))
                .withPropertyValues("spring.profiles.active=ubuntu")
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    var env = context.getEnvironment();
                    assertEquals("", env.getProperty("spring.config.import"));
                    assertEquals("true", env.getProperty("telegram.enabled"));
                    assertTrue("test-only-token".equals(env.getProperty("telegram.bot-token")), "Container token must take precedence");
                    assertEquals("-100123456789", env.getProperty("telegram.chat-id"));
                    assertEquals("true", env.getProperty("telegram.activity-enabled"));
                    assertEquals("Asia/Bangkok", env.getProperty("telegram.timezone"));
                });
    }

    @Test
    void ubuntuUsesOwnDatabaseAndSecureBootstrapWithoutCloudProfiles() {
        new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withPropertyValues("spring.profiles.active=ubuntu",
                        "DB_URL=jdbc:postgresql://127.0.0.1:5432/production",
                        "DB_USERNAME=production-user", "DB_PASSWORD=test-only",
                        "JWT_SECRET=test-only-signing-key-at-least-32-characters",
                        "FRONTEND_ORIGINS=https://store.example")
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    var env = context.getEnvironment();
                    assertEquals("127.0.0.1", env.getProperty("server.address"));
                    assertEquals("jdbc:postgresql://127.0.0.1:5432/production", env.getProperty("spring.datasource.url"));
                    assertEquals("production-user", env.getProperty("spring.datasource.username"));
                    assertEquals("test-only", env.getProperty("spring.datasource.password"));
                    assertEquals("true", env.getProperty("app.security.require-auth"));
                    assertEquals("https://store.example", env.getProperty("cors.allowed-origin-patterns"));
                    assertEquals("false", env.getProperty("spring.flyway.baseline-on-migrate"));
                    assertEquals("", env.getProperty("spring.config.import"));
                    assertFalse(env.acceptsProfiles(Profiles.of("railway", "neon")));
                    var demoProfile = DataInitializer.class.getAnnotation(org.springframework.context.annotation.Profile.class);
                    assertFalse(env.acceptsProfiles(Profiles.of(demoProfile.value())));
                    var adminProfile = ProductionAdminInitializer.class.getAnnotation(org.springframework.context.annotation.Profile.class);
                    assertTrue(env.acceptsProfiles(Profiles.of(adminProfile.value())));
                });
    }
}
