package com.lms.dto;

import com.lms.model.User;

import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object (DTO) cho luồng Đăng ký tài khoản.
 * Gom các dữ liệu từ Form (register.jsp) gửi lên trước khi chuyển giao xử lý.
 */
public class RegisterDTO {

    private String fullName;
    private String email;
    private String password;
    private String confirmPassword;
    private boolean agreeTerms;

    public RegisterDTO() {
    }

    public RegisterDTO(String fullName, String email, String password, String confirmPassword, boolean agreeTerms) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.agreeTerms = agreeTerms;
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

    public boolean isAgreeTerms() {
        return agreeTerms;
    }

    public void setAgreeTerms(boolean agreeTerms) {
        this.agreeTerms = agreeTerms;
    }

    /**
     * Kiểm tra tính hợp lệ của dữ liệu đầu vào.
     * @return Map chứa danh sách các lỗi tương ứng với từng field (nếu có).
     */
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        if (fullName == null || fullName.trim().isEmpty()) {
            errors.put("nameError", "Vui lòng nhập họ và tên!");
        }

        if (email == null || email.trim().isEmpty()) {
            errors.put("emailError", "Vui lòng nhập địa chỉ email!");
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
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

    /**
     * Chuyển đổi từ DTO sang Model User (Entity) để sẵn sàng lưu vào Database.
     * Mặc định roleId = 4 (STUDENT) và status = ACTIVE.
     */
    public User toEntity() {
        User user = new User();
        user.setFullName(this.fullName != null ? this.fullName.trim() : null);
        user.setEmail(this.email != null ? this.email.trim() : null);
        user.setPassword(this.password);
        user.setRoleId(4L); // Vai trò mặc định là Học viên (STUDENT)
        user.setStatus("ACTIVE");
        return user;
    }
}
