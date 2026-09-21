package com.lms.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/auth/*")
public class AuthServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = action(request);
        if ("register".equals(action)) {
            render(request, response, "auth/register");
        } else if ("forgot-password".equals(action)) {
            render(request, response, "auth/forgot-password");
        } else {
            render(request, response, "auth/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // TODO: Gọi AuthService sau khi schema account/password/reset được chốt.
        redirect(request, response, "/auth/login");
    }

    private String action(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path == null || path.isBlank() ? "login" : path.substring(1);
    }
}
