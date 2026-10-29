package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.TelegramProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TelegramNotificationServiceTest {
    private final RestTemplate client = mock(RestTemplate.class);
    private TelegramNotificationService service;
    private final TelegramProperties properties = new TelegramProperties(true, "secret-token", "-123", true, ZoneId.of("Asia/Bangkok"));

    @AfterEach void close() { if (service != null) service.close(); }

    @Test void disabledOrIncompleteConfigurationDoesNotSend() {
        service = new TelegramNotificationService(new TelegramProperties(true, "", "chat", true, properties.timezone()), client);
        service.activity("User", "Login", "", "", "");
        verifyNoInteractions(client);
        assertFalse(properties.toString().contains("secret-token"));
    }

    @Test void activitySwitchSuppressesNotifications() {
        service = new TelegramNotificationService(new TelegramProperties(true, "token", "chat", false, properties.timezone()), client);
        service.activity("User", "Login", "", "", "");
        verifyNoInteractions(client);
    }

    @Test void textUsesRequestedFormatAndOmitsMissingLocationAndPhoto() throws Exception {
        CountDownLatch sent = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            assertTrue(call.<String>getArgument(0).endsWith("/sendMessage"));
            Map<?, ?> body = call.getArgument(1);
            assertEquals("-123", body.get("chat_id"));
            String message = body.get("text").toString();
            assertTrue(message.contains("👤 Name = Operator\n🔐 Action = Login"));
            assertTrue(message.matches("(?s).*Date & Time = \\d{2}:\\d{2} (am|pm) \\d{2}/\\d{2}/\\d{4}.*"));
            assertFalse(message.contains("Location"));
            assertFalse(message.contains("HTTP"));
            assertFalse(body.containsKey("photo"));
            sent.countDown(); return Map.of("ok", true);
        });
        service = new TelegramNotificationService(properties, client);
        service.activity("Operator", "Login", "", "", "");
        assertTrue(sent.await(3, TimeUnit.SECONDS));
    }

    @Test void base64ProofIsUploadedAsMultipartWithCaption() throws Exception {
        CountDownLatch sent = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            assertTrue(call.<String>getArgument(0).endsWith("/sendPhoto"));
            HttpEntity<?> entity = call.getArgument(1);
            MultiValueMap<?, ?> parts = (MultiValueMap<?, ?>) entity.getBody();
            assertTrue(parts.toString().contains("Transfer products"));
            assertEquals(3, parts.size());
            sent.countDown(); return Map.of("ok", true);
        });
        service = new TelegramNotificationService(properties, client);
        service.activity("Operator", "Transfer products", "Warehouse → Stock room", "Quantity = 5", "data:image/png;base64,aW1hZ2U=");
        assertTrue(sent.await(3, TimeUnit.SECONDS));
        verify(client, times(1)).postForObject(anyString(), any(), eq(Map.class));
    }

    @Test void invalidOrRejectedPhotoFallsBackToText() throws Exception {
        CountDownLatch sent = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            if (call.<String>getArgument(0).endsWith("/sendPhoto")) throw new IllegalStateException("unavailable");
            sent.countDown(); return Map.of("ok", true);
        });
        service = new TelegramNotificationService(properties, client);
        service.activity("Operator", "Refill product", "Stock room → Main store", "", "https://example.com/proof.jpg");
        assertTrue(sent.await(3, TimeUnit.SECONDS));
        verify(client, times(2)).postForObject(anyString(), any(), eq(Map.class));
    }

    @Test void privateLocalImagePathIsNeverFetched() throws Exception {
        CountDownLatch sent = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            assertTrue(call.<String>getArgument(0).endsWith("/sendMessage"));
            sent.countDown(); return Map.of("ok", true);
        });
        service = new TelegramNotificationService(properties, client);
        service.activity("Operator", "Refill product", "", "", "file:///private.png");
        assertTrue(sent.await(3, TimeUnit.SECONDS));
    }

    @Test void transportFailureDoesNotEscapeToCaller() throws Exception {
        CountDownLatch attempted = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            attempted.countDown(); throw new IllegalStateException("transport unavailable");
        });
        service = new TelegramNotificationService(properties, client);
        assertDoesNotThrow(() -> service.activity("Operator", "Login", "", "", ""));
        assertTrue(attempted.await(3, TimeUnit.SECONDS));
    }

    @Test void telegramBackoffIsRetriedWithoutLosingTheActivity() throws Exception {
        var waits = new java.util.concurrent.CopyOnWriteArrayList<Long>();
        CountDownLatch accepted = new CountDownLatch(1);
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
            if (attempts.incrementAndGet() == 1) throw org.springframework.web.client.HttpClientErrorException.create(
                    org.springframework.http.HttpStatus.TOO_MANY_REQUESTS, "Rate limited", new org.springframework.http.HttpHeaders(),
                    "{\"parameters\":{\"retry_after\":2}}".getBytes(java.nio.charset.StandardCharsets.UTF_8), java.nio.charset.StandardCharsets.UTF_8);
            accepted.countDown(); return Map.of("ok", true);
        });
        service = new TelegramNotificationService(properties, client, waits::add);
        service.activity("TEST", "Create product", "", "", "");
        assertTrue(accepted.await(3, TimeUnit.SECONDS));
        assertEquals(2, attempts.get());
        assertEquals(2000L, waits.get(0));
    }

    @Test void groupTrafficIsPacedBelowTwentyMessagesPerMinute() throws Exception {
        CountDownLatch paced = new CountDownLatch(1);
        when(client.postForObject(anyString(), any(), eq(Map.class))).thenReturn(Map.of("ok", true));
        service = new TelegramNotificationService(properties, client, millis -> {
            assertTrue(millis >= 3000, "Group messages need at least three seconds between sends");
            paced.countDown();
        });
        service.activity("TEST", "Create product", "", "", "");
        assertTrue(paced.await(3, TimeUnit.SECONDS));
    }
}
