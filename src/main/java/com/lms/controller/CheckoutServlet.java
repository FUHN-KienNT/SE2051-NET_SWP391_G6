/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.dao.CourseDAO;
import com.lms.dao.RegistrationDAO;
import com.lms.model.CheckoutOrder;
import com.lms.model.Course;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Course Checkout – chỉ khóa CÓ PHÍ.
 * GET  /courses/checkout?id=  → form tóm tắt
 * POST /courses/checkout      → PENDING_PAYMENT + session + redirect /payment/init
 */
@WebServlet(urlPatterns = {"/courses/checkout"})
public class CheckoutServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(CheckoutServlet.class.getName());
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return; // redirect login
        }

        Long courseId = parseId(request.getParameter("id"));
        if (courseId == null) {
            redirect(request, response, "/courses");
            return;
        }

        User user = getCurrentUser(request);
        try {
            Course course = courseDAO.findPublishedCourseById(courseId).orElse(null);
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

            if (registrationDAO.findActiveOrCompleted(user.getUserId(), courseId).isPresent()) {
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
        String paymentMethod = request.getParameter("paymentMethod");
        String voucherCode = request.getParameter("voucherCode");

        if (courseId == null) {
            redirect(request, response, "/courses");
            return;
        }

        if (paymentMethod == null
                || (!"VNPAY".equalsIgnoreCase(paymentMethod) && !"SEPAY".equalsIgnoreCase(paymentMethod))) {
            request.setAttribute("error", "Vui lòng chọn phương thức thanh toán (VNPay hoặc SePay).");
            // re-show form
            request.setAttribute("id", courseId);
            doGetRestore(request, response, courseId);
            return;
        }

        User user = getCurrentUser(request);
        try {
            Course course = courseDAO.findPublishedCourseById(courseId).orElse(null);
            if (course == null || course.isFree()) {
                redirect(request, response, "/courses/detail?id=" + courseId);
                return;
            }

            if (registrationDAO.findActiveOrCompleted(user.getUserId(), courseId).isPresent()) {
                redirect(request, response, "/student/my-courses");
                return;
            }

            long registrationId = registrationDAO.upsertPendingPayment(user.getUserId(), courseId);

            double original = course.getPrice();
            double discount = 0; // voucher phase sau – chưa validate
            double total = Math.max(0, original - discount);

            CheckoutOrder order = new CheckoutOrder();
            order.setRegistrationId(registrationId);
            order.setCourseId(courseId);
            order.setCourseTitle(course.getTitle());
            order.setPaymentMethod(paymentMethod.toUpperCase());
            order.setOriginalPrice(original);
            order.setDiscountAmount(discount);
            order.setTotalFee(total);
            order.setVoucherCode(voucherCode != null ? voucherCode.trim() : null);

            HttpSession session = request.getSession();
            session.setAttribute(CheckoutOrder.SESSION_KEY, order);

            // Chưa tích hợp SDK – chuyển sang màn init payment (phase sau)
            redirect(request, response, "/payment/init");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Checkout POST failed", e);
            request.setAttribute("error", "Không tạo được đăng ký. Vui lòng thử lại.");
            doGetRestore(request, response, courseId);
        }
    }

    private void doGetRestore(HttpServletRequest request, HttpServletResponse response, long courseId)
            throws ServletException, IOException {
        try {
            courseDAO.findPublishedCourseById(courseId).ifPresent(c -> request.setAttribute("course", c));
        } catch (SQLException ignored) {
        }
        render(request, response, "course/checkout");
    }

    private static Long parseId(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            long v = Long.parseLong(raw.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}