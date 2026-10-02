package com.lms.controller;

import com.lms.dao.UserDAO;
import com.lms.model.User;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

@WebServlet(urlPatterns = {
    "/login", "/register", "/forgot-password", "/logout",
    "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/logout"
})
public class AuthServlet extends BaseServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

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
        String email = request.getParameter("txtEmail");
        String password = request.getParameter("txtPassword");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ Email và Mật khẩu!");
            request.setAttribute("email", email);
            render(request, response, "auth/login");
            return;
        }

        Optional<User> userOpt = userDAO.findUser(email.trim(), password.trim());

        if (userOpt.isPresent()) { // return True iff find map User
            User user = userOpt.get();
            HttpSession session = request.getSession();
            session.setAttribute(AppConstants.AUTH_USER, user);
            session.setAttribute("user", user);

            redirect(request, response, "/home");
        } else {
            request.setAttribute("error", "Email hoặc mật khẩu không chính xác!");
            request.setAttribute("email", email);
            render(request, response, "auth/login");
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Hỗ trợ đọc cả param từ name="txtName"/name="email" hoặc tiền tố txt
        String fullName = request.getParameter("txtName");
        String email = request.getParameter("email");
        if (email == null) email = request.getParameter("txtEmail");

        String password = request.getParameter("password");
        if (password == null) password = request.getParameter("txtPassword");

        String confirmPassword = request.getParameter("confirmPassword");
        if (confirmPassword == null) confirmPassword = request.getParameter("txtConfirmPassword");

        boolean agreeTerms = request.getParameter("agreeTerms") != null;

        // 1. Đóng gói vào DTO
        com.lms.dto.RegisterDTO registerDTO = new com.lms.dto.RegisterDTO(
                fullName != null ? fullName.trim() : "",
                email != null ? email.trim() : "",
                password != null ? password : "",
                confirmPassword != null ? confirmPassword : "",
                agreeTerms
        );

        // 2. Validate bằng DTO
        java.util.Map<String, String> errors = registerDTO.validate();

        // Kiểm tra trùng email trong DB
        if (errors.isEmpty() && userDAO.existsByEmail(registerDTO.getEmail())) {
            errors.put("emailError", "Email này đã được đăng ký trong hệ thống!");
        }

        if (!errors.isEmpty()) {
            // Đẩy lỗi đầu tiên vào "error" để alert hiện lên
            request.setAttribute("error", errors.values().iterator().next());
            request.setAttribute("errors", errors);
            request.setAttribute("dto", registerDTO);
            render(request, response, "auth/register");
            return;
        }

        // 3. Chuyển đổi DTO -> Model User Entity để lưu DB
        User newUser = registerDTO.toEntity();
        boolean created = userDAO.insert(newUser);

        if (created) {
            request.setAttribute("message", "Đăng ký thành công! Vui lòng đăng nhập.");
            render(request, response, "auth/login");
        } else {
            request.setAttribute("error", "Có lỗi xảy ra khi tạo tài khoản. Vui lòng thử lại!");
            render(request, response, "auth/register");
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
