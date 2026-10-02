package com.lms.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = { "/home" })
public class HomeServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        // Nút thắt: Nếu request là file tĩnh (/assets/...), chuyển tiếp cho Tomcat Default Servlet xử lý
        if (path != null && (path.startsWith("/assets/") || path.contains("."))) {
            request.getServletContext().getNamedDispatcher("default").forward(request, response);
            return;
        }

        render(request, response, "home");
    }
}
