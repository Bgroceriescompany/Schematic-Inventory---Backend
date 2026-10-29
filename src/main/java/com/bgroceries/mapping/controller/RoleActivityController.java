package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.service.TelegramNotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Reports successful browser-managed role changes using the server-authenticated actor. */
@RestController
@RequestMapping("/api/activity/roles")
@PreAuthorize("hasAnyRole('ADMIN', 'IT_DEV', 'STORE_MANAGER')")
public class RoleActivityController {
    private final TelegramNotificationService telegram;
    public RoleActivityController(TelegramNotificationService telegram) { this.telegram = telegram; }
    public enum Action { CREATE, UPDATE, DELETE }
    public record RoleChange(@NotNull Action action, @NotBlank @Size(max=100) String roleId,
            @NotBlank @Size(max=100) String roleName, @Size(max=255) String description,
            @Size(max=1500) String changes) {}

    @PostMapping
    public ApiResponse<String> report(@Valid @RequestBody RoleChange change, @AuthenticationPrincipal User user) {
        String action = switch (change.action()) { case CREATE -> "Create role"; case UPDATE -> "Update role permissions"; case DELETE -> "Delete role"; };
        String details = "Role = " + safe(change.roleName()) + " (" + safe(change.roleId()) + ")";
        if (change.description() != null && !change.description().isBlank()) details += "\nDescription = " + safe(change.description());
        if (change.changes() != null && !change.changes().isBlank()) details += "\nChanged = " + safe(change.changes());
        telegram.activity(user.getFullName() + " (" + user.getUsername() + ")", action, "", details, "");
        return ApiResponse.ok("Role activity recorded", "OK");
    }
    private static String safe(String value) { return value.replaceAll("[\\p{Cntrl}]", " "); }
}
