<%-- 
    Document   : checkout
    Created on : Oct 16, 2026, 12:19:57 PM
    Author     : Hưng
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Xác nhận đăng ký - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="checkout-page flex-grow-1">
    <div class="container py-4 py-md-5">

        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
            <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/student/home#recommended-courses">Về danh sách</a>
        </c:if>

        <c:if test="${alreadyRegistered}">
            <div class="alert alert-info">
                Bạn đã đăng ký khóa học
                <strong><c:out value="${course.title}" /></strong>.
            </div>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}">
                <i class="bi bi-play-circle-fill me-1"></i> Tiếp tục học
            </a>
            <a class="btn btn-link" href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}">Chi tiết khóa học</a>
        </c:if>

        <c:if test="${empty error and empty alreadyRegistered and not empty course}">
            <nav class="mb-3" aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/student/home#recommended-courses">Khóa học</a></li>
                    <li class="breadcrumb-item">
                        <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}">
                            <c:out value="${course.title}" />
                        </a>
                    </li>
                    <li class="breadcrumb-item active">Thanh toán</li>
                </ol>
            </nav>

            <h1 class="checkout-title mb-1">Xác nhận đăng ký &amp; thanh toán</h1>
            <p class="checkout-subtitle mb-4">Kiểm tra đơn hàng, chọn phương thức thanh toán rồi hoàn tất đăng ký.</p>

            <div class="row g-4">
                <div class="col-lg-7">
                    <section class="checkout-card">
                        <h2 class="checkout-section-title">Tóm tắt đơn hàng</h2>
                        <div class="checkout-course d-flex gap-3">
                            <img class="checkout-thumb"
                                 src="${pageContext.request.contextPath}/${course.thumbnail}"
                                 alt=""
                                 onerror="this.src='https://placehold.co/160x90/1e293b/64748b?text=LMS'">
                            <div>
                                <div class="checkout-course-title"><c:out value="${course.title}" /></div>
                                <div class="text-muted small mt-1">
                                    <i class="bi bi-folder2 me-1"></i><c:out value="${course.categoryName}" />
                                    <span class="mx-1">·</span>
                                    <i class="bi bi-person me-1"></i>
                                    <c:out value="${not empty course.instructorName ? course.instructorName : 'Chuyên gia LMS'}" />
                                </div>
                            </div>
                        </div>

                        <ul class="checkout-fee list-unstyled mb-0">
                            <li class="d-flex justify-content-between">
                                <span class="text-secondary">Học phí</span>
                                <strong><fmt:formatNumber value="${course.price}" type="number" maxFractionDigits="0" /> đ</strong>
                            </li>
                            <li class="d-flex justify-content-between text-muted">
                                <span>Giảm giá (voucher)</span>
                                <span>0 đ</span>
                            </li>
                            <li class="d-flex justify-content-between checkout-total">
                                <span>Tổng thanh toán</span>
                                <strong><fmt:formatNumber value="${course.price}" type="number" maxFractionDigits="0" /> đ</strong>
                            </li>
                        </ul>
                    </section>
                </div>

                <div class="col-lg-5">
                    <form class="checkout-card checkout-form" method="post" action="${pageContext.request.contextPath}/courses/checkout">
                        <input type="hidden" name="courseId" value="${course.courseId}" />

                        <h2 class="checkout-section-title">Mã giảm giá (tuỳ chọn)</h2>
                        <div class="mb-4">
                            <input type="text" name="voucherCode" class="form-control"
                                   placeholder="Nhập mã khuyến mãi"
                                   maxlength="50" autocomplete="off" />
                            <div class="form-text">Mã sẽ được áp dụng ở bước sau (hiện chưa kiểm tra).</div>
                        </div>

                        <h2 class="checkout-section-title">Phương thức thanh toán</h2>
                        <div class="payment-methods mb-4">
                            <label class="payment-option">
                                <input type="radio" name="paymentMethod" value="VNPAY" required />
                                <span class="payment-option-box">
                                    <span class="payment-option-icon"><i class="bi bi-credit-card-2-front"></i></span>
                                    <span class="payment-option-copy">
                                        <strong>VNPay</strong>
                                        <small>Thanh toán qua cổng VNPay</small>
                                    </span>
                                    <span class="payment-option-check"><i class="bi bi-check-circle-fill"></i></span>
                                </span>
                            </label>
                            <label class="payment-option">
                                <input type="radio" name="paymentMethod" value="SEPAY" />
                                <span class="payment-option-box">
                                    <span class="payment-option-icon"><i class="bi bi-qr-code"></i></span>
                                    <span class="payment-option-copy">
                                        <strong>SePay</strong>
                                        <small>Chuyển khoản / quét mã QR</small>
                                    </span>
                                    <span class="payment-option-check"><i class="bi bi-check-circle-fill"></i></span>
                                </span>
                            </label>
                        </div>

                        <button type="submit" class="btn btn-primary w-100 btn-checkout">
                            <i class="bi bi-lock-fill me-1"></i> Tiến hành thanh toán
                        </button>
                        <a class="btn btn-outline-secondary w-100 mt-2 btn-checkout-cancel"
                           href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}">
                            Hủy / Quay lại chi tiết khóa học
                        </a>
                    </form>
                </div>
            </div>
        </c:if>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
