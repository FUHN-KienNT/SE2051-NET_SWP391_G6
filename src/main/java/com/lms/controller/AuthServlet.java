package com.lms.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {
    "/login", "/register", "/forgot-password", "/logout",
    "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/logout"
})
public class AuthServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if (path.endsWith("/register")) {
            render(request, response, "auth/register");
        } else if (path.endsWith("/forgot-password")) {
            render(request, response, "auth/forgot-password");
        } else {
            render(request, response, "auth/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        redirect(request, response, "/login");
    }
}
