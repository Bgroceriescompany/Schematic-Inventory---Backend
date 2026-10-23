package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.JwtUtil;
import com.bgroceries.mapping.dto.ChangePasswordRequest;
import com.bgroceries.mapping.dto.LoginRequest;
import com.bgroceries.mapping.dto.LoginResponse;
import com.bgroceries.mapping.dto.UserDto;
import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
<<<<<<< HEAD
    private final AccountSessionService sessions;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AccountSessionService sessions) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.sessions = sessions;
=======

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        User user = userRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.isActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getFullName());
<<<<<<< HEAD
        sessions.create(token, user, jwtUtil);
        UserDto userDto = new UserDto(user);
=======
        UserDto userDto = new UserDto(user.getId(), user.getUsername(), user.getFullName(), user.getRole(), user.isActive(), user.isMustChangePassword());
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80

        return new LoginResponse(token, userDto);
    }

    public UserDto getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
<<<<<<< HEAD
        return new UserDto(user);
=======
        return new UserDto(user.getId(), user.getUsername(), user.getFullName(), user.getRole(), user.isActive(), user.isMustChangePassword());
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        if (request.getNewPassword() == null || request.getNewPassword().trim().length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters long");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        if (request.getCurrentPassword() != null && !request.getCurrentPassword().isEmpty()) {
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword().trim()));
        user.setMustChangePassword(false);
        userRepository.save(user);
    }
}
