/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Backward-compatible redirect to the new payment information screen.
 */
@WebServlet(urlPatterns = {"/payment/init"})
public class PaymentInitServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        String paymentId = request.getParameter("id");
        if (paymentId == null || paymentId.isBlank()) {
            redirect(request, response, "/courses");
            return;
        }
        redirect(request, response, "/payment/info?id=" + paymentId);
    }
}
