package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, length = 30)
    private String role; // STORE_MANAGER, SHELF_STAFF, STOCK_CONTROLLER

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "must_change_password", nullable = false, columnDefinition = "boolean default false")
    private boolean mustChangePassword = false;

<<<<<<< HEAD
    @Column(name = "session_timeout_minutes", nullable = false)
    private int sessionTimeoutMinutes = 5;

    public int getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
    public void setSessionTimeoutMinutes(int minutes) {
        if (minutes != 1 && minutes != 5 && minutes != 10) {
            throw new IllegalArgumentException("Session timeout must be 1, 5 or 10 minutes");
        }
        this.sessionTimeoutMinutes = minutes;
    }

=======
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80
    public User() {}

    public User(String username, String password, String fullName, String role, boolean active) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.mustChangePassword = false;
    }

    public User(String username, String password, String fullName, String role, boolean active, boolean mustChangePassword) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
}
