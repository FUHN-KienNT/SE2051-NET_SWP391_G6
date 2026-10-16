/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lms.model;

import java.io.Serializable;

/**
 * Giữ thông tin đơn Checkout trong session trước khi sang cổng thanh toán.
 */
public class CheckoutOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String SESSION_KEY = "checkoutOrder";

    private long registrationId;
    private long courseId;
    private String courseTitle;
    private String paymentMethod; // VNPAY | SEPAY
    private double originalPrice;
    private double discountAmount; // phase sau (voucher)
    private double totalFee;
    private String voucherCode;    // chỉ lưu UI, chưa validate

    public long getRegistrationId() { return registrationId; }
    public void setRegistrationId(long registrationId) { this.registrationId = registrationId; }

    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getTotalFee() { return totalFee; }
    public void setTotalFee(double totalFee) { this.totalFee = totalFee; }

    public String getVoucherCode() { return voucherCode; }
    public void setVoucherCode(String voucherCode) { this.voucherCode = voucherCode; }
}