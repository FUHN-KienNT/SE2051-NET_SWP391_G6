package com.lms.model;

public class User {

    private Long userId;
    private Long roleId;
    private String fullName;
    private String email;
    private String status;
    private String password;
    private String phone;
    private String address;
    private String note;
    private boolean hasAvatar;
    private String googleSub;
    private boolean googlePasswordEmailSent;
    /** Tên role lấy từ bảng setting (nếu có JOIN). */
    private String settingRoleName;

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
        return settingRoleName != null ? settingRoleName : getRole();
    }

    public void setRoleName(String roleName) {
        this.settingRoleName = roleName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isHasAvatar() {
        return hasAvatar;
    }

    public void setHasAvatar(boolean hasAvatar) {
        this.hasAvatar = hasAvatar;
    }

    public String getGoogleSub() {
        return googleSub;
    }

    public void setGoogleSub(String googleSub) {
        this.googleSub = googleSub;
    }

    public boolean isGooglePasswordEmailSent() {
        return googlePasswordEmailSent;
    }

    public void setGooglePasswordEmailSent(boolean googlePasswordEmailSent) {
        this.googlePasswordEmailSent = googlePasswordEmailSent;
    }
}
