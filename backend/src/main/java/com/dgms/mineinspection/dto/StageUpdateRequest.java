package com.dgms.mineinspection.dto;

import jakarta.validation.constraints.NotBlank;

public class StageUpdateRequest {

    @NotBlank
    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
