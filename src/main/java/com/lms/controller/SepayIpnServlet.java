package com.lms.controller;

import com.lms.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Public server-to-server SePay IPN; payment state is changed only through PaymentService. */
@WebServlet(urlPatterns = {"/payment/sepay/ipn"})
public class SepayIpnServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(SepayIpnServlet.class.getName());
    private static final int MAX_BODY_BYTES = 65_536;
    private PaymentService paymentService;

    @Override
    public void init() {
        paymentService = new PaymentService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getContentLengthLong() > MAX_BODY_BYTES) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }

        byte[] body = request.getInputStream().readNBytes(MAX_BODY_BYTES + 1);
        if (body.length > MAX_BODY_BYTES) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }

        String rawBody = new String(body, StandardCharsets.UTF_8);
        try {
            PaymentService.IpnResult result = paymentService.processSePayIpn(
                    rawBody, request.getHeader("X-Secret-Key"));
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":true,\"result\":\"" + result.name() + "\"}");
        } catch (SecurityException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Rejected invalid SePay IPN: {0}", e.getMessage());
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not process SePay IPN", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
