/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.model.Course;
import com.lms.model.PaymentOrder;
import com.lms.model.User;
import com.lms.service.CourseService;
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

/**
 * Course Checkout – chỉ khóa CÓ PHÍ.
 * GET  /courses/checkout?id=  → form tóm tắt
 * POST /courses/checkout      → persist pending payment + redirect /payment/info
 *
 * Controller mỏng: authorize + parse → CourseService → set attribute / redirect.
 */
@WebServlet(urlPatterns = {"/courses/checkout"})
public class CheckoutServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(CheckoutServlet.class.getName());

    private CourseService courseService;
    private PaymentService paymentService;

    @Override
    public void init() {
        courseService = new CourseService();
        paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        Long courseId = parseId(request.getParameter("id"));
        if (courseId == null) {
            redirect(request, response, "/courses");
            return;
        }

        User user = getCurrentUser(request);
        try {
            Course course = courseService.findPublishedCourseById(courseId).orElse(null);
            if (course == null) {
                request.setAttribute("error", "Không tìm thấy khóa học.");
                render(request, response, "course/checkout");
                return;
            }

            // Free → không dùng Checkout
            if (course.isFree()) {
                redirect(request, response, "/courses/detail?id=" + courseId);
                return;
            }

            if (courseService.isAlreadyRegistered(user.getUserId(), courseId)) {
                request.setAttribute("alreadyRegistered", true);
                request.setAttribute("course", course);
                render(request, response, "course/checkout");
                return;
            }

            request.setAttribute("course", course);
            request.setAttribute("error", null);
            render(request, response, "course/checkout");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Checkout GET failed", e);
            request.setAttribute("error", "Không tải được thông tin đơn hàng.");
            render(request, response, "course/checkout");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        Long courseId = parseId(request.getParameter("courseId"));
        String paymentMethodRaw = request.getParameter("paymentMethod");

        if (courseId == null) {
            redirect(request, response, "/courses");
            return;
        }

        Optional<String> paymentMethodOpt = courseService.normalizePaymentMethod(paymentMethodRaw);
        if (paymentMethodOpt.isEmpty()) {
            request.setAttribute("error", "Hiện tại hệ thống chỉ hỗ trợ thanh toán qua SePay.");
            doGetRestore(request, response, courseId);
            return;
        }

        User user = getCurrentUser(request);
        try {
            PaymentOrder payment = paymentService.createPendingPayment(user.getUserId(), courseId);
            redirect(request, response, "/payment/info?id=" + payment.getPaymentId());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            doGetRestore(request, response, courseId);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Checkout POST failed", e);
            request.setAttribute("error", "Không tạo được đăng ký. Vui lòng thử lại.");
            doGetRestore(request, response, courseId);
        }
    }

    private void doGetRestore(HttpServletRequest request, HttpServletResponse response, long courseId)
            throws ServletException, IOException {
        try {
            courseService.findPublishedCourseById(courseId)
                    .ifPresent(c -> request.setAttribute("course", c));
        } catch (SQLException ignored) {
        }
        render(request, response, "course/checkout");
    }

    private static Long parseId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long v = Long.parseLong(raw.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
