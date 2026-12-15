package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.*;
import com.bgroceries.mapping.controller.RoleActivityController;
import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.MethodParameter;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.http.MediaType;
import org.springframework.http.server.*;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Opt-in delivery matrix: simulates responses, never calls database mutation handlers. */
@EnabledIfEnvironmentVariable(named = "TELEGRAM_ALL_ALERTS_LIVE_TEST", matches = "true")
class TelegramAllAlertsLiveTest {
    record Alert(String name, String action, String location, String details, String photo) {}

    @Test void everyMutationHandlerAndDeliveryFormat() throws Exception {
        var report = new ArrayList<String>();
        report.add("TEST ONLY: simulated successful responses; no application records changed.");
        var captured = mock(TelegramNotificationService.class);
        var advice = new TelegramActivityAdvice(captured, mock(LocationCodeRepository.class),
                mock(UserRepository.class), mock(StockMovementService.class));
        var actor = new User("telegram-qa", "unused", "TEST ONLY - all alerts", "ADMIN", true);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
        var alerts = new TreeMap<String, Alert>();
        int handlers = 0;
        try {
            var scanner = new ClassPathScanningCandidateComponentProvider(false);
            scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
            var classes = new TreeSet<String>();
            scanner.findCandidateComponents("com.bgroceries.mapping.controller").forEach(c -> classes.add(c.getBeanClassName()));
            for (String className : classes) {
                for (var method : Class.forName(className).getDeclaredMethods()) {
                    String verb = method.isAnnotationPresent(PostMapping.class) ? "POST"
                            : method.isAnnotationPresent(PutMapping.class) ? "PUT"
                            : method.isAnnotationPresent(PatchMapping.class) ? "PATCH"
                            : method.isAnnotationPresent(DeleteMapping.class) ? "DELETE" : "";
                    if (verb.isBlank()) continue;
                    var request = new MockHttpServletRequest(verb, "/test-only");
                    var response = new MockHttpServletResponse();
                    var parameter = new MethodParameter(method, -1);
                    var payload = new LinkedHashMap<String, Object>();
                    payload.put("id", "TEST-ONLY"); payload.put("code", "TEST-ONLY");
                    payload.put("nameEn", "TEST ONLY product"); payload.put("description", "TEST ONLY simulated alert");
                    payload.put("username", "test-only"); payload.put("fullName", "TEST ONLY user");
                    payload.put("role", "SHELF_STAFF"); payload.put("status", "ACTIVE");
                    payload.put("qty", 1); payload.put("refDoc", "TEST-ONLY-NO-RECORDS-CHANGED");
                    var input = new ServletServerHttpRequest(request);
                    var output = new ServletServerHttpResponse(response);
                    // Every handler must keep reads and failed operations quiet.
                    advice.beforeBodyWrite(ApiResponse.error("TEST failure"), parameter, MediaType.APPLICATION_JSON, null, input, output);
                    response.setStatus(500);
                    advice.beforeBodyWrite(ApiResponse.ok(payload), parameter, MediaType.APPLICATION_JSON, null, input, output);
                    response.setStatus(200); request.setMethod("GET");
                    advice.beforeBodyWrite(ApiResponse.ok(payload), parameter, MediaType.APPLICATION_JSON, null, input, output);
                    verifyNoInteractions(captured);
                    request.setMethod(verb);
                    advice.beforeBodyWrite(ApiResponse.ok(payload), parameter, MediaType.APPLICATION_JSON, null, input, output);
                    boolean quiet = Set.of("activity", "dryRun").contains(method.getName())
                            || method.getDeclaringClass().equals(RoleActivityController.class);
                    var calls = mockingDetails(captured).getInvocations();
                    assertEquals(quiet ? 0 : 1, calls.size(), className + "#" + method.getName());
                    for (var call : calls) {
                        var a = call.getArguments();
                        var alert = new Alert((String)a[0], (String)a[1], (String)a[2], (String)a[3], (String)a[4]);
                        alerts.putIfAbsent(alert.action(), alert);
                    }
                    report.add("HANDLER PASS\t" + method.getDeclaringClass().getSimpleName() + "#" + method.getName()
                            + "\t" + verb + "\t" + (quiet ? "quiet by design" : "alert prepared") + "; failed/read quiet");
                    handlers++;
                    clearInvocations(captured);
                }
            }
            var roles = new RoleActivityController(captured);
            for (var action : RoleActivityController.Action.values()) {
                roles.report(new RoleActivityController.RoleChange(action, "TEST-ONLY", "TEST ONLY role", "No permissions changed", "TEST ONLY"), actor);
            }
            for (var call : mockingDetails(captured).getInvocations()) {
                var a = call.getArguments();
                var alert = new Alert((String)a[0], (String)a[1], (String)a[2], (String)a[3], (String)a[4]);
                alerts.put(alert.action(), alert);
            }
            for (String action : List.of("Connect locations", "Disconnect locations", "Update location connections", "Create audit post (REFILL)")) {
                alerts.put(action, new Alert("TEST ONLY - all alerts", action, "TEST-WH ↔ TEST-SR", "TEST ONLY - no records changed", ""));
            }
            report.add("HANDLERS CHECKED\t" + handlers);
            report.add("DISTINCT LIVE ACTIONS\t" + alerts.size());
            System.out.println("ALL-ALERT MATRIX: " + handlers + " handlers checked; " + alerts.size() + " distinct live actions.");

            var local = new Properties();
            try (var reader = Files.newBufferedReader(Path.of(".env.telegram.properties"))) { local.load(reader); }
            var properties = new TelegramProperties(true, local.getProperty("telegram.bot-token"), local.getProperty("telegram.chat-id"), true, ZoneId.of("Asia/Bangkok"));
            assertTrue(properties.configured());
            var real = new RestTemplateBuilder().setConnectTimeout(Duration.ofSeconds(5)).setReadTimeout(Duration.ofSeconds(20)).build();
            var client = mock(RestTemplate.class);
            var results = new LinkedBlockingQueue<Boolean>();
            when(client.postForObject(anyString(), any(), eq(Map.class))).thenAnswer(call -> {
                try {
                    Map<?, ?> result = real.postForObject(call.<String>getArgument(0), call.getArgument(1), Map.class);
                    results.add(result != null && Boolean.TRUE.equals(result.get("ok")));
                    return result;
                } catch (Exception error) {
                    // Only print the class: exception messages may contain a token-bearing URL.
                    results.add(false);
                    throw error;
                }
            });
            var service = new TelegramNotificationService(properties, client);
            try {
                int number = 0;
                for (var alert : alerts.values()) {
                    service.activity(alert.name(), alert.action(), alert.location(),
                            "TEST ONLY - simulated action; no application records changed.\n" + alert.details(), alert.photo());
                    assertEquals(Boolean.TRUE, results.poll(60, TimeUnit.SECONDS), "Live delivery failed: " + alert.action());
                    report.add("LIVE PASS\t" + alert.action());
                    System.out.println("LIVE PASS " + (++number) + "/" + alerts.size() + ": " + alert.action());
                }
                for (int count : List.of(2, 180)) {
                    var deleted = new ArrayList<ProductDeletionResult.Item>();
                    for (int n = 0; n < count; n++) deleted.add(new ProductDeletionResult.Item("TEST-" + n, "TEST-SKU-" + n, "TEST ONLY product " + n, ""));
                    service.productDeletionSummary("TEST ONLY - simulated deletion; no records changed", new ProductDeletionResult(deleted,
                            List.of(new ProductDeletionResult.Item("TEST-FAILED", "TEST-FAILED", "TEST ONLY failed example", ""))));
                    assertEquals(Boolean.TRUE, results.poll(60, TimeUnit.SECONDS), "Bulk summary delivery failed: " + count);
                    report.add("LIVE PASS\tBulk deletion " + (count == 2 ? "text" : "document"));
                    System.out.println("LIVE PASS: bulk deletion " + (count == 2 ? "text" : "document"));
                }
                service.activity("TEST ONLY", "Transfer products", "TEST-WH → TEST-SR",
                        "TEST ONLY - long batch message; no records changed.\n" + "Item = TEST product — Quantity = 1\n".repeat(150) + "Reference = TEST-FINAL", "");
                // This deliberately spans two text messages.
                for (int n = 0; n < 2; n++) assertEquals(Boolean.TRUE, results.poll(60, TimeUnit.SECONDS), "Long message part " + n);
                report.add("LIVE PASS\tLong batch message (two parts)");
            } finally { service.close(); }
            report.add("RESULT\tPASS");
        } finally {
            SecurityContextHolder.clearContext();
            Files.write(Path.of("telegram-all-alerts-verification.tsv"), report);
        }
    }
}
