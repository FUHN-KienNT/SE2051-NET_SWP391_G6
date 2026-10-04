package com.lms.controller;

import com.lms.mock.MockRegistrationData;
import com.lms.model.Registration;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

// Manager Dashboard - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/manager/dashboard"})
public class ManagerDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Registration> registrations = MockRegistrationData.getAll();

        int total = registrations.size();
        long submitted = countByStatus(registrations, "SUBMITTED");
        long approved = countByStatus(registrations, "APPROVED");
        long paid = countByStatus(registrations, "PAID");
        long cancelled = countByStatus(registrations, "CANCELLED");

        request.setAttribute("registrations", registrations);
        request.setAttribute("totalRegistrations", total);
        request.setAttribute("submittedCount", submitted);
        request.setAttribute("approvedCount", approved);
        request.setAttribute("paidCount", paid);
        request.setAttribute("cancelledCount", cancelled);

        render(request, response, "manager/dashboard");
    }

    private long countByStatus(List<Registration> registrations, String status) {
        long count = 0;
        for (Registration registration : registrations) {
            if (status.equalsIgnoreCase(registration.getStatus())) {
                count++;
            }
        }
        return count;
    }
}
