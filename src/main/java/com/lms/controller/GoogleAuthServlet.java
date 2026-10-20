package com.lms.controller;

import com.lms.model.User;
import com.lms.service.GoogleIdentity;
import com.lms.service.GoogleLoginService;
import com.lms.service.GoogleOAuthClient;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/auth/google", "/auth/google/callback"})
public class GoogleAuthServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(GoogleAuthServlet.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String STATE_KEY = GoogleAuthServlet.class.getName() + ".state";
    private static final String NONCE_KEY = GoogleAuthServlet.class.getName() + ".nonce";

    private final GoogleOAuthClient googleOAuthClient = new GoogleOAuthClient();
    private final GoogleLoginService googleLoginService = new GoogleLoginService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if ("/auth/google".equals(request.getServletPath())) {
            startAuthorization(request, response);
        } else {
            handleCallback(request, response);
        }
    }

    private void startAuthorization(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!googleOAuthClient.isConfigured()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            showLoginError(request, response,
                    "Google login chưa được cấu hình trên máy chủ. Vui lòng báo quản trị viên.");
            return;
        }

        HttpSession session = request.getSession(true);
        String state = randomValue();
        String nonce = randomValue();
        session.setAttribute(STATE_KEY, state);
        session.setAttribute(NONCE_KEY, nonce);
        response.sendRedirect(googleOAuthClient.authorizationUrl(state, nonce));
    }

    private void handleCallback(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            showLoginError(request, response, "Phiên đăng nhập Google đã hết hạn. Vui lòng thử lại.");
            return;
        }

        String expectedState = (String) session.getAttribute(STATE_KEY);
        String expectedNonce = (String) session.getAttribute(NONCE_KEY);
        session.removeAttribute(STATE_KEY);
        session.removeAttribute(NONCE_KEY);
        String returnedState = request.getParameter("state");
        if (!constantTimeEquals(expectedState, returnedState)) {
            showLoginError(request, response, "Không xác minh được yêu cầu đăng nhập Google. Vui lòng thử lại.");
            return;
        }

        if (request.getParameter("error") != null) {
            showLoginError(request, response, "Đăng nhập Google đã bị hủy.");
            return;
        }

        String code = request.getParameter("code");
        if (code == null || code.isBlank() || expectedNonce == null) {
            showLoginError(request, response, "Google không trả về mã đăng nhập hợp lệ.");
            return;
        }

        try {
            GoogleIdentity identity = googleOAuthClient.exchangeAndVerify(code, expectedNonce);
            GoogleLoginService.LoginOutcome outcome = googleLoginService.signIn(identity);
            User user = outcome.user();
            request.changeSessionId();
            user.setPassword(null);
            session.setAttribute(AppConstants.AUTH_USER, user);
            session.setAttribute("user", user);
            if (!outcome.passwordEmailSent()) {
                session.setAttribute("googlePasswordDeliveryNotice",
                        "Tài khoản Google đã đăng nhập được, nhưng email mật khẩu tạm chưa gửi được. "
                        + "Vui lòng thử đăng nhập Google lại sau; hệ thống sẽ gửi lại email.");
            }
            AuthRedirector.redirectByRole(request, response, user);
        } catch (GoogleLoginService.GoogleLoginException exception) {
            showLoginError(request, response, exception.getMessage());
        } catch (GeneralSecurityException exception) {
            LOGGER.log(Level.WARNING, "Google returned an invalid identity token.");
            showLoginError(request, response, "Không xác minh được tài khoản Google. Vui lòng thử lại.");
        } catch (SQLException | IOException exception) {
            LOGGER.log(Level.SEVERE, "Google sign-in could not complete.", exception);
            showLoginError(request, response, "Đăng nhập Google đang gặp lỗi. Vui lòng thử lại sau.");
        }
    }

    private void showLoginError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        render(request, response, "auth/login");
    }

    private static String randomValue() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }
}
