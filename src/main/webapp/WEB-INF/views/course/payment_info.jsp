<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thông tin thanh toán - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="checkout-page flex-grow-1">
    <div class="container py-4 py-md-5" style="max-width: 880px;">
        <nav class="mb-3" aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/student/home">Trang chủ</a></li>
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/courses/detail?id=${payment.courseId}"><c:out value="${payment.courseTitle}" /></a></li>
                <li class="breadcrumb-item active">Thông tin thanh toán</li>
            </ol>
        </nav>

        <h1 class="checkout-title mb-1">Thông tin thanh toán</h1>
        <p class="checkout-subtitle mb-4">Kiểm tra thông tin người học và đơn đăng ký trước khi thanh toán.</p>

        <div class="row g-4">
            <div class="col-lg-7">
                <section class="checkout-card h-100">
                    <h2 class="checkout-section-title"><i class="bi bi-journal-bookmark me-2 text-primary"></i>Khóa học đăng ký</h2>
                    <div class="payment-info-course">
                        <div class="payment-info-course-icon"><i class="bi bi-mortarboard-fill"></i></div>
                        <div>
                            <div class="payment-info-course-title"><c:out value="${payment.courseTitle}" /></div>
                            <div class="text-muted small">Mã đăng ký #<c:out value="${payment.registrationId}" /></div>
                        </div>
                    </div>
                    <ul class="checkout-fee list-unstyled mb-0">
                        <li class="d-flex justify-content-between">
                            <span class="text-secondary">Học phí</span>
                            <strong><fmt:formatNumber value="${payment.amount}" type="number" maxFractionDigits="0" /> đ</strong>
                        </li>
                        <li class="d-flex justify-content-between checkout-total">
                            <span>Tổng thanh toán</span>
                            <strong><fmt:formatNumber value="${payment.amount}" type="number" maxFractionDigits="0" /> đ</strong>
                        </li>
                    </ul>
                </section>
            </div>
            <div class="col-lg-5">
                <section class="checkout-card h-100">
                    <h2 class="checkout-section-title"><i class="bi bi-person-vcard me-2 text-primary"></i>Thông tin người thanh toán</h2>
                    <div class="payment-info-field">
                        <span>Họ tên</span>
                        <strong><c:out value="${student.fullName}" /></strong>
                    </div>
                    <div class="payment-info-field">
                        <span>Email</span>
                        <strong><c:out value="${student.email}" /></strong>
                    </div>
                    <div class="payment-info-field">
                        <span>Mã hóa đơn</span>
                        <code><c:out value="${payment.invoiceNumber}" /></code>
                    </div>
                    <div class="payment-info-field">
                        <span>Phương thức</span>
                        <strong><i class="bi bi-qr-code text-primary me-1"></i>SePay Online</strong>
                    </div>
                    <div class="payment-info-status mt-3">
                        <c:choose>
                            <c:when test="${payment.status == 'PAID'}">
                                <span class="reg-badge active"><i class="bi bi-check-circle-fill"></i> Đã thanh toán</span>
                                <small>Thanh toán đã được SePay xác nhận.</small>
                            </c:when>
                            <c:otherwise>
                                <span class="reg-badge pending"><i class="bi bi-clock-history"></i> Chờ thanh toán</span>
                                <small>Khóa học được mở sau khi SePay xác nhận thanh toán.</small>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>
            </div>
        </div>

        <div class="checkout-card mt-4 d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3">
            <div>
                <strong>Tiếp tục tới Online Payment</strong>
                <div class="text-muted small">Bạn sẽ được chuyển sang trang thanh toán bảo mật của SePay.</div>
            </div>
            <div class="d-flex gap-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/courses/detail?id=${payment.courseId}">Quay lại</a>
                <c:choose>
                    <c:when test="${payment.status == 'PAID'}">
                        <a class="btn btn-success btn-checkout" href="${pageContext.request.contextPath}/student/my-courses">Mở khóa học</a>
                    </c:when>
                    <c:when test="${paymentConfigured}">
                        <a class="btn btn-primary btn-checkout" href="${pageContext.request.contextPath}/payment/online?id=${payment.paymentId}">
                            Tiếp tục thanh toán <i class="bi bi-arrow-right ms-1"></i>
                        </a>
                    </c:when>
                    <c:otherwise>
                        <button class="btn btn-primary btn-checkout" type="button" disabled>Chưa cấu hình SePay</button>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <c:if test="${not paymentConfigured}">
            <div class="alert alert-warning mt-3 mb-0">
                Cổng thanh toán hiện chưa được cấu hình trên server. Vui lòng liên hệ quản trị viên.
            </div>
        </c:if>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
