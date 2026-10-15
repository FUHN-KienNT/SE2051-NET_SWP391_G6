package com.lms.service;

import com.lms.dao.UserDAO;
import com.lms.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdminProfileTest {

    private Map<Long, User> userStore;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userStore = new HashMap<>();

        User admin = new User();
        admin.setUserId(1L);
        admin.setEmail("admin@lms.com");
        admin.setFullName("System Admin");
        admin.setPhone("0987654321");
        admin.setAddress("Hà Nội");
        admin.setStatus("ACTIVE");
        admin.setRoleId(1L);
        admin.setRoleName("ADMIN");
        admin.setHasAvatar(false);
        userStore.put(1L, admin);

        UserDAO stubDAO = new UserDAO() {
            @Override
            public Optional<User> findById(Long userId) {
                return Optional.ofNullable(userStore.get(userId));
            }

            @Override
            public boolean updateProfile(long userId, String fullName, String phone, String address) {
                User u = userStore.get(userId);
                if (u == null) return false;
                u.setFullName(fullName);
                u.setPhone(phone);
                u.setAddress(address);
                return true;
            }

            @Override
            public boolean updateAvatar(long userId, byte[] avatar, String avatarType) {
                User u = userStore.get(userId);
                if (u == null) return false;
                u.setHasAvatar(avatar != null && avatar.length > 0);
                return true;
            }
        };

        userService = new UserService(stubDAO, new SmtpEmailSender());
    }

    @Test
    @DisplayName("Update admin profile successfully (full name, phone, address)")
    void testUpdateAdminProfileSuccess() throws Exception {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "Super Administrator", "0912345678", "Da Nang, Vietnam"
        );
        User updated = userService.updateAdminProfile(1L, form, null);

        assertNotNull(updated);
        assertEquals("Super Administrator", updated.getFullName());
        assertEquals("0912345678", updated.getPhone());
        assertEquals("Da Nang, Vietnam", updated.getAddress());
    }

    @Test
    @DisplayName("Update admin profile with avatar")
    void testUpdateAdminProfileWithAvatar() throws Exception {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "Super Administrator", "0912345678", "Hanoi"
        );
        byte[] dummyPng = new byte[]{1, 2, 3, 4};
        UserService.AvatarFile avatar = new UserService.AvatarFile(dummyPng, "image/png");

        User updated = userService.updateAdminProfile(1L, form, avatar);
        assertTrue(updated.isHasAvatar());
    }

    @Test
    @DisplayName("Update admin profile fails when full name is blank")
    void testUpdateAdminProfileBlankNameThrows() {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "   ", "0912345678", "Hanoi"
        );
        assertThrows(UserServiceException.class, () ->
                userService.updateAdminProfile(1L, form, null)
        );
    }

    @Test
    @DisplayName("Update admin profile fails when phone number has invalid characters")
    void testUpdateAdminProfileInvalidPhoneThrows() {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "Valid Admin", "invalid-phone-abc!@#", "Hanoi"
        );
        assertThrows(UserServiceException.class, () ->
                userService.updateAdminProfile(1L, form, null)
        );
    }

    @Test
    @DisplayName("Update admin profile fails when avatar is larger than 2MB")
    void testUpdateAdminProfileAvatarTooLargeThrows() {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "Valid Admin", "0912345678", "Hanoi"
        );
        byte[] largeData = new byte[(int) (UserService.MAX_AVATAR_BYTES + 10)];
        UserService.AvatarFile avatar = new UserService.AvatarFile(largeData, "image/jpeg");

        assertThrows(UserServiceException.class, () ->
                userService.updateAdminProfile(1L, form, avatar)
        );
    }

    @Test
    @DisplayName("Update admin profile fails when avatar is an invalid MIME type")
    void testUpdateAdminProfileInvalidMimeThrows() {
        UserService.AdminProfileForm form = new UserService.AdminProfileForm(
                "Valid Admin", "0912345678", "Hanoi"
        );
        byte[] smallData = new byte[]{1, 2, 3};
        UserService.AvatarFile avatar = new UserService.AvatarFile(smallData, "application/pdf");

        assertThrows(UserServiceException.class, () ->
                userService.updateAdminProfile(1L, form, avatar)
        );
    }
}
