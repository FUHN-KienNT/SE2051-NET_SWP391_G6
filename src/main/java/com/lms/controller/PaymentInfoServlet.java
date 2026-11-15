package com.lms.controller;

import com.lms.model.PaymentOrder;
import com.lms.model.User;
import com.lms.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** First payment screen: order and payer information. */
@WebServlet(urlPatterns = {"/payment/info"})
public class PaymentInfoServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PaymentInfoServlet.class.getName());
    private PaymentService paymentService;

    @Override
    public void init() {
        paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response)) {
            return;
        }

        long paymentId = parsePositiveLong(request.getParameter("id"));
        User user = getCurrentUser(request);
        try {
            Optional<PaymentOrder> payment = paymentService.findPaymentForUser(paymentId, user.getUserId());
            if (payment.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("payment", payment.get());
            request.setAttribute("student", user);
            request.setAttribute("paymentConfigured", paymentService.isCheckoutConfigured());
            render(request, response, "course/payment_info");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to load payment information", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private static long parsePositiveLong(String value) {
        try {
            long parsed = Long.parseLong(value);
            return parsed > 0 ? parsed : -1;
        } catch (NumberFormatException | NullPointerException e) {
            return -1;
        }
    }
}
