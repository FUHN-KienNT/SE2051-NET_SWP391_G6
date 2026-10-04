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

        Long id = parseId(request.getParameter("id"));
        if (id == null) {
            redirect(request, response, "/manager/dashboard");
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
            if ("1".equals(request.getParameter("success"))) {
                request.setAttribute("successMessage", "Cập nhật đăng ký thành công.");
            }
        }

        render(request, response, "manager/registration_detail");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Save status & note – Hưng
        Long id = parseId(request.getParameter("id"));
        if (id == null) {
            redirect(request, response, "/manager/dashboard");
            return;
        }

        String status = request.getParameter("status");
        String note = request.getParameter("note");

        boolean updated = MockRegistrationData.updateStatusAndNote(id, status, note);
        if (updated) {
            redirect(request, response, "/manager/registrations/detail?id=" + id + "&success=1");
            return;
        }

        request.setAttribute("registrationId", id);
        request.setAttribute("registration", null);
        request.setAttribute("error", "Không tìm thấy đăng ký");
        render(request, response, "manager/registration_detail");
    }

    private Long parseId(String idParam) {
        if (idParam == null || idParam.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
