package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.service.TelegramNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleActivityAuthorizationTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean TelegramNotificationService telegram() { return mock(TelegramNotificationService.class); }
        @Bean RoleActivityController controller(TelegramNotificationService telegram) { return new RoleActivityController(telegram); }
    }
    @Test void onlyUserAdministratorsCanReportRoleChanges() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(RoleActivityController.class);
            var telegram = context.getBean(TelegramNotificationService.class);
            var user = new User("staff", "hash", "Staff", "SHELF_STAFF", true);
            var change = new RoleActivityController.RoleChange(RoleActivityController.Action.UPDATE, "ROLE1", "Stock staff", "", "Stock: READ → MODIFY");
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_SHELF_STAFF"))));
            assertThrows(AccessDeniedException.class, () -> controller.report(change, user));
            verifyNoInteractions(telegram);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertTrue(controller.report(change, user).isSuccess());
            verify(telegram).activity(eq("Staff (staff)"), eq("Update role permissions"), eq(""), contains("Stock: READ → MODIFY"), eq(""));
        } finally { SecurityContextHolder.clearContext(); }
    }
}
