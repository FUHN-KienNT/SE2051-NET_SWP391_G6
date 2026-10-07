package com.lms.controller;

import com.lms.service.EmailVerificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/auth/verify-email", "/auth/resend-verification"})
public class EmailVerificationServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(EmailVerificationServlet.class.getName());
    private final EmailVerificationService emailVerificationService = new EmailVerificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/auth/verify-email".equals(request.getServletPath())) {
            // Do not activate on GET: mail security scanners commonly open links automatically.
            request.setAttribute("verificationToken", request.getParameter("token"));
        }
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
        try {
            boolean verified = emailVerificationService.verify(request.getParameter("token"));
            if (verified) {
                request.setAttribute("verificationSuccess", true);
                request.setAttribute("message", "Email đã được xác minh. Bạn có thể đăng nhập ngay.");
            } else {
                request.setAttribute("error", "Link xác minh không hợp lệ, đã hết hạn hoặc đã được sử dụng.");
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Email verification could not be completed.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/verify-email");
    }

    private void resendVerification(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        request.setAttribute("verificationEmail", email);
        try {
            emailVerificationService.resend(email);
            request.setAttribute("message",
                    "Nếu email thuộc tài khoản đang chờ xác minh, hệ thống sẽ gửi link mới. "
                            + "Vui lòng kiểm tra hộp thư (và thư mục spam).");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "A verification email retry could not be processed.", exception);
            request.setAttribute("error", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        }
        render(request, response, "auth/verify-email");
    }
}
