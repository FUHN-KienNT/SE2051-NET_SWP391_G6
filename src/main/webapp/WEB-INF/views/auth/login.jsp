<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!-- Header -->
        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Đăng nhập - LMS" />
        </jsp:include>

        <main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
            <div class="container">
                <div class="row justify-content-center">
                    <div class="col-12 col-sm-10 col-md-8 col-lg-5 col-xl-4">

                        <!-- Card Login -->
                        <div class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 bg-white">
                            <div class="text-center mb-4">
                                <div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle text-primary rounded-circle mb-3"
                                    style="width: 60px; height: 60px;">
                                    <i class="bi bi-mortarboard-fill fs-2 text-primary"></i>
                                </div>
                                <h3 class="fw-bold mb-1">Đăng nhập</h3>
                                <p class="text-secondary small">Hệ thống Quản lý Học tập LMS</p>
                            </div>

                            <!-- Thông báo lỗi (nếu có) -->
                            <c:if test="${not empty error}">
                                <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center py-2 px-3 small rounded-3"
                                    role="alert">
                                    <i class="bi bi-exclamation-triangle-fill me-2 flex-shrink-0"></i>
                                    <div>
                                        <c:out value="${error}" />
                                    </div>
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"
                                        aria-label="Close"></button>
                                </div>
                            </c:if>

                            <!-- Thông báo thành công (nếu có từ đăng ký/đổi mk) -->
                            <c:if test="${not empty message}">
                                <div class="alert alert-success alert-dismissible fade show d-flex align-items-center py-2 px-3 small rounded-3"
                                    role="alert">
                                    <i class="bi bi-check-circle-fill me-2 flex-shrink-0"></i>
                                    <div>
                                        <c:out value="${message}" />
                                    </div>
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"
                                        aria-label="Close"></button>
                                </div>
                            </c:if>

                            <!-- Form Đăng nhập -->
                            <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
                                <!-- Email input -->
                                <div class="mb-3">
                                    <label for="emailInput" class="form-label small fw-semibold">Địa chỉ Email</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light text-muted border-end-0">
                                            <i class="bi bi-envelope"></i>
                                        </span>
                                        <input type="email" class="form-control border-start-0 ps-1" id="emailInput"
                                            name="txtEmail" placeholder="name@example.com"
                                            value="<c:out value='${not empty userDTO ? userDTO.email : (not empty email ? email : (not empty param.txtEmail ? param.txtEmail : param.email))}' />" required autofocus>
                                    </div>
                                </div>

                                <!-- Password input -->
                                <div class="mb-3">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <label for="passwordInput" class="form-label small fw-semibold mb-0">Mật
                                            khẩu</label>
                                        <a href="${pageContext.request.contextPath}/forgot-password"
                                            class="small text-decoration-none text-primary">
                                            Quên mật khẩu?
                                        </a>
                                    </div>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light text-muted border-end-0">
                                            <i class="bi bi-lock"></i>
                                        </span>
                                        <input type="password" class="form-control border-start-0 border-end-0 ps-1"
                                            id="passwordInput" name="txtPassword" placeholder="Nhập mật khẩu" required>
                                        <button class="btn btn-light border border-start-0 text-muted" type="button"
                                            id="togglePassword" title="Ẩn/Hiện mật khẩu">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>
                                </div>

                                <!-- Ghi nhớ đăng nhập -->
                                <div class="form-check mb-4">
                                    <input class="form-check-input" type="checkbox" name="rememberMe" id="rememberMe">
                                    <label class="form-check-label small text-secondary" for="rememberMe">
                                        Ghi nhớ đăng nhập
                                    </label>
                                </div>

                                <!-- Nút Submit -->
                                <button type="submit"
                                    class="btn btn-primary w-100 py-2 fw-semibold rounded-3 shadow-sm d-flex align-items-center justify-content-center gap-2">
                                    <span>Đăng nhập</span>
                                    <i class="bi bi-box-arrow-in-right"></i>
                                </button>
                            </form>

                            <div class="text-end mt-2 small">
                                <a href="${pageContext.request.contextPath}/auth/resend-verification"
                                   class="text-decoration-none text-primary">Chưa nhận được email kích hoạt?</a>
                            </div>

                            <!-- Divider -->
                            <div class="position-relative my-4 text-center">
                                <hr class="text-secondary opacity-25">
                                <span
                                    class="position-absolute top-50 start-50 translate-middle bg-white px-3 small text-secondary">
                                    hoặc
                                </span>
                            </div>

                            <!-- Đăng nhập bằng Google / FPT Mail -->
                            <div class="d-grid gap-2">
                                <a href="${pageContext.request.contextPath}/auth/google"
                                    class="btn btn-outline-secondary google-auth-btn btn-sm py-2 d-flex align-items-center justify-content-center gap-2 rounded-3 text-secondary">
                                    <i class="bi bi-google text-danger"></i>
                                    <span class="small fw-medium">Đăng nhập bằng Google</span>
                                </a>
                            </div>

                            <!-- Footer Link Đăng ký -->
                            <div class="text-center mt-4 small">
                                <span class="text-secondary">Chưa có tài khoản?</span>
                                <a href="${pageContext.request.contextPath}/register"
                                    class="text-primary text-decoration-none fw-semibold ms-1">
                                    Đăng ký ngay
                                </a>
                            </div>

                            <!-- Tài khoản kiểm thử (Mocktest) -->
                            <div class="mt-4 pt-3 border-top">
                                <p class="text-muted small mb-2 fw-semibold">Tài khoản test (email:pass - role):</p>
                                <div class="bg-light p-2 rounded small text-secondary font-monospace" style="font-size: 12px; line-height: 1.7;">
                                    admin@lms.com:admin123 - ADMIN<br>
                                    manager@lms.com:manager123 - MANAGER<br>
                                    expert@lms.com:expert123 - EXPERT<br>
                                    student@lms.com:student123 - STUDENT
                                </div>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp" />

        <!-- Script Toggle Hiện/Ẩn mật khẩu -->
        <script>
            document.addEventListener('DOMContentLoaded', function () {
                const toggleBtn = document.getElementById('togglePassword');
                const passwordInput = document.getElementById('passwordInput');
                if (toggleBtn && passwordInput) {
                    toggleBtn.addEventListener('click', function () {
                        const isPassword = passwordInput.getAttribute('type') === 'password';
                        passwordInput.setAttribute('type', isPassword ? 'text' : 'password');
                        const icon = toggleBtn.querySelector('i');
                        if (icon) {
                            icon.classList.toggle('bi-eye');
                            icon.classList.toggle('bi-eye-slash');
                        }
                    });
                }
            });
        </script>
