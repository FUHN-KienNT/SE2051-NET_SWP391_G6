package com.lms.controller;

import com.lms.mock.MockRegistrationData;
import com.lms.model.Registration;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// Registration Detail - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/manager/registrations/detail"})
public class RegistrationDetailServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            redirect(request, response, "/home");
            return;
        }

        Long id;
        try {
            id = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            redirect(request, response, "/home");
            return;
        }

        request.setAttribute("registrationId", id);

        Registration reg = MockRegistrationData.getById(id);
        if (reg == null) {
            request.setAttribute("error", "Không tìm thấy đăng ký");
            request.setAttribute("registration", null);
        } else {
            request.setAttribute("registration", reg);
            request.setAttribute("error", null);
        }

        render(request, response, "manager/registration_detail");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // TODO Save – làm commit 3
    }
}
