package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.TelegramProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Explicit opt-in only: sends clearly marked test messages, without touching application data. */
@EnabledIfEnvironmentVariable(named = "TELEGRAM_LIVE_TEST", matches = "true")
class TelegramLiveDeliveryTest {
    @Test void realTextDelivery() throws Exception { deliver(""); }

    @Test void realPhotoDelivery() throws Exception {
        BufferedImage image = new BufferedImage(420, 160, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        graphics.setColor(new Color(30, 90, 100)); graphics.fillRect(0, 0, 420, 160);
        graphics.setColor(Color.WHITE); graphics.drawString("BGroceries - TEST proof picture", 70, 80); graphics.dispose();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(); ImageIO.write(image, "png", bytes);
        deliver("data:image/png;base64," + Base64.getEncoder().encodeToString(bytes.toByteArray()));
    }

    private void deliver(String photo) throws Exception {
        Properties local = new Properties();
        try (var reader = Files.newBufferedReader(Path.of(".env.telegram.properties"))) { local.load(reader); }
        TelegramProperties properties = new TelegramProperties(true, local.getProperty("telegram.bot-token"),
                local.getProperty("telegram.chat-id"), true, ZoneId.of("Asia/Bangkok"));
        assertTrue(properties.configured(), "Local Telegram settings are incomplete");
        RestTemplate real = new RestTemplateBuilder().setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(15)).build();
        RestTemplate client = mock(RestTemplate.class);
        CountDownLatch completed = new CountDownLatch(1);
        AtomicBoolean accepted = new AtomicBoolean();
        AtomicBoolean photoAccepted = new AtomicBoolean();
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            try {
                Map<?, ?> result = real.postForObject(call.<String>getArgument(0), call.getArgument(1), Map.class);
                accepted.set(result != null && Boolean.TRUE.equals(result.get("ok")));
                if (accepted.get() && call.<String>getArgument(0).endsWith("/sendPhoto")) photoAccepted.set(true);
                return result;
            } finally { completed.countDown(); }
        });
        TelegramNotificationService service = new TelegramNotificationService(properties, client);
        try {
            service.activity("TEST - BGroceries", photo.isBlank() ? "Login (delivery test)" : "Transfer products (delivery test)",
                    photo.isBlank() ? "" : "Warehouse (TEST-WH) → Stock room (TEST-SR)",
                    "TEST ONLY - no application records were changed.", photo);
            assertTrue(completed.await(25, TimeUnit.SECONDS), "Telegram test timed out");
            assertTrue(accepted.get(), "Telegram did not accept the test notification");
            if (!photo.isBlank()) assertTrue(photoAccepted.get(), "Telegram did not accept the proof picture");
        } finally { service.close(); }
    }
}
