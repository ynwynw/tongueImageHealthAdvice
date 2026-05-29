package com.tonguehealth.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonAlias;


public class AdminUserUpdateRequest {

    @JsonAlias("is_active")
    private Boolean isActive;

    private String role;

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
