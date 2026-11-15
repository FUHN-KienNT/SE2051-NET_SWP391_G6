<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Online Payment - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="checkout-page flex-grow-1">
    <div class="container py-4 py-md-5" style="max-width: 680px;">
        <nav class="mb-3" aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/payment/info?id=${payment.paymentId}">Thông tin thanh toán</a></li>
                <li class="breadcrumb-item active">Online Payment</li>
            </ol>
        </nav>

        <section class="checkout-card online-payment-card">
            <div class="online-payment-brand">
                <div class="online-payment-logo"><i class="bi bi-shield-lock-fill"></i></div>
                <div>
                    <h1 class="checkout-title mb-1">Online Payment</h1>
                    <p class="checkout-subtitle mb-0">Thanh toán an toàn qua SePay</p>
                </div>
            </div>

            <div class="online-payment-total">
                <span>Tổng thanh toán</span>
                <strong><fmt:formatNumber value="${payment.amount}" type="number" maxFractionDigits="0" /> đ</strong>
            </div>

            <div class="payment-info-field">
                <span>Khóa học</span>
                <strong><c:out value="${payment.courseTitle}" /></strong>
            </div>
            <div class="payment-info-field">
                <span>Mã hóa đơn</span>
                <code><c:out value="${payment.invoiceNumber}" /></code>
            </div>

            <c:if test="${not empty configurationError}">
                <div class="alert alert-warning mt-4 mb-0" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-1"></i>
                    <c:out value="${configurationError}" />
                </div>
            </c:if>

            <c:if test="${empty configurationError}">
                <div class="online-payment-method mt-4">
                    <div class="online-payment-method-icon"><i class="bi bi-qr-code-scan"></i></div>
                    <div>
                        <strong>Thanh toán qua SePay</strong>
                        <div class="small text-muted">SePay hiển thị các phương thức đang được bật cho tài khoản merchant.</div>
                    </div>
                    <i class="bi bi-check-circle-fill text-success ms-auto"></i>
                </div>

                <form method="post" action="${checkoutAction}" class="mt-4">
                    <c:forEach items="${checkoutFields}" var="field">
                        <input type="hidden" name="${field.key}" value="${field.value}" />
                    </c:forEach>
                    <button class="btn btn-primary btn-checkout w-100" type="submit">
                        Tiếp tục đến SePay <i class="bi bi-box-arrow-up-right ms-1"></i>
                    </button>
                </form>
                <p class="small text-muted text-center mt-3 mb-0">
                    Không đóng trang trước khi hoàn tất. LMS chỉ ghi nhận thanh toán sau khi nhận xác nhận IPN từ SePay.
                </p>
            </c:if>

            <a class="btn btn-link w-100 mt-2" href="${pageContext.request.contextPath}/payment/info?id=${payment.paymentId}">Quay lại thông tin thanh toán</a>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
