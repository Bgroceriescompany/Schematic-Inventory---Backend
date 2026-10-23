package com.bgroceries.mapping.dto;

public class UserDto {
    private Long id;
    private String username;
    private String fullName;
    private String role;
    private boolean active = true;
    private boolean mustChangePassword;
<<<<<<< HEAD
    private int sessionTimeoutMinutes = 5;

    public UserDto(com.bgroceries.mapping.entity.User user) {
        this(user.getId(), user.getUsername(), user.getFullName(), user.getRole(), user.isActive(), user.isMustChangePassword());
        this.sessionTimeoutMinutes = user.getSessionTimeoutMinutes();
    }

    public int getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
    public void setSessionTimeoutMinutes(int minutes) { this.sessionTimeoutMinutes = minutes; }
=======
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80

    public UserDto() {}
    public UserDto(Long id, String username, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = true;
        this.mustChangePassword = false;
    }

    public UserDto(Long id, String username, String fullName, String role, boolean active, boolean mustChangePassword) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
}
