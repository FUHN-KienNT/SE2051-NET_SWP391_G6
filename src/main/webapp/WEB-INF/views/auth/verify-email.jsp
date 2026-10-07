<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Xác minh Email - LMS" />
</jsp:include>

<main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-sm-10 col-md-8 col-lg-6">
                <div class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 bg-white">
                    <div class="text-center mb-4">
                        <div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle text-primary rounded-circle mb-3"
                             style="width: 60px; height: 60px;">
                            <i class="bi bi-envelope-check fs-2"></i>
                        </div>
                        <h3 class="fw-bold mb-1">Xác minh email</h3>
                        <p class="text-secondary small">Kích hoạt tài khoản LMS của bạn</p>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger" role="alert"><c:out value="${error}" /></div>
                    </c:if>
                    <c:if test="${not empty message}">
                        <div class="alert alert-success" role="alert"><c:out value="${message}" /></div>
                    </c:if>

                    <c:if test="${verificationPending}">
                        <c:choose>
                            <c:when test="${emailSent}">
                                <p class="text-secondary">Tài khoản đã được tạo nhưng chưa thể đăng nhập. Hãy mở email xác minh được gửi tới
                                    <strong><c:out value="${verificationEmail}" /></strong> rồi bấm nút xác nhận trong trang tiếp theo.</p>
                            </c:when>
                            <c:otherwise>
                                <p class="text-secondary">Tài khoản đã được tạo nhưng hiện chưa gửi được email. Kiểm tra cấu hình SMTP hoặc thử gửi lại bên dưới.</p>
                            </c:otherwise>
                        </c:choose>
                    </c:if>

                    <c:if test="${not empty verificationToken}">
                        <p class="text-secondary">Bấm xác nhận để kích hoạt tài khoản. Link chỉ dùng được một lần và hết hạn sau 24 giờ.</p>
                        <form method="post" action="${pageContext.request.contextPath}/auth/verify-email" class="mb-4">
                            <input type="hidden" name="token" value="<c:out value='${verificationToken}' />">
                            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold rounded-3">
                                Xác nhận email
                            </button>
                        </form>
                    </c:if>

                    <c:if test="${verificationSuccess}">
                        <a class="btn btn-primary w-100 py-2 fw-semibold rounded-3 mb-4"
                           href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                    </c:if>

                    <hr class="text-secondary opacity-25">
                    <h6 class="fw-semibold">Gửi lại link xác minh</h6>
                    <p class="text-secondary small">Nếu chưa nhận được email, nhập địa chỉ đăng ký. Link cũ sẽ bị vô hiệu hóa khi link mới được tạo.</p>
                    <form method="post" action="${pageContext.request.contextPath}/auth/resend-verification">
                        <label for="verificationEmail" class="form-label small fw-semibold">Địa chỉ email</label>
                        <input id="verificationEmail" type="email" name="email" class="form-control mb-3"
                               value="<c:out value='${verificationEmail}' />" required>
                        <button type="submit" class="btn btn-outline-primary w-100">Gửi lại email</button>
                    </form>

                    <div class="text-center mt-4 small">
                        <a href="${pageContext.request.contextPath}/login" class="text-decoration-none">Quay lại đăng nhập</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
