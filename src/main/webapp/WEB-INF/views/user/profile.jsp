<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hồ sơ cá nhân - LMS" />
</jsp:include>

<main class="flex-grow-1 bg-light py-4 py-md-5">
    <div class="container" style="max-width: 1040px;">
        <div class="mb-4">
            <p class="text-primary text-uppercase fw-semibold small mb-2">Tài khoản của bạn</p>
            <h1 class="h2 fw-bold mb-2">Hồ sơ cá nhân</h1>
            <p class="text-secondary mb-0">Thông tin tài khoản và tổng quan hành trình học tập của bạn.</p>
        </div>

        <section class="card border-0 shadow-sm rounded-4 mb-4" aria-label="Thông tin cá nhân">
            <div class="card-body p-4 p-md-5">
                <div class="d-flex flex-column flex-sm-row align-items-sm-center gap-3">
                    <div class="rounded-circle bg-primary-subtle text-primary d-flex align-items-center justify-content-center fw-bold flex-shrink-0"
                         style="width: 76px; height: 76px; font-size: 2rem;" aria-hidden="true">
                        <c:choose>
                            <c:when test="${not empty profile.fullName}">
                                <c:out value="${profile.fullName.substring(0, 1).toUpperCase()}" />
                            </c:when>
                            <c:otherwise>U</c:otherwise>
                        </c:choose>
                    </div>
                    <div class="min-w-0">
                        <h2 class="h3 fw-bold mb-1"><c:out value="${profile.fullName}" /></h2>
                        <div class="text-secondary"><i class="bi bi-envelope me-2"></i><c:out value="${profile.email}" /></div>
                    </div>
                    <span class="badge rounded-pill text-bg-primary-subtle text-primary border ms-sm-auto px-3 py-2">
                        <i class="bi bi-mortarboard me-1"></i><c:out value="${currentUser.roleName}" />
                    </span>
                </div>

                <hr class="my-4">

                <div class="row g-3">
                    <div class="col-12 col-md-6">
                        <div class="rounded-3 bg-light p-3 h-100">
                            <div class="small text-secondary mb-1"><i class="bi bi-calendar3 me-2"></i>Ngày tham gia</div>
                            <div class="fw-semibold">
                                <c:choose>
                                    <c:when test="${not empty profile.createdAt}">
                                        <fmt:formatDate value="${profile.createdAt}" pattern="dd/MM/yyyy" />
                                    </c:when>
                                    <c:otherwise>Chưa có dữ liệu</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                    <div class="col-12 col-md-6">
                        <div class="rounded-3 bg-light p-3 h-100">
                            <div class="small text-secondary mb-1"><i class="bi bi-person-check me-2"></i>Trạng thái tài khoản</div>
                            <div class="fw-semibold text-success">Đang hoạt động</div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="row g-3 mb-4" aria-label="Thống kê khóa học">
            <div class="col-12 col-md-6">
                <div class="card border-0 shadow-sm rounded-4 h-100">
                    <div class="card-body p-4 d-flex align-items-center gap-3">
                        <div class="rounded-3 bg-primary-subtle text-primary d-flex align-items-center justify-content-center flex-shrink-0"
                             style="width: 54px; height: 54px;">
                            <i class="bi bi-journal-bookmark fs-4"></i>
                        </div>
                        <div>
                            <div class="small text-secondary">Khóa học đã đăng ký</div>
                            <div class="fs-3 fw-bold"><c:out value="${profile.registeredCourseCount}" /></div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-12 col-md-6">
                <div class="card border-0 shadow-sm rounded-4 h-100">
                    <div class="card-body p-4 d-flex align-items-center gap-3">
                        <div class="rounded-3 bg-success-subtle text-success d-flex align-items-center justify-content-center flex-shrink-0"
                             style="width: 54px; height: 54px;">
                            <i class="bi bi-patch-check fs-4"></i>
                        </div>
                        <div>
                            <div class="small text-secondary">Khóa học đã hoàn thành</div>
                            <div class="fs-3 fw-bold"><c:out value="${profile.completedCourseCount}" /></div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <div class="d-flex flex-wrap gap-2">
            <c:if test="${currentUser.role == 'STUDENT'}">
                <a class="btn btn-primary rounded-3 px-4" href="${pageContext.request.contextPath}/my-courses">
                    <i class="bi bi-journal-bookmark me-2"></i>Xem khóa học của tôi
                </a>
            </c:if>
            <a class="btn btn-outline-secondary rounded-3 px-4" href="${pageContext.request.contextPath}/change-password">
                <i class="bi bi-key me-2"></i>Đổi mật khẩu
            </a>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
