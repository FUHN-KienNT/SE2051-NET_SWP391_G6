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

/** Phase sau: tạo URL VNPay/SePay. Hiện chỉ xác nhận đã nhận CheckoutOrder. */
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
        // Có thể tạo views/course/payment_init.jsp sau; tạm render message đơn giản:
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write("""
            <!DOCTYPE html><html><head><meta charset="UTF-8"><title>Thanh toán</title></head>
            <body style="font-family:sans-serif;max-width:560px;margin:40px auto">
              <h1>Chuyển tới cổng thanh toán</h1>
              <p>Khóa: <b>%s</b></p>
              <p>Phương thức: <b>%s</b></p>
              <p>Tổng: <b>%,.0f VND</b></p>
              <p>Registration ID: %d (PENDING_PAYMENT)</p>
              <p><i>Online Payment / VNPay–SePay sẽ được nối ở phase tiếp theo.</i></p>
              <p><a href="%s/courses/detail?id=%d">← Về chi tiết khóa học</a></p>
            </body></html>
            """.formatted(
                order.getCourseTitle(),
                order.getPaymentMethod(),
                order.getTotalFee(),
                order.getRegistrationId(),
                request.getContextPath(),
                order.getCourseId()
            ));
    }
}