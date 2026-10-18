/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.model.CheckoutOrder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Kết thúc flow Checkout (phase hiện tại).
 * Phase sau: tạo URL VNPay/SePay từ CheckoutOrder rồi redirect cổng thanh toán.
 */
@WebServlet(urlPatterns = {"/payment/init"})
public class PaymentInitServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        HttpSession session = request.getSession(false);
        CheckoutOrder order = session != null
                ? (CheckoutOrder) session.getAttribute(CheckoutOrder.SESSION_KEY)
                : null;

        if (order == null) {
            redirect(request, response, "/courses");
            return;
        }

        request.setAttribute("order", order);
        render(request, response, "course/payment_init");
    }
}