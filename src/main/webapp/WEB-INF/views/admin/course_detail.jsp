<%-- 
    Document   : public_detail
    Created on : Oct 4, 2026, 2:25:43 PM
    Author     : Hưng
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Course Detail - LMS" />
    <jsp:param name="customCss" value="assets/css/student-home.css" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">

    <%-- Quay lại list --%>
    <div class="mb-3">
        
        <a href="${pageContext.request.contextPath}/courses"
           class="text-decoration-none small text-muted">
            <i class="bi bi-arrow-left me-1"></i>Quay lại danh sách khóa học
        </a>
    </div>

    <%-- Không tìm thấy / lỗi --%>
    <c:if test="${not empty error or empty course}">
        <div class="alert alert-warning d-flex align-items-center gap-2" role="alert">
            <i class="bi bi-exclamation-triangle"></i>
            <span>
                <c:choose>
                    <c:when test="${not empty error}">
                        <c:out value="${error}" />
                    </c:when>
                    <c:otherwise>
                        Không tìm thấy khóa học.
                    </c:otherwise>
                </c:choose>
            </span>
        </div>
        <a href="${pageContext.request.contextPath}/courses"
           class="btn btn-outline-primary btn-sm">
            Về Public Course List
        </a>
    </c:if>

    <%-- Có course --%>
    <c:if test="${empty error and not empty course}">
        <div class="row g-4">

            <%-- Cột trái: thumbnail --%>
            <div class="col-12 col-md-4">
                <div class="bg-white border rounded shadow-sm overflow-hidden">
                    <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                         alt="<c:out value='${course.title}'/>"
                         class="w-100"
                         style="height: 220px; object-fit: cover;"
                         onerror="this.onerror=null; this.src='https://placehold.co/640x360/1e293b/64748b?text=LMS';">
                </div>
            </div>

            <%-- Cột phải: thông tin --%>
            <div class="col-12 col-md-8">
                <div class="bg-white border rounded shadow-sm p-4 h-100 d-flex flex-column">

                    <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                        <span class="badge text-bg-light border">
                            <c:out value="${course.categoryName}" />
                        </span>
                        <span class="badge text-bg-success">
                            <c:out value="${course.status}" />
                        </span>
                    </div>

                    <h1 class="h3 fw-bold mb-3">
                        <c:out value="${course.title}" />
                    </h1>

                    <p class="text-muted mb-4">
                        <c:choose>
                            <c:when test="${not empty course.description}">
                                <c:out value="${course.description}" />
                            </c:when>
                            <c:otherwise>
                                Chưa có mô tả cho khóa học này.
                            </c:otherwise>
                        </c:choose>
                    </p>

                    <div class="row g-3 mb-4 small">
                        <div class="col-6 col-lg-3">
                            <div class="text-muted">Bài học</div>
                            <div class="fw-semibold">
                                <i class="bi bi-journal-text me-1"></i>
                                <c:out value="${course.lessonCount}" />
                            </div>
                        </div>
                        <div class="col-6 col-lg-3">
                            <div class="text-muted">Học viên</div>
                            <div class="fw-semibold">
                                <i class="bi bi-people me-1"></i>
                                <c:out value="${course.studentCount}" />
                            </div>
                        </div>
                        <div class="col-6 col-lg-3">
                            <div class="text-muted">Ngày tạo</div>
                            <div class="fw-semibold">
                                <i class="bi bi-calendar3 me-1"></i>
                                <c:out value="${course.createdDate}" />
                            </div>
                        </div>
                        <div class="col-6 col-lg-3">
                            <div class="text-muted">Giảng viên</div>
                            <div class="fw-semibold">
                                <i class="bi bi-person me-1"></i>
                                <c:choose>
                                    <c:when test="${not empty course.instructorName}">
                                        <c:out value="${course.instructorName}" />
                                    </c:when>
                                    <c:otherwise>
                                        —
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>

                    <div class="mt-auto d-flex flex-wrap gap-2">
                        <%-- TODO Course Checkout – Hưng --%>
                        <a href="#" class="btn btn-primary">
                            <i class="bi bi-cart-plus me-1"></i>Đăng ký khóa học
                        </a>
                        <a href="${pageContext.request.contextPath}/courses"
                           class="btn btn-outline-secondary">
                            Quay lại danh sách
                        </a>
                    </div>

                </div>
            </div>
        </div>
    </c:if>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />