package com.dgms.mineinspection.dto;

public class UserInfoResponse {

    private String employeeId;
    private String fullName;
    private String role;          // display name, e.g. "Safety Officer"
    private String department;
    private String mine;
    private String email;
    private String status;

    public UserInfoResponse() {
    }

    public UserInfoResponse(String employeeId, String fullName, String role, String department, String mine, String email, String status) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.role = role;
        this.department = department;
        this.mine = mine;
        this.email = email;
        this.status = status;
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getMine() { return mine; }
    public void setMine(String mine) { this.mine = mine; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
