package com.lms.controller;

import com.lms.dao.UserProfileDAO;
import com.lms.dao.UserProfileDAO.Avatar;
import com.lms.dao.UserProfileDAO.ProfileSummary;
import com.lms.model.User;
import com.lms.service.UserService;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Displays and updates the signed-in user's profile. */
@WebServlet("/profile")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = UserService.MAX_AVATAR_BYTES,
        maxRequestSize = UserService.MAX_AVATAR_BYTES + 1024 * 1024
)
public class UserProfileServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(UserProfileServlet.class.getName());
    private static final String CSRF_SESSION_KEY = "profileCsrfToken";
    private static final String FLASH_SUCCESS_KEY = "profileSuccessMessage";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserProfileDAO profileDAO = new UserProfileDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response)) {
            return;
        }

        User currentUser = getCurrentUser(request);
        if ("avatar".equals(request.getParameter("action"))) {
            serveAvatar(currentUser.getUserId(), response);
            return;
        }

        Object successMessage = request.getSession().getAttribute(FLASH_SUCCESS_KEY);
        if (successMessage != null) {
            request.setAttribute("successMessage", successMessage);
            request.getSession().removeAttribute(FLASH_SUCCESS_KEY);
        }
        renderProfile(request, response, currentUser);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response)) {
            return;
        }
        request.setCharacterEncoding("UTF-8");

        User currentUser = getCurrentUser(request);
        String fullName;
        String phone;
        String address;
        try {
            fullName = trim(request.getParameter("fullName"));
            phone = trim(request.getParameter("phone"));
            address = trim(request.getParameter("address"));
            if (!hasValidCsrfToken(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("errorMessage", "Phiên lưu hồ sơ đã hết hạn. Vui lòng tải lại trang.");
                renderProfile(request, response, currentUser);
                return;
            }
        } catch (IllegalStateException exception) {
            request.getSession().setAttribute("profileErrorMessage", "Ảnh đại diện không được vượt quá 2MB.");
            redirect(request, response, "/profile");
            return;
        }

        String validationError = validateProfile(fullName, phone, address);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            setSubmittedValues(request, fullName, phone, address);
            renderProfile(request, response, currentUser);
            return;
        }

        try {
            AvatarUpload upload = readAvatar(request);
            if (!profileDAO.updateProfile(
                    currentUser.getUserId(),
                    fullName,
                    emptyToNull(phone),
                    emptyToNull(address),
                    upload == null ? null : upload.data(),
                    upload == null ? null : upload.contentType())) {
                request.setAttribute("errorMessage", "Không tìm thấy hồ sơ cần cập nhật.");
                setSubmittedValues(request, fullName, phone, address);
                renderProfile(request, response, currentUser);
                return;
            }

            currentUser.setFullName(fullName);
            currentUser.setPhone(emptyToNull(phone));
            currentUser.setAddress(emptyToNull(address));
            if (upload != null) {
                currentUser.setHasAvatar(true);
            }
            HttpSession session = request.getSession();
            session.setAttribute(AppConstants.AUTH_USER, currentUser);
            session.setAttribute("user", currentUser);
            session.setAttribute(FLASH_SUCCESS_KEY, "Đã lưu thay đổi hồ sơ.");
            redirect(request, response, "/profile");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("errorMessage", exception.getMessage());
            setSubmittedValues(request, fullName, phone, address);
            renderProfile(request, response, currentUser);
        } catch (IllegalStateException exception) {
            request.getSession().setAttribute("profileErrorMessage", "Ảnh đại diện không được vượt quá 2MB.");
            redirect(request, response, "/profile");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not update the user profile.", exception);
            request.setAttribute("errorMessage", "Không thể lưu hồ sơ lúc này. Vui lòng thử lại.");
            setSubmittedValues(request, fullName, phone, address);
            renderProfile(request, response, currentUser);
        }
    }

    private void renderProfile(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws ServletException, IOException {
        try {
            ProfileSummary profile = profileDAO.findByUserId(currentUser.getUserId())
                    .orElseThrow(() -> new ServletException("Không tìm thấy hồ sơ người dùng."));
            request.setAttribute("profile", profile);
            request.setAttribute("currentUser", currentUser);
            request.setAttribute("avatarCacheKey", System.currentTimeMillis());
            request.setAttribute("csrfToken", csrfToken(request));
            Object errorMessage = request.getSession().getAttribute("profileErrorMessage");
            if (errorMessage != null) {
                request.setAttribute("errorMessage", errorMessage);
                request.getSession().removeAttribute("profileErrorMessage");
            }
            render(request, response, "user/profile");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load the user profile.", exception);
            throw new ServletException("Không thể tải hồ sơ người dùng.", exception);
        }
    }

    private void serveAvatar(long userId, HttpServletResponse response) throws IOException {
        try {
            Optional<Avatar> avatar = profileDAO.findAvatar(userId);
            if (avatar.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(avatar.get().contentType());
            response.setHeader("Cache-Control", "private, max-age=300");
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setContentLength(avatar.get().data().length);
            response.getOutputStream().write(avatar.get().data());
        } catch (SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not load the profile avatar.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private AvatarUpload readAvatar(HttpServletRequest request) throws IOException, ServletException {
        Part part = request.getPart("avatar");
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > UserService.MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Ảnh đại diện không được vượt quá 2MB.");
        }

        byte[] data;
        try (InputStream input = part.getInputStream()) {
            data = input.readAllBytes();
        }
        String contentType = detectImageType(data);
        if (contentType == null) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPG, PNG, GIF hoặc WEBP.");
        }

        String declaredType = part.getContentType();
        if (declaredType != null && !declaredType.isBlank()
                && !contentType.equalsIgnoreCase(declaredType.split(";", 2)[0].trim())) {
            throw new IllegalArgumentException("Định dạng ảnh tải lên không hợp lệ.");
        }
        return new AvatarUpload(data, contentType);
    }

    private String validateProfile(String fullName, String phone, String address) {
        if (fullName.isBlank()) {
            return "Vui lòng nhập họ và tên.";
        }
        if (fullName.length() > 100) {
            return "Họ và tên tối đa 100 ký tự.";
        }
        if (phone.length() > 20) {
            return "Số điện thoại tối đa 20 ký tự.";
        }
        if (!phone.isBlank() && !phone.replaceAll("[\\s-]", "").matches("^0\\d{9,10}$")) {
            return "Số điện thoại cần có 10 hoặc 11 chữ số và bắt đầu bằng 0.";
        }
        if (address.length() > 255) {
            return "Địa chỉ tối đa 255 ký tự.";
        }
        return null;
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

    private String csrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute(CSRF_SESSION_KEY);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF_SESSION_KEY, token);
        }
        return token;
    }

    private boolean hasValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(CSRF_SESSION_KEY);
        String supplied = request.getParameter("csrfToken");
        if (expected == null || supplied == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }

    private void setSubmittedValues(HttpServletRequest request, String fullName, String phone, String address) {
        request.setAttribute("formSubmitted", true);
        request.setAttribute("formFullName", fullName);
        request.setAttribute("formPhone", phone);
        request.setAttribute("formAddress", address);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private record AvatarUpload(byte[] data, String contentType) {
    }
}
