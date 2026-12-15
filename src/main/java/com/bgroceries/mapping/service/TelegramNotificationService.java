package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.TelegramProperties;
import com.bgroceries.mapping.dto.ProductDeletionResult;
import java.nio.charset.StandardCharsets;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientResponseException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
@EnableConfigurationProperties(TelegramProperties.class)
public class TelegramNotificationService {
    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationService.class);
    private final TelegramProperties properties;
    private final RestTemplate client;
    private final Sleeper pause;
    @FunctionalInterface interface Sleeper { void sleep(long milliseconds) throws InterruptedException; }
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100), task -> {
                Thread thread = new Thread(task, "telegram-notifications");
                thread.setDaemon(true);
                return thread;
            });

    @Autowired
    public TelegramNotificationService(TelegramProperties properties, RestTemplateBuilder builder) {
        this(properties, builder.setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(10)).build());
    }

    TelegramNotificationService(TelegramProperties properties, RestTemplate client) {
        this(properties, client, Thread::sleep);
    }

    TelegramNotificationService(TelegramProperties properties, RestTemplate client, Sleeper pause) {
        this.properties = properties;
        this.client = client;
        this.pause = pause;
        if (properties.enabled() && !properties.configured()) {
            log.warn("Telegram notifications are enabled but bot token or chat ID is missing; delivery disabled.");
        } else if (properties.configured() && properties.activityEnabled()) {
            log.info("Telegram activity notifications enabled; destination configured; timezone {}.", properties.timezone());
        } else {
            log.info("Telegram activity notifications disabled by configuration.");
        }
    }

    static java.util.List<String> activityParts(String message, int firstLimit) {
        var parts = new java.util.ArrayList<String>();
        int start = 0;
        while (start < message.length()) {
            int end = Math.min(message.length(), start + (parts.isEmpty() ? firstLimit : 4000));
            if (end < message.length()) {
                int newline = message.lastIndexOf('\n', end - 1);
                if (newline > start) end = newline + 1;
                else if (Character.isHighSurrogate(message.charAt(end - 1))) end--;
            }
            parts.add(message.substring(start, end));
            start = end;
        }
        return parts;
    }

    public void activity(String name, String action, String location, String details, String photo) {
        if (!properties.configured() || !properties.activityEnabled()) return;
        String time = ZonedDateTime.now(properties.timezone())
                .format(DateTimeFormatter.ofPattern("hh:mm a dd/MM/yyyy", Locale.ENGLISH)).replace("AM", "am").replace("PM", "pm");
        String message = "👤 Name = " + field(name) + "\n" + actionIcon(action) + " Action = " + field(action)
                + (location == null || location.isBlank() ? "" : "\n📍 Location = " + field(location))
                + "\n🕒 Date & Time = " + time
                + (details == null || details.isBlank() ? "" : "\n" + details
                        .replace("Item = ", "📦 Item = ").replace("Quantity = ", "🔢 Quantity = ")
                        .replace("Items = ", "📋 Items = ").replace("Reference = ", "🏷️ Reference = ")
                        .replace("Group = ", "📁 Group = ").replace("Description = ", "📝 Description = ")
                        .replace("Connected = ", "🔗 Connected = ").replace("Disconnected = ", "🔌 Disconnected = ")
                        .replace("Category = ", "🏷️ Category = ").replace("Brand = ", "🏷️ Brand = ")
                        .replace("User = ", "👤 User = ").replace("Role = ", "🛡️ Role = ")
                        .replace("Changed = ", "✏️ Changed = ").replace("Status = ", "📊 Status = ")
                        .replace("Storage area = ", "🏬 Storage area = "));
        int messageLimit = photo == null || photo.isBlank() ? 4000 : 1000;
        final java.util.List<String> parts = activityParts(message, messageLimit);
        final String picture = photo != null && photo.length() <= 2_800_000 ? photo : "";
        try {
            worker.execute(() -> {
                try {
                    boolean delivered = true;
                    for (int index = 0; index < parts.size(); index++) {
                        if (index > 0) pause.sleep(properties.chatId().startsWith("-") || properties.chatId().startsWith("@") ? 3100 : 1100);
                        String caption = parts.get(index);
                        boolean partDelivered = index == 0 && !picture.isBlank() && sendPhoto(caption, picture);
                        if (!partDelivered) partDelivered = sendText(caption);
                        delivered &= partDelivered;
                    }
                    if (delivered) log.info("Telegram activity accepted: {}", field(action));
                } catch (Exception error) {
                    log.warn("Telegram activity delivery failed ({})", error.getClass().getSimpleName());
                } finally {
                    try { pause.sleep(properties.chatId().startsWith("-") || properties.chatId().startsWith("@") ? 3100 : 1100); }
                    catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
                }
            });
        } catch (RejectedExecutionException rejected) {
            log.warn("Telegram activity dropped because the queue is full or shutting down.");
        }
    }

    public void productDeletionSummary(String name, ProductDeletionResult result) {
        if (!properties.configured() || !properties.activityEnabled()) return;
        String time = ZonedDateTime.now(properties.timezone()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String heading = "🗑️ Bulk product deletion\nUser = " + field(name) + "\nDate & Time = " + time
                + "\nDeleted product records = " + result.deleted().size() + "\nFailed = " + result.failed().size();
        StringBuilder report = new StringBuilder(heading);
        for (var item : result.deleted()) report.append("\n✓ ").append(reportField(item.name())).append(" [")
                .append(reportField(item.sku())).append("] — 1 product record");
        for (var item : result.failed()) report.append("\n✗ Not deleted: ").append(reportField(item.name())).append(" [")
                .append(reportField(item.sku())).append("]");
        String text = report.toString();
        try {
            worker.execute(() -> {
                try {
                    if (text.length() <= 4000) sendText(text);
                    else {
                        var parts = new LinkedMultiValueMap<String, Object>();
                        parts.add("chat_id", properties.chatId());
                        parts.add("caption", heading + "\nFull product list attached.");
                        parts.add("document", new ByteArrayResource(text.getBytes(StandardCharsets.UTF_8)) {
                            @Override public String getFilename() { return "product-deletion-summary.txt"; }
                        });
                        var headers = new HttpHeaders();
                        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                        postToTelegram("sendDocument", new HttpEntity<>(parts, headers));
                    }
                } catch (Exception error) { log.warn("Telegram deletion summary failed ({})", error.getClass().getSimpleName()); }
                finally {
                    try { pause.sleep(properties.chatId().startsWith("-") || properties.chatId().startsWith("@") ? 3100 : 1100); }
                    catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
                }
            });
        } catch (RejectedExecutionException error) { log.warn("Telegram deletion summary queue is unavailable."); }
    }

    private static String reportField(String value) { return value == null ? "" : value.replaceAll("[\\p{Cntrl}]", " "); }

    private static String field(String value) {
        if (value == null || value.isBlank()) return "Unknown";
        String safe = value.replaceAll("[\\p{Cntrl}]", " ");
        return safe.substring(0, Math.min(safe.length(), 250));
    }

    private static String actionIcon(String action) {
        String text = action == null ? "" : action.toLowerCase(Locale.ROOT);
        if (text.contains("logout")) return "🔓";
        if (text.contains("disconnect")) return "🔌";
        if (text.contains("connect")) return "🔗";
        if (text.contains("login")) return "🔐";
        if (text.contains("delete")) return "🗑️";
        if (text.contains("transfer")) return "🚚";
        if (text.contains("refill")) return "📦";
        if (text.contains("upload") || text.contains("import")) return "📤";
        if (text.contains("create")) return "➕";
        if (text.contains("update")) return "✏️";
        if (text.contains("post") || text.contains("publish")) return "📝";
        return "✅";
    }

    private boolean sendPhoto(String caption, String photo) {
        try {
            Object body;
            if (photo.matches("(?s)^data:image/(jpeg|png|webp);base64,.*")) {
                int comma = photo.indexOf(',');
                String mime = photo.substring(5, photo.indexOf(';'));
                byte[] bytes = Base64.getDecoder().decode(photo.substring(comma + 1));
                if (bytes.length == 0 || bytes.length > 2_000_000) return false;
                String extension = mime.substring("image/".length());
                ByteArrayResource image = new ByteArrayResource(bytes) {
                    @Override public String getFilename() { return "proof." + extension; }
                };
                HttpHeaders imageHeaders = new HttpHeaders();
                imageHeaders.setContentType(MediaType.parseMediaType(mime));
                LinkedMultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
                parts.add("chat_id", properties.chatId());
                parts.add("caption", caption);
                parts.add("photo", new HttpEntity<>(image, imageHeaders));
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                body = new HttpEntity<>(parts, headers);
            } else if (photo.startsWith("https://") && photo.length() <= 2048) {
                // Telegram fetches public URLs; the backend never follows user-provided URLs.
                body = Map.of("chat_id", properties.chatId(), "caption", caption, "photo", photo);
            } else return false;
            Map<?, ?> result = postToTelegram("sendPhoto", body);
            return result != null && Boolean.TRUE.equals(result.get("ok"));
        } catch (Exception error) {
            // Never log exception messages: they may contain tokens or response content.
            log.warn("Telegram proof photo failed ({}); sending activity as text.", error.getClass().getSimpleName());
            return false;
        }
    }

    private boolean sendText(String message) {
        Map<?, ?> result = postToTelegram("sendMessage",
                Map.of("chat_id", properties.chatId(), "text", message));
        if (result == null || !Boolean.TRUE.equals(result.get("ok"))) {
            log.warn("Telegram rejected an activity notification; check configuration and permissions.");
            return false;
        }
        return true;
    }

    // Telegram's group limit is 20 messages/minute. Honor server backoff too.
    private Map<?, ?> postToTelegram(String method, Object body) {
        for (int attempt = 0; ; attempt++) {
            try {
                return client.postForObject(endpoint(method), body, Map.class);
            } catch (RestClientResponseException error) {
                if (error.getStatusCode().value() != 429 || attempt >= 2) throw error;
                long retrySeconds = 5;
                try {
                    var response = new ObjectMapper().readTree(error.getResponseBodyAsString());
                    retrySeconds = Math.max(1, response.path("parameters").path("retry_after").asLong(5));
                } catch (Exception ignored) { /* Never print a response or token-bearing URL. */ }
                log.warn("Telegram rate limited delivery; waiting before retry.");
                try { pause.sleep(Math.min(300_000, retrySeconds * 1000)); }
                catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Telegram delivery interrupted");
                }
            }
        }
    }

    private String endpoint(String method) {
        return "https://api.telegram.org/bot" + properties.botToken() + "/" + method;
    }

    @PreDestroy public void close() { worker.shutdownNow(); }
}
