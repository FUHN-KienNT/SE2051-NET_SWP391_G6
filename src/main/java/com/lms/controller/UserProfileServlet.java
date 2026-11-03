package com.lms.controller;

import com.lms.dao.UserProfileDAO;
import com.lms.dao.UserProfileDAO.ProfileSummary;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Shows the signed-in user's read-only profile and course summary at /profile. */
@WebServlet("/profile")
public class UserProfileServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(UserProfileServlet.class.getName());
    private final UserProfileDAO profileDAO = new UserProfileDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response)) {
            return;
        }

        User currentUser = getCurrentUser(request);
        try {
            ProfileSummary profile = profileDAO.findByUserId(currentUser.getUserId())
                    .orElseThrow(() -> new ServletException("Không tìm thấy hồ sơ người dùng."));
            request.setAttribute("profile", profile);
            request.setAttribute("currentUser", currentUser);
            render(request, response, "user/profile");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load the user profile.", exception);
            throw new ServletException("Không thể tải hồ sơ người dùng.", exception);
        }
    }
}
