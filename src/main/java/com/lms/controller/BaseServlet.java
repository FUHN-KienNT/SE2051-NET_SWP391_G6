package com.lms.controller;

import com.lms.model.User;
import com.lms.util.AppConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {
    protected void render(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /**
     * Kiểm tra người dùng đã đăng nhập hay chưa.
     *
     * @return true nếu request được phép đi tiếp, false nếu đã xử lý redirect.
     */
    protected boolean authorize(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return false;
        }

        if (!"ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
            request.getSession(false).invalidate();
            redirect(request, response, "/login");
            return false;
        }

        return true;
    }

    /**
     *
     * .
     */
    protected boolean authorize(HttpServletRequest request, HttpServletResponse response,
                                String... allowedRoles) throws IOException {
        if (!authorize(request, response)) {
            return false;
        }

        if (allowedRoles == null || allowedRoles.length == 0) {
            return true;
        }

        User currentUser = getCurrentUser(request);
        String currentRole = currentUser.getRole();
        for (String allowedRole : allowedRoles) {
            if (allowedRole != null && allowedRole.equalsIgnoreCase(currentRole)) {
                return true;
            }
        }

        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập!");
        return false;
    }

    protected User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object authUser = session.getAttribute(AppConstants.AUTH_USER);
        return authUser instanceof User ? (User) authUser : null;
    }
}
