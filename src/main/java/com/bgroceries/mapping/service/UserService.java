package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.CreateUserRequest;
import com.bgroceries.mapping.dto.ResetPasswordRequest;
import com.bgroceries.mapping.dto.UpdateUserRequest;
import com.bgroceries.mapping.dto.UserDto;
import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public UserDto createUser(CreateUserRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.getPassword() == null || request.getPassword().trim().length() < 4) {
            throw new IllegalArgumentException("Initial password must be at least 4 characters");
        }
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }

        String username = request.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        String role = request.getRole() != null && !request.getRole().trim().isEmpty() 
                ? request.getRole().trim().toUpperCase() 
                : "SHELF_STAFF";

        // New accounts require password change on first login
        User user = new User(
                username,
                passwordEncoder.encode(request.getPassword().trim()),
                request.getFullName().trim(),
                role,
                true,
                true // mustChangePassword = true
        );

<<<<<<< HEAD
        if (request.getSessionTimeoutMinutes() != null) user.setSessionTimeoutMinutes(request.getSessionTimeoutMinutes());
=======
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto resetPassword(Long userId, ResetPasswordRequest request) {
        if (request.getNewPassword() == null || request.getNewPassword().trim().length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        user.setPassword(passwordEncoder.encode(request.getNewPassword().trim()));
        user.setMustChangePassword(true); // Must change upon next login
        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

<<<<<<< HEAD
        if (request.getSessionTimeoutMinutes() != null) user.setSessionTimeoutMinutes(request.getSessionTimeoutMinutes());

=======
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
        if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getRole() != null && !request.getRole().trim().isEmpty()) {
            user.setRole(request.getRole().trim().toUpperCase());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // Prevent deleting the main admin account
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new IllegalArgumentException("Cannot delete default admin account");
        }

        userRepository.delete(user);
    }

    private UserDto toDto(User user) {
<<<<<<< HEAD
        return new UserDto(user);
=======
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                user.isMustChangePassword()
        );
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
    }
}
