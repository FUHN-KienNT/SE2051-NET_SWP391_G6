<%-- 
    Document   : registration_history
    Created on : Oct 18, 2026, 9:18:45 PM
    Author     : Hưng
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Lịch sử đăng ký - LMS" />
    <jsp:param name="customCss" value="assets/css/checkout.css" />
    <jsp:param name="activeNav" value="courses" />
    <jsp:param name="activeNav" value="registration-history" />
</jsp:include>

<main class="checkout-page flex-grow-1">
    <div class="container py-4 py-md-5">

        <nav class="mb-3" aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item">
                    <a href="${pageContext.request.contextPath}/courses">Khóa học</a>
                </li>
                <li class="breadcrumb-item active">Lịch sử đăng ký</li>
            </ol>
        </nav>

        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
            <h1 class="checkout-title mb-0">Lịch sử đăng ký</h1>
            <a class="btn btn-outline-primary btn-sm"
               href="${pageContext.request.contextPath}/courses">+ Đăng ký khóa mới</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger"><c:out value="${error}" /></div>
        </c:if>

        <!-- Stats -->
        <div class="row g-3 mb-4">
            <div class="col-6 col-md-3">
                <div class="checkout-card text-center py-3">
                    <div class="text-muted small">Tổng</div>
                    <div class="fs-4 fw-bold"><c:out value="${total}" /></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="checkout-card text-center py-3">
                    <div class="text-muted small">Chờ thanh toán</div>
                    <div class="fs-4 fw-bold text-warning"><c:out value="${pendingCount}" /></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="checkout-card text-center py-3">
                    <div class="text-muted small">Đang học (ACTIVE)</div>
                    <div class="fs-4 fw-bold text-primary"><c:out value="${activeCount}" /></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="checkout-card text-center py-3">
                    <div class="text-muted small">Hoàn thành</div>
                    <div class="fs-4 fw-bold text-success"><c:out value="${completedCount}" /></div>
                </div>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty registrations}">
                <div class="checkout-card text-center py-5">
                    <p class="text-muted mb-3">Bạn chưa có đăng ký khóa học nào.</p>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/courses">
                        Xem danh sách khóa học
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="checkout-card p-0 overflow-hidden">
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 align-middle">
                            <thead class="table-light">
                            <tr>
                                <th scope="col">#</th>
                                <th scope="col">Khóa học</th>
                                <th scope="col">Danh mục</th>
                                <th scope="col">Giảng viên</th>
                                <th scope="col">Học phí</th>
                                <th scope="col">Trạng thái</th>
                                <th scope="col">Ngày đăng ký</th>
                                <th scope="col"></th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${registrations}" var="reg" varStatus="st">
                                <tr>
                                    <td><c:out value="${st.index + 1}" /></td>
                                    <td>
                                        <strong><c:out value="${reg.courseTitle}" /></strong>
                                        <div class="small text-muted">ID: <c:out value="${reg.registrationId}" /></div>
                                    </td>
                                    <td><c:out value="${reg.courseCategoryName}" /></td>
                                    <td><c:out value="${reg.instructorName}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${reg.originalPrice == null || reg.originalPrice <= 0}">
                                                Miễn phí
                                            </c:when>
                                            <c:otherwise>
                                                <fmt:formatNumber value="${reg.originalPrice}" type="number" maxFractionDigits="0" /> đ
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${reg.status == 'ACTIVE'}">
                                                <span class="badge text-bg-primary">ACTIVE</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'COMPLETED'}">
                                                <span class="badge text-bg-success">COMPLETED</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'PENDING_PAYMENT'}">
                                                <span class="badge text-bg-warning">PENDING_PAYMENT</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'CANCELLED'}">
                                                <span class="badge text-bg-secondary">CANCELLED</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge text-bg-light text-dark"><c:out value="${reg.status}" /></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:if test="${reg.enrolledAt != null}">
                                            <c:out value="${reg.enrolledAt}" />
                                        </c:if>
                                    </td>
                                    <td class="text-end">
                                        <a class="btn btn-sm btn-outline-primary"
                                           href="${pageContext.request.contextPath}/courses/detail?id=${reg.courseId}">
                                            Chi tiết khóa
                                        </a>
                                        <c:if test="${reg.status == 'PENDING_PAYMENT'}">
                                            <a class="btn btn-sm btn-primary"
                                               href="${pageContext.request.contextPath}/courses/checkout?id=${reg.courseId}">
                                                Thanh toán
                                            </a>
                                        </c:if>
                                        <c:if test="${reg.status == 'ACTIVE' || reg.status == 'COMPLETED'}">
                                            <a class="btn btn-sm btn-outline-success"
                                               href="${pageContext.request.contextPath}/student/my-courses">
                                                Học
                                            </a>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />