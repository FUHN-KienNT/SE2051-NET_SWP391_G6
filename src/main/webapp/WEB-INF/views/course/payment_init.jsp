<%-- 
    Document   : payment_init
    Created on : Oct 18, 2026, 8:01:41 PM
    Author     : Hưng
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thanh toán - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="checkout-page flex-grow-1">
    <div class="container py-4 py-md-5" style="max-width: 640px;">

        <nav class="mb-3" aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item">
                    <a href="${pageContext.request.contextPath}/student/home#recommended-courses">Khóa học</a>
                </li>
                <li class="breadcrumb-item">
                    <a href="${pageContext.request.contextPath}/courses/detail?id=${order.courseId}">
                        <c:out value="${order.courseTitle}" />
                    </a>
                </li>
                <li class="breadcrumb-item active">Thanh toán</li>
            </ol>
        </nav>

        <div class="checkout-card">
            <h1 class="checkout-title mb-2">Chuyển tới cổng thanh toán</h1>
            <p class="checkout-subtitle mb-4">
                Đơn đăng ký đã được tạo với trạng thái <span class="reg-badge pending">Chờ thanh toán</span>.
                Cổng VNPay / SePay sẽ được tích hợp ở bước tiếp theo.
            </p>

            <ul class="list-unstyled mb-4">
                <li class="d-flex justify-content-between py-2 border-bottom">
                    <span>Khóa học</span>
                    <strong><c:out value="${order.courseTitle}" /></strong>
                </li>
                <li class="d-flex justify-content-between py-2 border-bottom">
                    <span>Phương thức</span>
                    <strong><c:out value="${order.paymentMethod}" /></strong>
                </li>
                <li class="d-flex justify-content-between py-2 border-bottom">
                    <span>Tổng thanh toán</span>
                    <strong>
                        <fmt:formatNumber value="${order.totalFee}" type="number" maxFractionDigits="0" /> đ
                    </strong>
                </li>
                <li class="d-flex justify-content-between py-2">
                    <span>Mã đăng ký</span>
                    <span class="text-muted">#<c:out value="${order.registrationId}" /></span>
                </li>
            </ul>

            <c:if test="${not empty order.voucherCode}">
                <p class="small text-muted">Mã giảm giá: <c:out value="${order.voucherCode}" /> (chưa áp dụng)</p>
            </c:if>

            <div class="d-grid gap-2">
                <a class="btn btn-outline-primary"
                   href="${pageContext.request.contextPath}/courses/detail?id=${order.courseId}">
                    ← Về chi tiết khóa học
                </a>
                <a class="btn btn-outline-secondary"
                   href="${pageContext.request.contextPath}/student/home#recommended-courses">
                    Về danh sách khóa học
                </a>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />