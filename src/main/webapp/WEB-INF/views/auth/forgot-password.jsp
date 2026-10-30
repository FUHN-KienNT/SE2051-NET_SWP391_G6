<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quên mật khẩu - LMS" />
</jsp:include>

<main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-sm-10 col-md-8 col-lg-5 col-xl-4">
                <div class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 bg-white">
                    <div class="text-center mb-4">
                        <div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle text-primary rounded-circle mb-3"
                            style="width: 60px; height: 60px;">
                            <i class="bi bi-key-fill fs-2 text-primary"></i>
                        </div>
                        <h3 class="fw-bold mb-1">Quên mật khẩu</h3>
                        <p class="text-secondary small">Nhập email đã đăng ký để nhận mã đặt lại mật khẩu.</p>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center py-2 px-3 small rounded-3" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2 flex-shrink-0"></i>
                            <div><c:out value="${error}" /></div>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>

                    <c:if test="${not empty message}">
                        <div class="alert alert-success alert-dismissible fade show d-flex align-items-center py-2 px-3 small rounded-3" role="alert">
                            <i class="bi bi-check-circle-fill me-2 flex-shrink-0"></i>
                            <div><c:out value="${message}" /></div>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/forgot-password">
                        <div class="mb-3">
                            <label for="emailInput" class="form-label small fw-semibold">Địa chỉ Email</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light text-muted border-end-0">
                                    <i class="bi bi-envelope"></i>
                                </span>
                                <input type="email" class="form-control border-start-0 ps-1" id="emailInput"
                                    name="txtEmail" placeholder="name@example.com" value="<c:out value='${email}' />" required autofocus>
                            </div>
                        </div>

                        <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold rounded-3 shadow-sm mb-3">
                            Gửi mã
                        </button>

                        <div class="text-center">
                            <a href="${pageContext.request.contextPath}/login" class="small text-decoration-none text-primary">
                                <i class="bi bi-arrow-left me-1"></i> Quay lại Đăng nhập
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
