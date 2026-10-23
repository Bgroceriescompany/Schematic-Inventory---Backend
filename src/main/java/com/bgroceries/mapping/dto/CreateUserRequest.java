package com.bgroceries.mapping.dto;

public class CreateUserRequest {
    private String username;
    private String password;
    private String fullName;
    private String role;
<<<<<<< HEAD
    private Integer sessionTimeoutMinutes;

    public Integer getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
    public void setSessionTimeoutMinutes(Integer minutes) { this.sessionTimeoutMinutes = minutes; }
=======
>>>>>>> a7db0fb8b726f5d16f28898da6946bb7e9d1ba80

    public CreateUserRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
