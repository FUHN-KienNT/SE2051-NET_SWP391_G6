<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!-- Header -->
        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Đăng Ký - LMS" />
        </jsp:include>

        <main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
            <div class="container">
                <div class="row justify-content-center">
                    <div class="col-12 col-sm-10 col-md-8 col-lg-7 col-xl-6">

                        <!-- Card Login -->
                        <div class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 bg-white">
                            <div class="text-center mb-4">
                                <div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle text-primary rounded-circle mb-3"
                                    style="width: 60px; height: 60px;">
                                    <i class="bi bi-mortarboard-fill fs-2 text-primary"></i>
                                </div>
                                <h3 class="fw-bold mb-1">Đăng Ký</h3>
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

                            
                            <form method="post" action="${pageContext.request.contextPath}/register">
                                <!-- Hàng 1: Họ tên và Email (2 cột) -->
                                <div class="row">
                                    <div class="col-md-6 mb-3">
                                        <label for="nameInput" class="form-label small fw-semibold">Họ Tên</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted border-end-0">
                                                <i class="bi bi-person"></i>
                                            </span>
                                            <input type="text" class="form-control border-start-0 ps-1" id="nameInput"
                                                name="txtName" placeholder="Nguyen Van A"
                                                value="<c:out value='${not empty userDTO ? userDTO.fullName : param.txtName}' />" required autofocus>
                                        </div>
                                        <c:if test="${not empty errors.nameError}">
                                            <div class="invalid-feedback d-block"><c:out value="${errors.nameError}" /></div>
                                        </c:if>
                                    </div>

                                    <div class="col-md-6 mb-3">
                                        <label for="emailInput" class="form-label small fw-semibold">Địa chỉ Email</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted border-end-0">
                                                <i class="bi bi-envelope"></i>
                                            </span>
                                            <input type="email" class="form-control border-start-0 ps-1" id="emailInput"
                                                name="txtEmail" placeholder="name@example.com"
                                                value="<c:out value='${not empty userDTO ? userDTO.email : param.txtEmail}' />" required>
                                        </div>
                                        <c:if test="${not empty errors.emailError}">
                                            <div class="invalid-feedback d-block"><c:out value="${errors.emailError}" /></div>
                                        </c:if>
                                    </div>
                                </div>

                                
                                <div class="row">
                                    <div class="col-md-6 mb-3">
                                        <label for="passwordInput" class="form-label small fw-semibold">Mật khẩu</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted border-end-0">
                                                <i class="bi bi-lock"></i>
                                            </span>
                                            <input type="password" class="form-control border-start-0 border-end-0 ps-1"
                                                id="passwordInput" name="txtPassword" placeholder="Nhập mật khẩu"
                                                autocomplete="new-password" minlength="8" required>
                                            <button class="btn btn-light border border-start-0 text-muted" type="button"
                                                id="togglePassword" title="Ẩn/Hiện mật khẩu">
                                                <i class="bi bi-eye"></i>
                                            </button>
                                        </div>
                                        <c:if test="${not empty errors.passwordError}">
                                            <div class="invalid-feedback d-block"><c:out value="${errors.passwordError}" /></div>
                                        </c:if>
                                    </div>

                                    <div class="col-md-6 mb-3">
                                        <label for="confirmPasswordInput" class="form-label small fw-semibold">Xác nhận mật khẩu</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted border-end-0">
                                                <i class="bi bi-shield-check"></i>
                                            </span>
                                            <input type="password" class="form-control border-start-0 border-end-0 ps-1"
                                                id="confirmPasswordInput" name="txtConfirmPassword" placeholder="Nhập lại mật khẩu"
                                                autocomplete="new-password" minlength="8" required>
                                            <button class="btn btn-light border border-start-0 text-muted" type="button"
                                                id="toggleConfirmPassword" title="Ẩn/Hiện mật khẩu">
                                                <i class="bi bi-eye"></i>
                                            </button>
                                        </div>
                                        <c:if test="${not empty errors.confirmPasswordError}">
                                            <div class="invalid-feedback d-block"><c:out value="${errors.confirmPasswordError}" /></div>
                                        </c:if>
                                    </div>
                                </div>

                                <!-- Đồng ý điều khoản -->
                                <div class="form-check mb-4">
                                    <input class="form-check-input" type="checkbox" name="agreeTerms" id="agreeTerms"
                                        <c:if test="${not empty userDTO and userDTO.agreeTerms}">checked</c:if> required>
                                    <label class="form-check-label small text-secondary" for="agreeTerms">
                                        Tôi đồng ý với <a href="#" class="text-primary text-decoration-none">Điều khoản sử dụng</a> và <a href="#" class="text-primary text-decoration-none">Chính sách</a>
                                    </label>
                                    <c:if test="${not empty errors.termsError}">
                                        <div class="invalid-feedback d-block"><c:out value="${errors.termsError}" /></div>
                                    </c:if>
                                </div>

                                <!-- Nút Submit -->
                                <button type="submit"
                                    class="btn btn-primary w-100 py-2 fw-semibold rounded-3 shadow-sm d-flex align-items-center justify-content-center gap-2">
                                    <span>Đăng Ký Tài Khoản</span>
                                    <i class="bi bi-person-plus-fill"></i>
                                </button>
                            </form>

                            <!-- Divider -->
                            <div class="position-relative my-4 text-center">
                                <hr class="text-secondary opacity-25">
                                <span
                                    class="position-absolute top-50 start-50 translate-middle bg-white px-3 small text-secondary">
                                    hoặc
                                </span>
                            </div>

                            <!-- Đăng nhập bằng Google -->
                            <div class="d-grid gap-2">
                                <a href="${pageContext.request.contextPath}/auth/google"
                                    class="btn btn-outline-secondary google-auth-btn btn-sm py-2 d-flex align-items-center justify-content-center gap-2 rounded-3 text-secondary">
                                    <i class="bi bi-google text-danger"></i>
                                    <span class="small fw-medium">Đăng ký bằng Google</span>
                                </a>
                            </div>

                            <!-- Footer Link Đã có tài khoản -->
                            <div class="text-center mt-4 small">
                                <span class="text-secondary">Đã có tài khoản?</span>
                                <a href="${pageContext.request.contextPath}/login"
                                    class="text-primary text-decoration-none fw-semibold ms-1">
                                    Đăng nhập ngay
                                </a>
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
                function setupPasswordToggle(btnId, inputId) {
                    const toggleBtn = document.getElementById(btnId);
                    const input = document.getElementById(inputId);
                    if (toggleBtn && input) {
                        toggleBtn.addEventListener('click', function () {
                            const isPassword = input.getAttribute('type') === 'password';
                            input.setAttribute('type', isPassword ? 'text' : 'password');
                            const icon = toggleBtn.querySelector('i');
                            if (icon) {
                                icon.classList.toggle('bi-eye');
                                icon.classList.toggle('bi-eye-slash');
                            }
                        });
                    }
                }
                setupPasswordToggle('togglePassword', 'passwordInput');
                setupPasswordToggle('toggleConfirmPassword', 'confirmPasswordInput');
            });
        </script>
