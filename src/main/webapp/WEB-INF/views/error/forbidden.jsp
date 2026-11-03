<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Không có quyền truy cập - LMS" />
</jsp:include>

<main class="flex-grow-1 d-flex align-items-center justify-content-center py-5 bg-light">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-md-9 col-lg-7 col-xl-6">
                <section class="card border-0 shadow-sm rounded-4 p-4 p-sm-5 text-center">
                    <div class="d-inline-flex align-items-center justify-content-center bg-warning-subtle text-warning-emphasis rounded-circle mx-auto mb-4"
                         style="width: 76px; height: 76px;">
                        <i class="bi bi-shield-lock-fill fs-1"></i>
                    </div>
                    <p class="display-1 fw-bold text-warning mb-0">403</p>
                    <h1 class="h3 fw-bold mb-3">Bạn không có quyền truy cập</h1>
                    <p class="text-secondary mb-4">
                        Tài khoản hiện tại không được phép xem trang này.
                        Nếu bạn cần quyền truy cập, vui lòng liên hệ quản trị viên.
                    </p>
                    <div class="d-flex flex-column flex-sm-row justify-content-center gap-2">
                        <button type="button" class="btn btn-outline-secondary px-4" onclick="history.back()">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại
                        </button>
                        <a class="btn btn-primary px-4" href="${pageContext.request.contextPath}/home">
                            <i class="bi bi-house-door me-1"></i> Về trang chủ
                        </a>
                    </div>
                </section>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
