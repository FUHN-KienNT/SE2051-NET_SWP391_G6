package com.lms.controller;

import com.lms.service.EmailVerificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/auth/verify-email", "/auth/resend-verification"})
public class EmailVerificationServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(EmailVerificationServlet.class.getName());
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[^\\s@]+\\.[^\\s@]+$");
    private final EmailVerificationService emailVerificationService = new EmailVerificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        render(request, response, "auth/verify-email");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("/auth/verify-email".equals(request.getServletPath())) {
            verifyEmail(request, response);
        } else {
            resendVerification(request, response);
        }
    }

    private void verifyEmail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String originalEmail = request.getParameter("originalEmail");
        request.setAttribute("verificationEmail", email);
        request.setAttribute("verificationOriginalEmail", originalEmail);

        if (originalEmail != null && !originalEmail.isBlank()
                && email != null && !originalEmail.trim().equalsIgnoreCase(email.trim())) {
            request.setAttribute("error",
                    "Bạn vừa đổi địa chỉ email. Hãy bấm Gửi lại mã để nhận mã mới tại địa chỉ này trước khi xác minh.");
            render(request, response, "auth/verify-email");
            return;
        }

        try {
            boolean verified = emailVerificationService.verify(email, request.getParameter("code"));
            if (verified) {
                request.setAttribute("verificationSuccess", true);
                request.setAttribute("message", "Email đã được xác minh. Bạn có thể đăng nhập ngay.");
            } else {
                request.setAttribute("error",
                        "Mã không đúng, đã hết hạn hoặc vượt quá số lần nhập cho phép. Vui lòng kiểm tra email hoặc gửi mã mới.");
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Email verification could not be completed.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/verify-email");
    }

    private void resendVerification(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String newEmail = request.getParameter("email");
        String currentEmail = request.getParameter("originalEmail");
        request.setAttribute("verificationEmail", newEmail);
        request.setAttribute("verificationOriginalEmail", currentEmail);

        if (newEmail == null || !EMAIL_PATTERN.matcher(newEmail.trim()).matches()) {
            request.setAttribute("error", "Vui lòng nhập địa chỉ email hợp lệ.");
            render(request, response, "auth/verify-email");
            return;
        }

        try {
            boolean issued = emailVerificationService.resend(currentEmail, newEmail);
            if (issued) {
                request.setAttribute("verificationOriginalEmail", newEmail.trim());
            }
            request.setAttribute("message", issued
                    ? "Nếu email thuộc tài khoản đang chờ xác minh, mã mới sẽ được gửi tới địa chỉ bên trên. Hãy kiểm tra hộp thư và mục spam."
                    : "Nếu tài khoản đang chờ xác minh, hãy kiểm tra địa chỉ email và thử lại sau thời gian chờ 60 giây.");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "A verification email retry could not be processed.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/verify-email");
    }
}
