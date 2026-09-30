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
                render(request, response, "auth/register");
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

        Optional<User> userOpt = userDAO.findUser(email.trim(), password);

        if (userOpt.isPresent()) { //return True iff find map User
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
        String emailRegister  = request.getParameter("txtEmail").trim();
        String fullName = request.getParameter("txtName").trim();
        String password = request.getParameter("txtPassword").trim();
        if(!emailRegister.contains("@")){
            request.setAttribute("emailError", "Please input correct email !");
        }
        if(password.length() < 8 ){
            request.setAttribute("passwordError", "Please input password greater than 8 digits");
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
