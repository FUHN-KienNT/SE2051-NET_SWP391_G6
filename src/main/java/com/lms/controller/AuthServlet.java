package com.lms.controller;

import com.lms.dto.UserDTO;
import com.lms.model.User;
import com.lms.service.AuthService;
import com.lms.service.PasswordResetService;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {
        "/login", "/register", "/forgot-password", "/reset-password", "/change-password", "/logout",
        "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/reset-password", "/auth/logout"
})
public class AuthServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());
    private static final SecureRandom CSRF_RANDOM = new SecureRandom();
    private final AuthService authService = new AuthService();
    private final PasswordResetService passwordResetService = new PasswordResetService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        // Nếu người dùng đã đăng nhập mà vẫn vào /login hoặc /register thì chuyển thẳng về dashboard
        User currentUser = getCurrentUser(request);
        if (currentUser != null && "ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
            if ("/login".equals(path) || "/auth/login".equals(path)
                    || "/register".equals(path) || "/auth/register".equals(path)) {
                AuthRedirector.redirectByRole(request, response, currentUser);
                return;
            }
        }

        switch (path) {
            case "/register":
            case "/auth/register":
                render(request, response, "auth/register");
                break;
            case "/forgot-password":
            case "/auth/forgot-password":
                render(request, response, "auth/forgot-password");
                break;
            case "/reset-password":
            case "/auth/reset-password":
                request.setAttribute("email", request.getParameter("email"));
                render(request, response, "auth/reset-password");
                break;
            case "/change-password":
                if (authorize(request, response)) {
                    request.setAttribute("csrfToken", csrfToken(request));
                    render(request, response, "auth/change-password");
                }
                break;
            case "/logout":
            case "/auth/logout":
                handleLogout(request, response);
                break;
            case "/login":
            case "/auth/login":
                if ("1".equals(request.getParameter("passwordChanged"))) {
                    request.setAttribute("message", "Đổi mật khẩu thành công. Hãy đăng nhập bằng mật khẩu mới.");
                } else if ("1".equals(request.getParameter("passwordReset"))) {
                    request.setAttribute("message", "Đặt lại mật khẩu thành công. Hãy đăng nhập bằng mật khẩu mới.");
                }
                render(request, response, "auth/login");
                break;
            default:
                render(request, response, "auth/login");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();

        switch (path) {
            case "/login":
            case "/auth/login":
                handleLogin(request, response);
                break;
            case "/register":
            case "/auth/register":
                handleRegister(request, response);
                break;
            case "/forgot-password":
            case "/auth/forgot-password":
                handleForgotPassword(request, response);
                break;
            case "/reset-password":
            case "/auth/reset-password":
                handlePasswordReset(request, response);
                break;
            case "/change-password":
                handleChangePassword(request, response);
                break;
            default:
                render(request, response, "/home");
                break;
        }
    }

    private void handleForgotPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("txtEmail");
        request.setAttribute("email", email == null ? "" : email.trim());
        try {
            PasswordResetService.RequestResult result = passwordResetService.requestReset(email);
            switch (result) {
                case CODE_SENT -> {
                    request.setAttribute("message", "Mã đặt lại mật khẩu đã được gửi. Mã có hiệu lực trong 10 phút; hãy kiểm tra cả mục spam.");
                    render(request, response, "auth/reset-password");
                    return;
                }
                case EMAIL_NOT_FOUND -> request.setAttribute("error", "Email này chưa được đăng ký trong hệ thống.");
                case INVALID_EMAIL -> request.setAttribute("error", "Vui lòng nhập địa chỉ email hợp lệ.");
                case RATE_LIMITED -> request.setAttribute("error", "Mã vừa được gửi. Vui lòng đợi 60 giây trước khi yêu cầu mã khác.");
                case EMAIL_DELIVERY_FAILED -> request.setAttribute("error", "Không gửi được email lúc này. Vui lòng thử lại sau hoặc báo quản trị viên kiểm tra SMTP.");
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "A password reset request could not be recorded.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/forgot-password");
    }

    private void handlePasswordReset(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String code = request.getParameter("code");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        request.setAttribute("email", email);

        if (!PasswordResetService.isValidNewPassword(newPassword)) {
            request.setAttribute("error", "Mật khẩu mới phải có từ 8 đến 128 ký tự.");
            render(request, response, "auth/reset-password");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
            render(request, response, "auth/reset-password");
            return;
        }

        try {
            if (passwordResetService.resetPassword(email, code, newPassword)) {
                redirect(request, response, "/login?passwordReset=1");
                return;
            }
            request.setAttribute("error", "Mã không đúng, đã hết hạn hoặc đã vượt quá số lần nhập cho phép. Vui lòng yêu cầu mã mới.");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "A password reset could not be completed.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/reset-password");
    }

    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response)) {
            return;
        }

        HttpSession session = request.getSession(false);
        String expectedCsrfToken = (String) session.getAttribute("passwordChangeCsrfToken");
        String suppliedCsrfToken = request.getParameter("csrfToken");
        if (expectedCsrfToken == null || suppliedCsrfToken == null
                || !MessageDigest.isEqual(expectedCsrfToken.getBytes(StandardCharsets.UTF_8),
                        suppliedCsrfToken.getBytes(StandardCharsets.UTF_8))) {
            request.setAttribute("error", "Phiên gửi biểu mẫu đã hết hạn. Vui lòng thử lại.");
            request.setAttribute("csrfToken", csrfToken(request));
            render(request, response, "auth/change-password");
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        if (!PasswordResetService.isValidNewPassword(newPassword)) {
            request.setAttribute("error", "Mật khẩu mới phải có từ 8 đến 128 ký tự.");
        } else if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
        } else {
            try {
                PasswordResetService.ChangePasswordResult result = passwordResetService.changePassword(
                        getCurrentUser(request).getUserId(), currentPassword, newPassword);
                switch (result) {
                    case CHANGED -> {
                        session.invalidate();
                        redirect(request, response, "/login?passwordChanged=1");
                        return;
                    }
                    case INVALID_CURRENT_PASSWORD -> request.setAttribute("error", "Mật khẩu hiện tại không chính xác.");
                    case SAME_AS_CURRENT -> request.setAttribute("error", "Mật khẩu mới phải khác mật khẩu hiện tại.");
                    case INVALID_NEW_PASSWORD -> request.setAttribute("error", "Mật khẩu mới phải có từ 8 đến 128 ký tự.");
                    default -> request.setAttribute("error", "Không thể đổi mật khẩu lúc này. Vui lòng thử lại.");
                }
            } catch (SQLException exception) {
                LOGGER.log(Level.SEVERE, "An authenticated password change could not be completed.", exception);
                request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
            }
        }

        request.setAttribute("csrfToken", csrfToken(request));
        render(request, response, "auth/change-password");
    }
    //Creat CSRF_token save to database 
    private String csrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("passwordChangeCsrfToken");
        if (token == null) {
            byte[] bytes = new byte[32];
            CSRF_RANDOM.nextBytes(bytes);
            token = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("passwordChangeCsrfToken", token);
        }
        return token;
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserDTO userDTO = new UserDTO(
                null,
                request.getParameter("txtEmail"),
                request.getParameter("txtPassword"),
                null,
                false);
        Map<String, String> errors = userDTO.validateLogin();

        if (!errors.isEmpty()) {
            request.setAttribute("error", errors.values().iterator().next());
            request.setAttribute("userDTO", userDTO);
            render(request, response, "auth/login");
            return;
        }

        Optional<User> userOpt;
        try {
            userOpt = authService.login(userDTO);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau!");
            request.setAttribute("userDTO", userDTO);
            render(request, response, "auth/login");
            return;
        }

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            HttpSession session = request.getSession();
            request.changeSessionId();
            user.setPassword(null);
            session.setAttribute(AppConstants.AUTH_USER, user);
            session.setAttribute("user", user);
            //Redirect Servlet
            AuthRedirector.redirectByRole(request, response, user);
        } else {
            try {
                Optional<User> pendingUser = authService.findPendingEmailVerificationAccount(userDTO);
                if (pendingUser.isPresent()) {
                    String email = pendingUser.get().getEmail();
                    request.setAttribute("verificationPending", true);
                    request.setAttribute("verificationRequired", true);
                    request.setAttribute("verificationEmail", email);
                    request.setAttribute("verificationOriginalEmail", email);
                    setResendCooldownSeconds(request, email);
                    render(request, response, "auth/verify-email");
                    return;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau!");
                request.setAttribute("userDTO", userDTO);
                render(request, response, "auth/login");
                return;
            }

            request.setAttribute("error", "Email hoặc mật khẩu không chính xác!");
            request.setAttribute("userDTO", userDTO);
            render(request, response, "auth/login");
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserDTO userDTO = new UserDTO(
                request.getParameter("txtName"),
                request.getParameter("txtEmail"),
                request.getParameter("txtPassword"),
                request.getParameter("txtConfirmPassword"),
                request.getParameter("agreeTerms") != null);

        AuthService.RegisterResult registerResult;
        try {
            registerResult = authService.register(userDTO);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau!");
            clearRegistrationPasswords(userDTO);
            request.setAttribute("userDTO", userDTO);
            render(request, response, "auth/register");
            return;
        }

        if (!registerResult.errors().isEmpty()) {
            request.setAttribute("error", registerResult.errors().values().iterator().next());
            request.setAttribute("errors", registerResult.errors());
            clearRegistrationPasswords(userDTO);
            request.setAttribute("userDTO", userDTO);
            render(request, response, "auth/register");
            return;
        }

        if (registerResult.created()) {
            request.setAttribute("verificationPending", true);
            request.setAttribute("verificationEmail", userDTO.getEmail());
            request.setAttribute("verificationOriginalEmail", userDTO.getEmail());
            request.setAttribute("emailSent", registerResult.emailSent());
            setResendCooldownSeconds(request, userDTO.getEmail());
            render(request, response, "auth/verify-email");
            return;
        }

        request.setAttribute("error", "Có lỗi xảy ra khi tạo tài khoản. Vui lòng thử lại!");
        clearRegistrationPasswords(userDTO);
        request.setAttribute("userDTO", userDTO);
        render(request, response, "auth/register");
    }

    private void clearRegistrationPasswords(UserDTO userDTO) {
        userDTO.setPassword(null);
        userDTO.setConfirmPassword(null);
    }

    private void setResendCooldownSeconds(HttpServletRequest request, String email) {
        try {
            request.setAttribute("resendCooldownSeconds",
                    authService.getEmailVerificationCooldownSeconds(email));
        } catch (SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not read the email verification resend cooldown.", exception);
            request.setAttribute("resendCooldownSeconds", 0);
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirect(request, response, "/home");
    }

}
