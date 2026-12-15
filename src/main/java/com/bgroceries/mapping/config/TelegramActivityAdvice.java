package com.bgroceries.mapping.config;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.LoginResponse;
import com.bgroceries.mapping.dto.ProductDeletionResult;
import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.UserRepository;
import com.bgroceries.mapping.service.TelegramNotificationService;
import com.bgroceries.mapping.service.StockMovementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Type;
import java.util.*;

/** Observes successful business responses, never raw HTTP traffic or credentials. */
@RestControllerAdvice(basePackages = "com.bgroceries.mapping.controller")
public class TelegramActivityAdvice extends RequestBodyAdviceAdapter implements ResponseBodyAdvice<Object> {
    private static final Logger log = LoggerFactory.getLogger(TelegramActivityAdvice.class);
    private static final String INPUT = TelegramActivityAdvice.class.getName() + ".input";
    private static final String PREVIOUS = TelegramActivityAdvice.class.getName() + ".previous";
    private static final Set<String> LOCATION_CONTROLLERS = Set.of("LocationCodeController", "MainStoreLocationController",
            "StockRoomLocationController", "WarehouseLocationController");
    private static final Set<String> LINK_FIELDS = Set.of("linkedStockRoom", "linkedStoreLocation", "linkedStoreLocations",
            "linkedWarehouse", "linkedWarehouseLocations", "mainStoreLocationCode", "stockRoomLocationCode");
    private static final List<String> FIELDS = List.of("id", "code", "fullCode", "name", "nameEn",
            "productName", "productNameEn", "productSku", "sku", "productId", "quantity", "qty", "confirmedQty",
            "fromLocationCode", "toLocationCode", "fromLocationId", "toLocationId", "sourceLocationCode",
            "shelfLocationCode", "sourceLocation", "targetDestination", "locationCode", "mainStoreLocationCode",
            "stockRoomLocationCode", "area", "type", "actionType", "refDoc", "photoProofUrl", "photoProof",
            "fromLocation.code", "toLocation.code", "product.nameEn", "product.sku", "description", "nameKh",
            "linkedStockRoom", "linkedStoreLocation", "linkedStoreLocations", "linkedWarehouse", "linkedWarehouseLocations",
            "status", "active", "image", "imageUrl", "username", "fullName", "role", "sessionTimeoutMinutes",
            "fromLocationArea", "toLocationArea", "warehouseLocationCode", "locationId");
    private final TelegramNotificationService telegram;
    private final LocationCodeRepository locations;
    private final UserRepository users;
    private final StockMovementService stock;

    public TelegramActivityAdvice(TelegramNotificationService telegram, LocationCodeRepository locations, UserRepository users, StockMovementService stock) {
        this.telegram = telegram;
        this.locations = locations;
        this.users = users;
        this.stock = stock;
    }

    @Override public boolean supports(MethodParameter parameter, Type type,
            Class<? extends HttpMessageConverter<?>> converter) { return true; }

    @Override public Object afterBodyRead(Object body, HttpInputMessage input, MethodParameter parameter,
            Type type, Class<? extends HttpMessageConverter<?>> converter) {
        // Copy only allowed business fields, never passwords, JWTs, notes or headers.
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            attributes.getRequest().setAttribute(INPUT, snapshot(body));
            if (parameter.getContainingClass().getSimpleName().equals("UserController")) {
                Object vars = attributes.getRequest().getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
                if (vars instanceof Map<?, ?> paths && paths.get("id") != null) {
                    try {
                        users.findById(Long.valueOf(paths.get("id").toString())).ifPresent(previous ->
                                attributes.getRequest().setAttribute(PREVIOUS, snapshot(previous)));
                    } catch (Exception error) { log.warn("Unable to inspect previous user settings ({})", error.getClass().getSimpleName()); }
                }
            }
            if (LOCATION_CONTROLLERS.contains(parameter.getContainingClass().getSimpleName())
                    && Set.of("PUT", "PATCH").contains(attributes.getRequest().getMethod())) {
                Object vars = attributes.getRequest().getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
                if (vars instanceof Map<?, ?> paths && paths.get("id") != null) {
                    try {
                        locations.findById(paths.get("id").toString()).ifPresent(previous ->
                                attributes.getRequest().setAttribute(PREVIOUS, snapshot(previous)));
                    } catch (Exception error) {
                        log.warn("Unable to inspect previous location connections ({})", error.getClass().getSimpleName());
                    }
                }
            }
        }
        return body;
    }

    @Override public boolean supports(MethodParameter parameter, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    @Override public Object beforeBodyWrite(Object body, MethodParameter parameter, MediaType mediaType,
            Class<? extends HttpMessageConverter<?>> converter, ServerHttpRequest request, ServerHttpResponse response) {
        try {
            if (!(request instanceof ServletServerHttpRequest servletRequest)
                    || !(response instanceof ServletServerHttpResponse servletResponse)
                    || !(body instanceof ApiResponse<?> api) || !api.isSuccess()
                    || servletResponse.getServletResponse().getStatus() >= 300) return body;
            String method = servletRequest.getServletRequest().getMethod();
            if (!Set.of("POST", "PUT", "PATCH", "DELETE").contains(method)) return body;
            String handler = parameter.getMethod().getName();
            if (Set.of("activity", "dryRun").contains(handler)) return body;

            Object principal = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                    .map(auth -> auth.getPrincipal()).orElse(null);
            String name = principal instanceof User user ? displayName(user.getFullName(), user.getUsername()) : "Unknown user";
            if (api.getData() instanceof LoginResponse login && login.getUser() != null) {
                name = displayName(login.getUser().getFullName(), login.getUser().getUsername());
            }

            if (api.getData() instanceof ProductDeletionResult result) {
                telegram.productDeletionSummary(name, result);
                return body;
            }
            Map<String, String> data = new LinkedHashMap<>();
            Object captured = servletRequest.getServletRequest().getAttribute(INPUT);
            if (captured instanceof Map<?, ?> input) input.forEach((key, value) -> data.put(key.toString(), value.toString()));
            data.putAll(snapshot(api.getData()));
            String record = first(data, "productName", "productNameEn", "product.nameEn", "nameEn", "name", "productSku", "product.sku", "sku", "code", "fullCode", "productId", "id");
            if (record.isBlank()) {
                Object vars = servletRequest.getServletRequest().getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
                if (vars instanceof Map<?, ?> paths && paths.get("id") != null) record = paths.get("id").toString();
            }
            String details = record.isBlank() ? "" : "Item = " + record;
            if (api.getMessage() != null && api.getMessage().contains("automatically transferred to Receiving Stage")) details += "\n" + api.getMessage();
            String quantity = first(data, "qty", "quantity", "confirmedQty");
            if (!quantity.isBlank()) details += "\nQuantity = " + quantity;
            String count = data.getOrDefault("itemCount", "");
            if (!count.isBlank()) details += "\nItems = " + count;
            String reference = first(data, "refDoc");
            if (!reference.isBlank()) details += "\nReference = " + reference;
            if (Set.of("transferBatch", "deductBatch").contains(handler) && parameter.getContainingClass().getSimpleName().equals("StockController")
                    && api.getData() instanceof Collection<?> movements && !movements.isEmpty()) {
                details = transferDetails(movements, reference);
            }
            // Login/logout have no item or location. The actor always comes from server authentication.
            boolean authAction = handler.equals("login") || handler.equals("logout");
            String controller = parameter.getContainingClass().getSimpleName();
            if (controller.equals("RoleActivityController")) return body;
            String action = action(method, handler, controller, data);
            String activityLocation = location(data);
            String photo = first(data, "photoProofUrl", "photoProof");
            if (Set.of("ProductGroupController", "CategoryController", "BrandController").contains(controller)) {
                activityLocation = "";
                String kind = controller.equals("ProductGroupController") ? "Group" : controller.equals("CategoryController") ? "Category" : "Brand";
                details = kind + " = " + first(data, "code", "id");
                String description = first(data, "description");
                if (!description.isBlank()) details += "\nDescription = " + description;
            } else if (controller.equals("ProductController")) {
                photo = first(data, "imageUrl", "image");
                String status = first(data, "status", "active");
                details += "\nStatus = " + (status.equals("true") ? "ACTIVE" : status.equals("false") ? "INACTIVE" : status.isBlank() ? "Not specified" : status);
                Set<String> storage = new LinkedHashSet<>();
                try {
                    for (int page = 0; page < 1000 && !first(data, "id").isBlank(); page++) {
                        var balances = stock.getStockOnHand(data.get("id"), null, org.springframework.data.domain.PageRequest.of(page, 200));
                        if (balances == null) break;
                        balances.getContent().stream().filter(row -> row.getQty() != null && row.getQty() > 0)
                                .forEach(row -> storage.add(areaName("loc-staging-rcv".equals(row.getLocationId())
                                        || "RECEIVING-STAGE".equals(row.getLocationCode()) || "BG01-SR-RCV-A-B01-A".equals(row.getLocationCode())
                                        ? "RECEIVING" : row.getLocationArea())));
                        if (balances.isLast()) break;
                    }
                } catch (Exception error) {
                    storage.add("Unavailable (stock lookup failed)");
                }
                details += "\nStorage area = " + (storage.isEmpty() ? "No stock received yet" : String.join(", ", storage));
            } else if (controller.equals("UserController")) {
                activityLocation = "";
                details = "User = " + displayName(first(data, "fullName"), first(data, "username"));
                if (!first(data, "role").isBlank()) details += "\nRole = " + first(data, "role").replace('_', ' ');
                if (!first(data, "sessionTimeoutMinutes").isBlank()) details += "\nSession timeout = " + first(data, "sessionTimeoutMinutes") + " min";
                Object previous = servletRequest.getServletRequest().getAttribute(PREVIOUS);
                if (handler.equals("updateUser") && previous instanceof Map<?, ?> before) {
                    List<String> changes = new ArrayList<>();
                    for (String field : List.of("fullName", "role", "active", "sessionTimeoutMinutes")) {
                        String old = Objects.toString(before.get(field), "");
                        String updated = data.getOrDefault(field, "");
                        if (!old.equals(updated)) changes.add(userField(field) + ": " + old + " → " + updated);
                    }
                    if (!changes.isEmpty()) details += "\nChanged = " + String.join("; ", changes);
                }
            } else if (LOCATION_CONTROLLERS.contains(controller)) {
                Map<String, String> connections = connections(data);
                activityLocation = connections.isEmpty() ? label(first(data, "code", "fullCode", "locationCode"))
                        : String.join("; ", connections.values());
                Object previous = servletRequest.getServletRequest().getAttribute(PREVIOUS);
                if (previous instanceof Map<?, ?> previousMap) {
                    Map<String, String> before = new LinkedHashMap<>();
                    previousMap.forEach((key, value) -> before.put(key.toString(), value.toString()));
                    Map<String, String> oldConnections = connections(before);
                    Set<String> added = new LinkedHashSet<>(connections.keySet());
                    added.removeAll(oldConnections.keySet());
                    Set<String> removed = new LinkedHashSet<>(oldConnections.keySet());
                    removed.removeAll(connections.keySet());
                    if (!added.isEmpty() || !removed.isEmpty()) {
                        action = removed.isEmpty() ? "Connect locations" : added.isEmpty() ? "Disconnect locations" : "Update location connections";
                        details = "";
                        if (!added.isEmpty()) details = "Connected = " + added.stream().map(connections::get).collect(java.util.stream.Collectors.joining("; "));
                        if (!removed.isEmpty()) details += (details.isBlank() ? "" : "\n") + "Disconnected = "
                                + removed.stream().map(oldConnections::get).collect(java.util.stream.Collectors.joining("; "));
                        if (connections.isEmpty()) activityLocation = String.join("; ", oldConnections.values());
                    }
                }
            }
            telegram.activity(name, action,
                    authAction ? "" : activityLocation, authAction ? "" : details.strip(),
                    authAction ? "" : photo);
        } catch (Exception error) {
            // Notification formatting must never change an API result or disclose data.
            log.warn("Unable to prepare Telegram activity ({})", error.getClass().getSimpleName());
        }
        return body;
    }

    private static String displayName(String fullName, String username) {
        return fullName == null || fullName.isBlank() ? username : fullName + " (" + username + ")";
    }

    static Map<String, String> snapshot(Object body) {
        Map<String, String> result = new LinkedHashMap<>();
        if (body == null) return result;
        if (body instanceof Collection<?> items) {
            result.put("itemCount", String.valueOf(items.size()));
            // Keep the first line as context; find an optional shared proof on any line.
            if (!items.isEmpty()) result.putAll(snapshot(items.iterator().next()));
            for (Object item : items) {
                Map<String, String> row = snapshot(item);
                for (String key : List.of("photoProofUrl", "photoProof")) {
                    if (row.containsKey(key)) result.putIfAbsent(key, row.get(key));
                }
            }
            return result;
        }
        BeanWrapperImpl bean = body instanceof Map<?, ?> ? null : new BeanWrapperImpl(body);
        for (String field : FIELDS) {
            try {
                Object value = body instanceof Map<?, ?> map ? map.get(field)
                        : bean.isReadableProperty(field) ? bean.getPropertyValue(field) : null;
                if (LINK_FIELDS.contains(field) && value instanceof Collection<?> links) {
                    value = links.stream().filter(String.class::isInstance).map(String.class::cast).collect(java.util.stream.Collectors.joining(", "));
                }
                if ((value instanceof String || value instanceof Number || value instanceof Enum<?> || value instanceof Boolean)
                        && (!value.toString().isBlank() || LINK_FIELDS.contains(field))) {
                    String text = value.toString();
                    if (field.startsWith("photoProof") || field.equals("image") || field.equals("imageUrl")) {
                        if (text.length() <= 2_800_000) result.put(field, text);
                    } else {
                        int limit = LINK_FIELDS.contains(field) ? 10_000 : field.equals("description") ? 255 : 200;
                        result.put(field, text.replaceAll("[\\p{Cntrl}]", " ").substring(0, Math.min(limit, text.length())));
                    }
                }
            } catch (Exception ignored) { /* An unloaded optional relation is not required. */ }
        }
        return result;
    }

    private static String transferDetails(Collection<?> movements, String reference) {
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, Long> quantities = new LinkedHashMap<>();
        for (Object movement : movements) {
            Map<String, String> row = snapshot(movement);
            String name = first(row, "productName", "productNameEn", "product.nameEn", "productSku", "product.sku", "productId");
            String sku = first(row, "productSku", "product.sku");
            String key = first(row, "productId", "productSku", "product.sku");
            if (key.isBlank()) key = name;
            names.putIfAbsent(key, name + (sku.isBlank() || sku.equals(name) ? "" : " (" + sku + ")"));
            quantities.merge(key, Long.parseLong(first(row, "qty", "quantity")), Long::sum);
        }
        StringBuilder details = new StringBuilder("Items = ").append(names.size());
        int index = 1;
        for (var item : names.entrySet()) {
            details.append("\n").append(index++).append(". Item = ").append(item.getValue())
                    .append(" — Quantity = ").append(quantities.get(item.getKey()));
        }
        if (!reference.isBlank()) details.append("\nReference = ").append(reference);
        return details.toString();
    }

    private static String first(Map<String, String> data, String... fields) {
        for (String field : fields) if (data.containsKey(field) && !data.get(field).isBlank()) return data.get(field);
        return "";
    }

    private static String location(Map<String, String> data) {
        String from = first(data, "fromLocationCode", "fromLocation.code", "sourceLocationCode", "sourceLocation", "fromLocationId");
        String to = first(data, "toLocationCode", "toLocation.code", "shelfLocationCode", "targetDestination", "toLocationId");
        if (from.isBlank() && to.isBlank() && ("STORE".equals(data.get("area")) || data.containsKey("mainStoreLocationCode"))) {
            from = first(data, "stockRoomLocationCode");
            to = first(data, "mainStoreLocationCode", "locationCode");
        }
        if (!from.isBlank() && !to.isBlank()) return flowLabel(from, data.get("fromLocationArea")) + " → " + flowLabel(to, data.get("toLocationArea"));
        if (!to.isBlank()) return flowLabel(to, data.get("toLocationArea"));
        if (!from.isBlank()) return flowLabel(from, data.get("fromLocationArea"));
        return label(first(data, "locationCode"));
    }

    private static String userField(String field) {
        return switch (field) { case "fullName" -> "Full name"; case "sessionTimeoutMinutes" -> "Session timeout (min)";
            case "active" -> "Active"; default -> "Role"; };
    }

    private static String areaName(String area) {
        return switch (area == null ? "" : area) { case "WAREHOUSE" -> "Warehouse"; case "STOCK_ROOM" -> "Stock room";
            case "RECEIVING" -> "Receiving stage"; case "STORE" -> "Main store"; default -> "Unknown area"; };
    }

    private static String flowLabel(String code, String area) {
        return area == null || area.isBlank() ? label(code) : areaName(area) + " (" + code + ")";
    }

    private static Map<String, String> connections(Map<String, String> data) {
        String code = first(data, "code", "fullCode", "locationCode");
        String area = data.getOrDefault("area", "STORE");
        Map<String, String> targets = new LinkedHashMap<>();
        if (!area.equals("STOCK_ROOM")) addConnections(targets, code, area, "STOCK_ROOM", first(data, "linkedStockRoom", "stockRoomLocationCode"));
        if (area.equals("STOCK_ROOM")) {
            addConnections(targets, code, area, "WAREHOUSE", first(data, "linkedWarehouseLocations", "linkedWarehouse"));
            addConnections(targets, code, area, "STORE", first(data, "linkedStoreLocations", "linkedStoreLocation", "mainStoreLocationCode"));
        }
        return targets;
    }

    private static void addConnections(Map<String, String> targets, String source, String sourceArea, String targetArea, String codes) {
        if (source.isBlank()) return;
        for (String raw : codes.split(",")) {
            String target = raw.trim();
            if (!target.isBlank() && !target.equals(source)) {
                // Compare target identity, so renaming the source is not reported as unlinking everything.
                targets.put(targetArea + ":" + target, areaLabel(sourceArea, source) + " ↔ " + areaLabel(targetArea, target));
            }
        }
    }

    private static String areaLabel(String area, String code) {
        return switch (area) {
            case "WAREHOUSE" -> "Warehouse (" + code + ")";
            case "STOCK_ROOM" -> "Stock room (" + code + ")";
            default -> "Main store (" + code + ")";
        };
    }

    private static String label(String code) {
        String upper = code.toUpperCase(Locale.ROOT);
        if (upper.startsWith("WH-") || upper.equals("WAREHOUSE")) return "Warehouse (" + code + ")";
        if (upper.startsWith("SR-") || upper.matches("R\\d+-G.*") || upper.equals("STOCK_ROOM")) return "Stock room (" + code + ")";
        if (upper.equals("STORE")) return "Main store";
        return code;
    }

    private static String action(String method, String handler, String controller, Map<String, String> data) {
        return switch (handler) {
            case "login" -> "Login";
            case "logout" -> "Logout";
            case "transfer", "transferBatch" -> "Transfer products";
            case "createRefill" -> "Refill product";
            case "completeTask" -> "Complete refill";
            case "shipTransfer" -> "Ship transfer";
            case "receiveTransfer" -> "Receive transfer";
            case "importStock" -> "Upload product stock";
            case "confirmImport", "importState" -> "Upload / import locations";
            case "receive" -> "Receive stock";
            case "putAway", "confirmPutAway" -> "Put away stock";
            case "adjust" -> "Adjust stock";
            case "damage" -> "Record damaged stock";
            case "deduct", "deductBatch" -> "Deduct stock from location";
            case "createAuditPost" -> "Create audit post" + (data.containsKey("type") ? " (" + data.get("type") + ")" : "");
            default -> {
                String resource = controller.replace("Controller", "").replace("Integrated", "").replace("Admin", "")
                        .replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
                String verb = method.equals("DELETE") ? "Delete" : method.equals("PUT") || method.equals("PATCH") ? "Update" : "Create";
                if (handler.matches("^(create|add|save|update|delete).+")) {
                    String subject = handler.replaceFirst("^(create|add|save|update|delete)", "")
                            .replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
                    yield verb + " " + subject;
                }
                // Named workflows (post, approve, verify, reset, upload, etc.) carry their actual action.
                if (method.equals("POST") && !handler.matches("^(create|add|save).*")) {
                    String words = handler.replaceAll("([a-z])([A-Z])", "$1 $2");
                    yield Character.toUpperCase(words.charAt(0)) + words.substring(1);
                }
                yield verb + " " + resource;
            }
        };
    }
}
