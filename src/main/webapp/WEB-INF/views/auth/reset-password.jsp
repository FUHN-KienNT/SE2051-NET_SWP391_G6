<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Đặt lại mật khẩu - LMS" />
</jsp:include>

<main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-sm-10 col-md-8 col-lg-5 col-xl-4">
                <div class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 bg-white">
                    <div class="text-center mb-4">
                        <div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle text-primary rounded-circle mb-3" style="width: 60px; height: 60px;">
                            <i class="bi bi-shield-lock-fill fs-2"></i>
                        </div>
                        <h3 class="fw-bold mb-1">Đặt lại mật khẩu</h3>
                        <p class="text-secondary small">Nhập mã 6 chữ số trong email và tạo mật khẩu mới.</p>
                    </div>

                    <c:if test="${not empty message}">
                        <div class="alert alert-success small rounded-3" role="status"><c:out value="${message}" /></div>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger small rounded-3" role="alert"><c:out value="${error}" /></div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/reset-password" autocomplete="off">
                        <div class="mb-3">
                            <label for="emailInput" class="form-label small fw-semibold">Địa chỉ Email</label>
                            <input type="email" class="form-control" id="emailInput" name="email"
                                value="<c:out value='${email}' />" autocomplete="email" required autofocus>
                        </div>
                        <div class="mb-3">
                            <label for="codeInput" class="form-label small fw-semibold">Mã xác nhận</label>
                            <input type="text" class="form-control" id="codeInput" name="code"
                                inputmode="numeric" pattern="[0-9]{6}" minlength="6" maxlength="6"
                                autocomplete="one-time-code" placeholder="Nhập mã 6 chữ số" required>
                        </div>
                        <div class="mb-3">
                            <label for="newPassword" class="form-label small fw-semibold">Mật khẩu mới</label>
                            <div class="input-group">
                                <input type="password" class="form-control" id="newPassword" name="newPassword" minlength="8" maxlength="128" autocomplete="new-password" required>
                                <button class="btn btn-outline-secondary password-toggle" type="button" data-password-target="newPassword" aria-label="Hiện mật khẩu mới"><i class="bi bi-eye"></i></button>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label for="confirmPassword" class="form-label small fw-semibold">Xác nhận mật khẩu mới</label>
                            <div class="input-group">
                                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" minlength="8" maxlength="128" autocomplete="new-password" required>
                                <button class="btn btn-outline-secondary password-toggle" type="button" data-password-target="confirmPassword" aria-label="Hiện mật khẩu xác nhận"><i class="bi bi-eye"></i></button>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold rounded-3">Đặt lại mật khẩu</button>
                    </form>

                    <div class="text-center mt-3">
                        <a href="${pageContext.request.contextPath}/forgot-password" class="small text-decoration-none text-primary">
                            Gửi lại mã
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<script>
    document.querySelectorAll('.password-toggle').forEach(button => {
        button.addEventListener('click', () => {
            const input = document.getElementById(button.dataset.passwordTarget);
            if (!input) return;
            const isHidden = input.type === 'password';
            input.type = isHidden ? 'text' : 'password';
            button.setAttribute('aria-label', isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
            button.querySelector('i').className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
        });
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
