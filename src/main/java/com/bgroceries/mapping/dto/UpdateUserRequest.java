package com.bgroceries.mapping.dto;

public class UpdateUserRequest {
    private String fullName;
    private String role;
    private Boolean active;
    private Integer sessionTimeoutMinutes;

    public Integer getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
    public void setSessionTimeoutMinutes(Integer minutes) { this.sessionTimeoutMinutes = minutes; }

    public UpdateUserRequest() {}

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
