package com.lms.service;

import com.lms.dao.UserProfileDAO;
import com.lms.dao.UserProfileDAO.Avatar;
import com.lms.dao.UserProfileDAO.ProfileSummary;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/** Profile business operations; the servlet delegates persistence to this service. */
public class UserProfileService {

    public static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024;

    private final UserProfileDAO profileDAO;

    public UserProfileService() {
        this(new UserProfileDAO());
    }

    UserProfileService(UserProfileDAO profileDAO) {
        this.profileDAO = profileDAO;
    }

    public Optional<Profile> findProfile(long userId) throws SQLException {
        return profileDAO.findByUserId(userId).map(UserProfileService::toProfile);
    }

    public Optional<AvatarFile> findAvatar(long userId) throws SQLException {
        return profileDAO.findAvatar(userId).map(avatar ->
                new AvatarFile(avatar.data(), avatar.contentType()));
    }

    public boolean updateProfile(long userId, String fullName, String phone, String note,
            AvatarFile avatar) throws SQLException {
        String normalizedName = trim(fullName);
        String normalizedPhone = trim(phone);
        String normalizedNote = trim(note);

        validateProfile(normalizedName, normalizedPhone);
        AvatarFile validAvatar = validateAvatar(avatar);

        return profileDAO.updateProfile(
                userId,
                normalizedName,
                emptyToNull(normalizedPhone),
                emptyToNull(normalizedNote),
                validAvatar == null ? null : validAvatar.data(),
                validAvatar == null ? null : validAvatar.contentType());
    }

    private void validateProfile(String fullName, String phone) {
        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên.");
        }
        if (fullName.length() > 100) {
            throw new IllegalArgumentException("Họ và tên tối đa 100 ký tự.");
        }
        if (phone.length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }
        if (!phone.isBlank() && !phone.replaceAll("[\\s-]", "").matches("^0\\d{9,10}$")) {
            throw new IllegalArgumentException("Số điện thoại cần có 10 hoặc 11 chữ số và bắt đầu bằng 0.");
        }
    }

    private AvatarFile validateAvatar(AvatarFile avatar) {
        if (avatar == null || avatar.data() == null || avatar.data().length == 0) {
            return null;
        }
        byte[] data = avatar.data();
        if (data.length > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Ảnh đại diện không được vượt quá 2MB.");
        }

        String detectedType = detectImageType(data);
        if (detectedType == null) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPG, PNG, GIF hoặc WEBP.");
        }

        String declaredType = avatar.contentType();
        if (declaredType != null && !declaredType.isBlank()
                && !detectedType.equalsIgnoreCase(declaredType.split(";", 2)[0].trim())) {
            throw new IllegalArgumentException("Định dạng ảnh tải lên không hợp lệ.");
        }
        return new AvatarFile(data, detectedType);
    }

    private String detectImageType(byte[] data) {
        if (data.length >= 3
                && (data[0] & 0xff) == 0xff && (data[1] & 0xff) == 0xd8 && (data[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }
        if (data.length >= 8
                && (data[0] & 0xff) == 0x89 && data[1] == 0x50 && data[2] == 0x4e && data[3] == 0x47
                && data[4] == 0x0d && data[5] == 0x0a && data[6] == 0x1a && data[7] == 0x0a) {
            return "image/png";
        }
        if (startsWithAscii(data, "GIF87a") || startsWithAscii(data, "GIF89a")) {
            return "image/gif";
        }
        if (data.length >= 12 && startsWithAscii(data, "RIFF") && asciiAt(data, 8, "WEBP")) {
            return "image/webp";
        }
        return null;
    }

    private boolean startsWithAscii(byte[] data, String value) {
        return asciiAt(data, 0, value);
    }

    private boolean asciiAt(byte[] data, int offset, String value) {
        if (data.length < offset + value.length()) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            if (data[offset + index] != (byte) value.charAt(index)) {
                return false;
            }
        }
        return true;
    }

    private static Profile toProfile(ProfileSummary profile) {
        return new Profile(
                profile.fullName(), profile.email(), profile.createdAt(), profile.phone(), profile.note(),
                profile.status(), profile.hasAvatar(), profile.registeredCourseCount(),
                profile.completedCourseCount());
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public record Profile(String fullName, String email, Timestamp createdAt, String phone, String note,
            String status, boolean hasAvatar, int registeredCourseCount, int completedCourseCount) {

        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public Timestamp getCreatedAt() { return createdAt; }
        public String getPhone() { return phone; }
        public String getNote() { return note; }
        public String getStatus() { return status; }
        public boolean isHasAvatar() { return hasAvatar; }
        public int getRegisteredCourseCount() { return registeredCourseCount; }
        public int getCompletedCourseCount() { return completedCourseCount; }
    }

    public record AvatarFile(byte[] data, String contentType) {
    }
}
