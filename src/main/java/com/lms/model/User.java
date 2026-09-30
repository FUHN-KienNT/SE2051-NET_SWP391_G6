package com.lms.model;

public class User {

    private Long userId;
    private Long roleId;
    private String fullName;
    private String email;
    private String status;
    private String password;

    public User() {
    }

    public User(Long userId, Long roleId, String fullName, String email, String status, String password) {
        this.userId = userId;
        this.roleId = roleId;
        this.fullName = fullName;
        this.email = email;
        this.status = status;
        this.password = password;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        if (roleId == null) {
            return "STUDENT";
        }
        return switch (roleId.intValue()) {
            case 1 -> "ADMIN";
            case 2 -> "MANAGER";
            case 3 -> "EXPERT";
            case 4 -> "STUDENT";
            default -> "STUDENT";
        };
    }

    public String getRoleName() {
        return getRole();
    }
}
