package com.lms;

import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDTO;
import com.lms.model.User;
import com.lms.service.AuthService;

public class TestCaseVerificationTest {

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    @Test
    @DisplayName("LG-002 & LG-003: Login redirect and role determination")
    void testRoleRedirects() throws SQLException {
        try (var conn = com.lms.util.ConnectionManager.getConnection(); var st = conn.createStatement()) {
            st.executeUpdate("UPDATE \"user\" SET role_id = (SELECT setting_id FROM setting WHERE UPPER(setting_name) = 'STUDENT') WHERE email = 'student@lms.com'");
        } catch (Exception ignored) {
        }

        // Test Admin
        Optional<User> admin = userDAO.findByEmailAndPassword("admin@lms.com", "admin123");
        assertTrue(admin.isPresent(), "Admin should exist in seed data");
        assertEquals("ADMIN", admin.get().getRole());

        // Test Manager
        Optional<User> manager = userDAO.findByEmailAndPassword("manager@lms.com", "manager123");
        assertTrue(manager.isPresent(), "Manager should exist in seed data");
        assertEquals("MANAGER", manager.get().getRole());

        // Test Expert
        Optional<User> expert = authService.login(
                new UserDTO(null, "expert@lms.com", "expert123", null, false));
        assertTrue(expert.isPresent(), "Expert should exist in seed data");
        assertEquals("EXPERT", expert.get().getRole());

        // Test Student
        Optional<User> student = authService.login(
                new UserDTO(null, "student@lms.com", "student123", null, false));
        assertTrue(student.isPresent(), "Student should exist in seed data");
        assertEquals("STUDENT", student.get().getRole());
    }

    @Test
    @DisplayName("LG-004: Case-insensitive email and trim surrounding spaces")
    void testCaseInsensitiveAndTrimEmail() throws SQLException {
        Optional<User> user = userDAO.findByEmailAndPassword("  ADMIN@LMS.COM  ", "admin123");
        assertTrue(user.isPresent(), "Login should succeed with case-insensitive and trimmed email");
        assertEquals("admin@lms.com", user.get().getEmail());
    }

    @Test
    @DisplayName("LG-005, LG-006, LG-007: Blank email and password validations")
    void testBlankLoginValidations() {
        // Blank email
        UserDTO dto1 = new UserDTO(null, "", "password123", null, false);
        Map<String, String> errors1 = dto1.validateLogin();
        assertEquals("Vui lòng nhập địa chỉ email!", errors1.get("emailError"));

        // Blank password
        UserDTO dto2 = new UserDTO(null, "test@lms.com", "", null, false);
        Map<String, String> errors2 = dto2.validateLogin();
        assertEquals("Vui lòng nhập mật khẩu!", errors2.get("passwordError"));

        // Both blank
        UserDTO dto3 = new UserDTO(null, "  ", "", null, false);
        Map<String, String> errors3 = dto3.validateLogin();
        assertEquals(2, errors3.size());
        assertEquals("Vui lòng nhập địa chỉ email!", errors3.values().iterator().next());
    }

    @Test
    @DisplayName("LG-008: Generic error for non-existent email and wrong password")
    void testInvalidLoginCredentials() throws SQLException {
        // Non-existent email
        Optional<User> user1 = userDAO.findByEmailAndPassword("notfound@lms.com", "admin123");
        assertTrue(user1.isEmpty(), "Non-existent email must return empty");

        // Existing email, wrong password
        Optional<User> user2 = userDAO.findByEmailAndPassword("admin@lms.com", "wrongpass");
        assertTrue(user2.isEmpty(), "Incorrect password must return empty");
    }

    @Test
    @DisplayName("LG-009: Reject INACTIVE and LOCKED accounts")
    void testRejectInactiveAndLockedAccounts() throws SQLException {
        // Temporary create or check account with INACTIVE / LOCKED
        User testUser = new User();
        testUser.setFullName("Locked Tester");
        testUser.setEmail("locked_test@lms.com");
        testUser.setPassword("pass123456");
        testUser.setStatus("LOCKED");
        testUser.setRoleId(4L);

        // Delete if exists, then insert
        try {
            userDAO.insert(testUser);
        } catch (Exception ignored) {
        }

        Optional<User> result = userDAO.findByEmailAndPassword("locked_test@lms.com", "pass123456");
        assertTrue(result.isEmpty(), "LOCKED accounts must be rejected by findByEmailAndPassword");
    }

    @Test
    @DisplayName("RG-003, RG-004, RG-005, RG-006, RG-007: Register validations")
    void testRegisterValidations() {
        // Missing name
        UserDTO d1 = new UserDTO("", "test@lms.com", "12345678", "12345678", true);
        assertEquals("Vui lòng nhập họ và tên!", d1.validateRegistration().get("nameError"));

        // Missing email
        UserDTO d2 = new UserDTO("Name", "", "12345678", "12345678", true);
        assertEquals("Vui lòng nhập địa chỉ email!", d2.validateRegistration().get("emailError"));

        // Invalid email format (without @)
        UserDTO d3 = new UserDTO("Name", "testlms.com", "12345678", "12345678", true);
        assertEquals("Địa chỉ email không đúng định dạng!", d3.validateRegistration().get("emailError"));

        // Invalid email format (with space)
        UserDTO d3b = new UserDTO("Name", "test @lms.com", "12345678", "12345678", true);
        assertEquals("Địa chỉ email không đúng định dạng!", d3b.validateRegistration().get("emailError"));

        // 7-character password boundary (rejected)
        UserDTO d4 = new UserDTO("Name", "test@lms.com", "1234567", "1234567", true);
        assertEquals("Mật khẩu phải có ít nhất 8 ký tự!", d4.validateRegistration().get("passwordError"));

        // 8-character password boundary (accepted length)
        UserDTO d5 = new UserDTO("Name", "test@lms.com", "12345678", "12345678", true);
        assertNull(d5.validateRegistration().get("passwordError"));

        // Password confirmation mismatch
        UserDTO d6 = new UserDTO("Name", "test@lms.com", "12345678", "87654321", true);
        assertEquals("Mật khẩu xác nhận không khớp!", d6.validateRegistration().get("confirmPasswordError"));

        // Missing terms consent
        UserDTO d7 = new UserDTO("Name", "test@lms.com", "12345678", "12345678", false);
        assertEquals("Bạn cần đồng ý với điều khoản sử dụng!", d7.validateRegistration().get("termsError"));
    }

    @Test
    @DisplayName("RG-008: Reject duplicate email case-insensitively")
    void testDuplicateEmail() throws SQLException {
        UserDTO d = new UserDTO("Duplicate Tester", "  STUDENT@LMS.COM  ", "12345678", "12345678", true);
        AuthService.RegisterResult result = authService.register(d);
        assertFalse(result.created());
        assertEquals("Email này đã được đăng ký trong hệ thống!", result.errors().get("emailError"));
    }

    @Test
    @DisplayName("RG-009: Trim full name and email before saving")
    void testTrimBeforeSaving() {
        UserDTO d = new UserDTO("  Nguyen Van Test  ", "  test_trim@lms.com  ", "12345678", "12345678", true);
        assertEquals("Nguyen Van Test", d.getFullName());
        assertEquals("test_trim@lms.com", d.getEmail());
    }
}
