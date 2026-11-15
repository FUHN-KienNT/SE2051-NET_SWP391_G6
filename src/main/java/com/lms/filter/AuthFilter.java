package com.lms.filter;

import com.lms.model.User;
import com.lms.util.AppConstants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filter bảo vệ các route nhạy cảm trong hệ thống LMS.
 * Tự động chặn truy cập trái phép và kiểm tra Role tương ứng.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        // 1. Cho phép truy cập tài nguyên tĩnh (css, js, images) và static files
        if (path.startsWith("/assets/") || path.contains(".")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Cho phép các route công khai
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Lấy thông tin người dùng từ Session
        HttpSession session = request.getSession(false);
        User currentUser = null;
        if (session != null) {
            Object authUser = session.getAttribute(AppConstants.AUTH_USER);
            if (authUser instanceof User) {
                currentUser = (User) authUser;
            }
        }

        // 4. Kiểm tra các route yêu cầu đăng nhập
        boolean requiresLogin = isProtectedPath(path);

        if (requiresLogin) {
            if (currentUser == null || !"ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
                if (session != null && currentUser != null && !"ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
                    session.invalidate();
                }
                response.sendRedirect(contextPath + "/login");
                return;
            }

            // 5. Kiểm tra phân quyền theo vai trò (Role-based access control)
            String role = currentUser.getRole();

            // Phân hệ Quản trị viên
            if (path.startsWith("/admin/") && !"ADMIN".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang Quản trị!");
                return;
            }

            // Phân hệ Chuyên gia / Giảng viên
            if (path.startsWith("/expert/") && !"EXPERT".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang Giảng viên!");
                return;
            }

            // Phân hệ Quản lý đào tạo
            if (path.startsWith("/manager/") && !"MANAGER".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang Quản lý!");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/")
                || path.equals("/home")
                || path.equals("/courses")
                || path.equals("/payment/sepay/ipn")
                || path.startsWith("/payment/sepay/success")
                || path.startsWith("/payment/sepay/error")
                || path.startsWith("/payment/sepay/cancel")
                || path.equals("/about")
                || path.startsWith("/login")
                || path.startsWith("/register")
                || path.startsWith("/forgot-password")
                || path.startsWith("/reset-password")
                || path.startsWith("/logout")
                || path.startsWith("/auth/");
    }

    private boolean isProtectedPath(String path) {
        return path.startsWith("/admin/")
                || path.startsWith("/expert/")
                || path.startsWith("/manager/")
                || path.startsWith("/student/")
                || path.startsWith("/my-courses")
                || path.startsWith("/student-course")
                || path.startsWith("/profile")
                || path.equals("/change-password")
                || path.startsWith("/quiz/");
    }
}
