package com.lms.controller;

import com.lms.model.User;
import com.lms.service.UserProfileService;
import com.lms.service.UserProfileService.AvatarFile;
import com.lms.service.UserProfileService.Profile;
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
import java.util.Base64;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Displays and updates the signed-in user's profile. */
@WebServlet("/profile")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = UserProfileService.MAX_AVATAR_BYTES,
        maxRequestSize = UserProfileService.MAX_AVATAR_BYTES + 1024 * 1024
)
public class UserProfileServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(UserProfileServlet.class.getName());
    private static final String CSRF_SESSION_KEY = "profileCsrfToken";
    private static final String FLASH_SUCCESS_KEY = "profileSuccessMessage";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserProfileService profileService = new UserProfileService();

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
        String note;
        try {
            fullName = trim(request.getParameter("fullName"));
            phone = trim(request.getParameter("phone"));
            note = trim(request.getParameter("note"));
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

        try {
            AvatarFile upload = readAvatar(request);
            if (!profileService.updateProfile(currentUser.getUserId(), fullName, phone, note, upload)) {
                request.setAttribute("errorMessage", "Không tìm thấy hồ sơ cần cập nhật.");
                setSubmittedValues(request, fullName, phone, note);
                renderProfile(request, response, currentUser);
                return;
            }

            currentUser.setFullName(fullName);
            currentUser.setPhone(emptyToNull(phone));
            currentUser.setNote(emptyToNull(note));
            if (upload != null) {
                currentUser.setHasAvatar(true);
            }
            HttpSession session = request.getSession();
            session.setAttribute(AppConstants.AUTH_USER, currentUser);
            session.setAttribute("user", currentUser);
            if (upload != null) {
                session.setAttribute("headerAvatarCacheKey", System.currentTimeMillis());
            }
            session.setAttribute(FLASH_SUCCESS_KEY, "Đã lưu thay đổi hồ sơ.");
            redirect(request, response, "/profile");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("errorMessage", exception.getMessage());
            setSubmittedValues(request, fullName, phone, note);
            renderProfile(request, response, currentUser);
        } catch (IllegalStateException exception) {
            request.getSession().setAttribute("profileErrorMessage", "Ảnh đại diện không được vượt quá 2MB.");
            redirect(request, response, "/profile");
        } catch (java.sql.SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not update the user profile.", exception);
            request.setAttribute("errorMessage", "Không thể lưu hồ sơ lúc này. Vui lòng thử lại.");
            setSubmittedValues(request, fullName, phone, note);
            renderProfile(request, response, currentUser);
        }
    }

    private void renderProfile(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws ServletException, IOException {
        try {
            Profile profile = profileService.findProfile(currentUser.getUserId())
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
        } catch (java.sql.SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load the user profile.", exception);
            throw new ServletException("Không thể tải hồ sơ người dùng.", exception);
        }
    }

    private void serveAvatar(long userId, HttpServletResponse response) throws IOException {
        try {
            Optional<AvatarFile> avatar = profileService.findAvatar(userId);
            if (avatar.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(avatar.get().contentType());
            response.setHeader("Cache-Control", "private, max-age=300");
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setContentLength(avatar.get().data().length);
            response.getOutputStream().write(avatar.get().data());
        } catch (java.sql.SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not load the profile avatar.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private AvatarFile readAvatar(HttpServletRequest request) throws IOException, ServletException {
        Part part = request.getPart("avatar");
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > UserProfileService.MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Ảnh đại diện không được vượt quá 2MB.");
        }

        byte[] data;
        try (InputStream input = part.getInputStream()) {
            data = input.readAllBytes();
        }
        return new AvatarFile(data, part.getContentType());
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

    private void setSubmittedValues(HttpServletRequest request, String fullName, String phone, String note) {
        request.setAttribute("formSubmitted", true);
        request.setAttribute("formFullName", fullName);
        request.setAttribute("formPhone", phone);
        request.setAttribute("formNote", note);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

}
