package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.LoginRequest;
import com.bgroceries.mapping.dto.LoginResponse;
import com.bgroceries.mapping.dto.UserDto;
import com.bgroceries.mapping.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Authentication failed: " + e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal Object principal) {
        if (principal instanceof com.bgroceries.mapping.entity.User user) {
            return ResponseEntity.ok(ApiResponse.ok(new UserDto(user.getId(), user.getUsername(), user.getFullName(), user.getRole(), user.isActive(), user.isMustChangePassword())));
        }
        return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody com.bgroceries.mapping.dto.ChangePasswordRequest request,
            @AuthenticationPrincipal Object principal) {
        try {
            String username = null;
            if (principal instanceof com.bgroceries.mapping.entity.User user) {
                username = user.getUsername();
            } else if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
                username = request.getUsername().trim();
            }

            if (username == null) {
                return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized or username required"));
            }

            authService.changePassword(username, request);
            return ResponseEntity.ok(ApiResponse.ok("Password updated successfully", "OK"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to change password: " + e.getMessage()));
        }
    }
}
