package com.lms.dto;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 */
public class UserDTO {

    private Long userId;
    private Long roleId;
    private String fullName;
    private String email;
    private String password;
    private String confirmPassword;
    private String status;
    private boolean agreeTerms;

    public UserDTO() {
    }

    public UserDTO(String fullName, String email, String password,
                   String confirmPassword, boolean agreeTerms) {
        this.fullName = normalize(fullName);
        this.email = normalize(email);
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.agreeTerms = agreeTerms;
    }

    public Map<String, String> validateLogin() {
        Map<String, String> errors = new LinkedHashMap<>();

        if (email == null || email.isBlank()) {
            errors.put("emailError", "Vui lòng nhập địa chỉ email!");
        }
        if (password == null || password.isEmpty()) {
            errors.put("passwordError", "Vui lòng nhập mật khẩu!");
        }

        return errors;
    }

    public Map<String, String> validateRegistration() {
        Map<String, String> errors = new LinkedHashMap<>();

        if (fullName == null || fullName.isBlank()) {
            errors.put("nameError", "Vui lòng nhập họ và tên!");
        }
        if (email == null || email.isBlank()) {
            errors.put("emailError", "Vui lòng nhập địa chỉ email!");
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@[^\\s@]+\\.[^\\s@]+$")) {
            errors.put("emailError", "Địa chỉ email không đúng định dạng!");
        }
        if (password == null || password.length() < 8) {
            errors.put("passwordError", "Mật khẩu phải có ít nhất 8 ký tự!");
        }
        if (confirmPassword == null || !confirmPassword.equals(password)) {
            errors.put("confirmPasswordError", "Mật khẩu xác nhận không khớp!");
        }
        if (!agreeTerms) {
            errors.put("termsError", "Bạn cần đồng ý với điều khoản sử dụng!");
        }

        return errors;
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
        this.fullName = normalize(fullName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalize(email);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAgreeTerms() {
        return agreeTerms;
    }

    public void setAgreeTerms(boolean agreeTerms) {
        this.agreeTerms = agreeTerms;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
