<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Xác minh Email - LMS" />
    <jsp:param name="customCss" value="assets/css/email-verification.css" />
</jsp:include>

<main id="emailVerificationPage" class="flex-grow-1 d-flex align-items-center py-4 py-lg-5 verification-page">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-sm-10 col-md-8 col-lg-6">
                <section class="verification-card bg-white p-4 p-sm-5" aria-labelledby="verificationTitle">
                    <header class="text-center mb-4">
                        <div class="verification-icon mx-auto mb-3" aria-hidden="true">
                            <i class="bi bi-envelope-check"></i>
                        </div>
                        <h1 id="verificationTitle" class="verification-title mb-1">Xác minh email</h1>
                        <p class="verification-subtitle mb-0">Kích hoạt tài khoản LMS của bạn</p>
                    </header>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger verification-alert" role="alert">
                            <i class="bi bi-exclamation-circle-fill me-2" aria-hidden="true"></i>
                            <c:out value="${error}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty message}">
                        <div class="alert alert-success verification-alert" role="status">
                            <i class="bi bi-check-circle-fill me-2" aria-hidden="true"></i>
                            <c:out value="${message}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty info}">
                        <div class="alert alert-info verification-alert" role="status">
                            <i class="bi bi-info-circle-fill me-2" aria-hidden="true"></i>
                            <c:out value="${info}" />
                        </div>
                    </c:if>

                    <c:if test="${verificationPending}">
                        <c:choose>
                            <c:when test="${verificationRequired}">
                                <p class="verification-notice mb-4" role="status">
                                    Tài khoản này chưa được kích hoạt nên chưa thể đăng nhập. Nhập mã đã gửi tới
                                    <strong><c:out value="${verificationEmail}" /></strong> để xác minh.
                                    Nếu chưa nhận được mã hoặc mã đã hết hạn, bạn có thể gửi lại bên dưới.
                                </p>
                            </c:when>
                            <c:when test="${emailSent}">
                                <p class="verification-notice mb-4">
                                    Tài khoản đã được tạo nhưng chưa thể đăng nhập. Mã 6 chữ số đã gửi tới
                                    <strong><c:out value="${verificationEmail}" /></strong> và có hiệu lực trong 10 phút.
                                    Nếu địa chỉ chưa đúng, sửa ở ô bên dưới rồi gửi lại mã.
                                </p>
                            </c:when>
                            <c:otherwise>
                                <p class="verification-notice verification-notice-warning mb-4">
                                    Tài khoản đã được tạo nhưng chưa gửi được mã. Kiểm tra cấu hình SMTP, sửa địa chỉ nếu cần rồi gửi lại mã.
                                </p>
                            </c:otherwise>
                        </c:choose>
                    </c:if>

                    <c:if test="${verificationSuccess}">
                        <a class="btn verification-primary-btn w-100" href="${pageContext.request.contextPath}/login">
                            <i class="bi bi-box-arrow-in-right me-2" aria-hidden="true"></i>Đăng nhập
                        </a>
                    </c:if>

                    <c:if test="${not verificationSuccess}">
                        <form id="emailVerificationForm" method="post"
                              action="${pageContext.request.contextPath}/auth/verify-email">
                            <label for="verificationEmail" class="form-label verification-label">Địa chỉ email</label>
                            <div class="input-group verification-email-group">
                                <span class="input-group-text verification-email-icon" aria-hidden="true">
                                    <i class="bi bi-envelope"></i>
                                </span>
                                <input id="verificationEmail" type="email" name="email"
                                       class="form-control verification-email-input"
                                       value="<c:out value='${verificationEmail}' />"
                                       placeholder="name@example.com" autocomplete="email" required>
                            </div>
                            <c:if test="${not empty verificationOriginalEmail}">
                                <input type="hidden" name="originalEmail"
                                       value="<c:out value='${verificationOriginalEmail}' />">
                            </c:if>

                            <p class="verification-help mt-2 mb-3">
                                Sửa địa chỉ tại đây nếu cần. Gửi mã mới sẽ vô hiệu hóa mã cũ.
                            </p>

                            <button id="resendVerificationButton" type="submit" class="btn verification-resend-btn w-100 mb-4"
                                    data-cooldown-seconds="${empty resendCooldownSeconds ? 0 : resendCooldownSeconds}"
                                    formaction="${pageContext.request.contextPath}/auth/resend-verification"
                                    formnovalidate>
                                <i class="bi bi-arrow-repeat me-2" aria-hidden="true"></i>
                                <span id="resendVerificationLabel" aria-live="polite">
                                    <c:choose>
                                        <c:when test="${not empty verificationEmail}">Gửi lại mã</c:when>
                                        <c:otherwise>Gửi mã xác minh</c:otherwise>
                                    </c:choose>
                                </span>
                            </button>

                            <p class="verification-cooldown mb-4">
                                Mã có hiệu lực 10 phút. Mỗi lần gửi cách nhau ít nhất 60 giây.
                            </p>

                            <c:if test="${not empty verificationEmail}">
                                <div class="verification-code-block">
                                    <label for="verificationCode" class="form-label verification-label">Mã xác minh</label>
                                    <input id="verificationCode" type="text" name="code"
                                           class="form-control verification-code-input"
                                           inputmode="numeric" autocomplete="one-time-code"
                                           pattern="[0-9]{6}" minlength="6" maxlength="6"
                                           placeholder="Nhập mã 6 chữ số" required>
                                    <button type="submit" class="btn verification-primary-btn w-100 mt-3">
                                        <i class="bi bi-shield-check me-2" aria-hidden="true"></i>Xác minh email
                                    </button>
                                </div>
                            </c:if>
                        </form>
                    </c:if>

                    <div class="verification-footer text-center mt-4">
                        <a href="${pageContext.request.contextPath}/login">
                            <i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Quay lại đăng nhập
                        </a>
                    </div>
                </section>
            </div>
        </div>
    </div>
</main>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const button = document.getElementById('resendVerificationButton');
        const label = document.getElementById('resendVerificationLabel');
        if (!button || !label) return;

        const cooldownSeconds = Number.parseInt(button.dataset.cooldownSeconds, 10);
        if (!Number.isFinite(cooldownSeconds) || cooldownSeconds <= 0) return;

        const originalLabel = label.textContent.trim();
        const availableAt = Date.now() + cooldownSeconds * 1000;

        function updateCountdown() {
            const remaining = Math.max(0, Math.ceil((availableAt - Date.now()) / 1000));
            if (remaining === 0) {
                button.disabled = false;
                label.textContent = originalLabel;
                return false;
            }

            const minutes = String(Math.floor(remaining / 60)).padStart(2, '0');
            const seconds = String(remaining % 60).padStart(2, '0');
            button.disabled = true;
            label.textContent = 'Gửi lại sau ' + minutes + ':' + seconds;
            return true;
        }

        if (updateCountdown()) {
            const timer = window.setInterval(function () {
                if (!updateCountdown()) window.clearInterval(timer);
            }, 1000);
        }
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
