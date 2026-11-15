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

/** Second payment screen: a signed form that hands the browser to SePay checkout. */
@WebServlet(urlPatterns = {"/payment/online"})
public class OnlinePaymentServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(OnlinePaymentServlet.class.getName());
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
            PaymentOrder order = payment.get();
            request.setAttribute("payment", order);

            if (!"PENDING".equalsIgnoreCase(order.getStatus())) {
                redirect(request, response, "/payment/sepay/success?invoice=" + order.getInvoiceNumber());
                return;
            }

            if (!paymentService.isCheckoutConfigured()) {
                LOGGER.log(Level.WARNING, "SePay checkout configuration is incomplete: {0}",
                        paymentService.getCheckoutConfigurationMessage());
                request.setAttribute("configurationError", "Cổng thanh toán chưa được cấu hình. Vui lòng liên hệ quản trị viên.");
            } else {
                request.setAttribute("checkoutAction", paymentService.getCheckoutAction());
                request.setAttribute("checkoutFields", paymentService.createSePayCheckoutFields(order));
            }
            render(request, response, "course/online_payment");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to prepare online payment", e);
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
