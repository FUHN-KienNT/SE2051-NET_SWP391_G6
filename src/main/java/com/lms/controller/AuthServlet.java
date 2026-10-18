package com.lms.controller;

import com.lms.dto.UserDTO;
import com.lms.model.User;
import com.lms.service.AuthService;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {
        "/login", "/register", "/forgot-password", "/logout",
        "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/logout"
})
public class AuthServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        // Nếu người dùng đã đăng nhập mà vẫn vào /login hoặc /register thì chuyển thẳng về dashboard
        User currentUser = getCurrentUser(request);
        if (currentUser != null && "ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
            if ("/login".equals(path) || "/auth/login".equals(path)
                    || "/register".equals(path) || "/auth/register".equals(path)) {
                redirectByRole(request, response, currentUser);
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
            case "/logout":
            case "/auth/logout":
                handleLogout(request, response);
                break;
            case "/login":
            case "/auth/login":
            default:
                render(request, response, "auth/login");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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
                render(request, response, "auth/forgot-password");
                break;
            default:
                render(request, response, "/home");
                break;
        }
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
            redirectByRole(request, response, user);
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

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        if (user == null) {
            redirect(request, response, "/login");
            return;
        }

        String role = user.getRole();
        if ("EXPERT".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 3)) {
            redirect(request, response, "/expert/dashboard");
        } else if ("ADMIN".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 1)) {
            redirect(request, response, "/admin/dashboard");
        } else if ("MANAGER".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 2)) {
            redirect(request, response, "/manager/dashboard");
        } else if ("STUDENT".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 4)) {
            redirect(request, response, "/student/home");
        } else {
            redirect(request, response, "/home");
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
