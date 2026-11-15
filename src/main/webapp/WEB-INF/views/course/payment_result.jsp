<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Kết quả thanh toán - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="checkout-page flex-grow-1 d-flex align-items-center">
    <div class="container py-5" style="max-width: 620px;">
        <section class="checkout-card payment-result-card text-center">
            <c:choose>
                <c:when test="${payment.status == 'PAID'}">
                    <div class="payment-result-icon success"><i class="bi bi-check-lg"></i></div>
                    <h1 class="checkout-title">Thanh toán thành công</h1>
                    <p class="checkout-subtitle">SePay đã xác nhận giao dịch. Bạn có thể bắt đầu học khóa học.</p>
                    <a class="btn btn-primary btn-checkout mt-2" href="${pageContext.request.contextPath}/student/my-courses">Đi tới khóa học của tôi</a>
                </c:when>
                <c:when test="${gatewayResult == 'cancel'}">
                    <div class="payment-result-icon pending"><i class="bi bi-arrow-counterclockwise"></i></div>
                    <h1 class="checkout-title">Bạn đã hủy thanh toán</h1>
                    <p class="checkout-subtitle">Đơn vẫn đang chờ thanh toán. Bạn có thể quay lại để thử lại.</p>
                    <a class="btn btn-primary btn-checkout mt-2" href="${pageContext.request.contextPath}/payment/info?id=${payment.paymentId}">Quay lại đơn hàng</a>
                </c:when>
                <c:when test="${gatewayResult == 'error'}">
                    <div class="payment-result-icon error"><i class="bi bi-exclamation-lg"></i></div>
                    <h1 class="checkout-title">Thanh toán chưa hoàn tất</h1>
                    <p class="checkout-subtitle">SePay chưa xác nhận giao dịch. Kiểm tra trạng thái đơn trước khi thử lại.</p>
                    <a class="btn btn-primary btn-checkout mt-2" href="${pageContext.request.contextPath}/payment/info?id=${payment.paymentId}">Kiểm tra đơn hàng</a>
                </c:when>
                <c:otherwise>
                    <div class="payment-result-icon pending"><i class="bi bi-hourglass-split"></i></div>
                    <h1 class="checkout-title">Đang xác nhận thanh toán</h1>
                    <p class="checkout-subtitle">Trang đã quay về LMS nhưng IPN có thể đang được xử lý. Tải lại trang sau ít phút để xem trạng thái đã xác nhận từ server.</p>
                    <a class="btn btn-outline-primary btn-checkout mt-2" href="${pageContext.request.contextPath}/payment/sepay/success?invoice=${payment.invoiceNumber}">Tải lại trạng thái</a>
                </c:otherwise>
            </c:choose>
            <div class="payment-result-meta mt-4">
                <span>Mã hóa đơn</span>
                <code><c:out value="${payment.invoiceNumber}" /></code>
                <span class="mt-2">Số tiền</span>
                <strong><fmt:formatNumber value="${payment.amount}" type="number" maxFractionDigits="0" /> đ</strong>
            </div>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
