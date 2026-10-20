package com.lms.controller;

import com.lms.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Routes an authenticated account to the dashboard for its role. */
public final class AuthRedirector {

    private AuthRedirector() {
    }

    public static void redirectByRole(HttpServletRequest request,
            HttpServletResponse response, User user) throws IOException {
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = user.getRole();
        String destination;
        if ("EXPERT".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 3)) {
            destination = "/expert/dashboard";
        } else if ("ADMIN".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 1)) {
            destination = "/admin/dashboard";
        } else if ("MANAGER".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 2)) {
            destination = "/manager/dashboard";
        } else if ("STUDENT".equalsIgnoreCase(role) || (user.getRoleId() != null && user.getRoleId() == 4)) {
            destination = "/student/home";
        } else {
            destination = "/home";
        }
        response.sendRedirect(request.getContextPath() + destination);
    }
}
