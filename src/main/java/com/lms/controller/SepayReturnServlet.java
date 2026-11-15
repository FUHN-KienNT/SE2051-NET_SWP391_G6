package com.lms.controller;

import com.lms.model.PaymentOrder;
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

/** Browser return pages. These display DB state and never mark an order as paid. */
@WebServlet(urlPatterns = {
    "/payment/sepay/success", "/payment/sepay/error", "/payment/sepay/cancel"
})
public class SepayReturnServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(SepayReturnServlet.class.getName());
    private PaymentService paymentService;

    @Override
    public void init() {
        paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String invoice = request.getParameter("invoice");
        try {
            Optional<PaymentOrder> payment = paymentService.findPaymentByInvoice(invoice);
            if (payment.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String path = request.getServletPath();
            String gatewayResult = path.endsWith("/error") ? "error"
                    : path.endsWith("/cancel") ? "cancel" : "success";
            request.setAttribute("payment", payment.get());
            request.setAttribute("gatewayResult", gatewayResult);
            render(request, response, "course/payment_result");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to load SePay return status", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
