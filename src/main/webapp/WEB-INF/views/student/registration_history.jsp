<%-- 
    Document   : registration_history
    Created on : Oct 18, 2026, 9:18:45 PM
    Author     : Hưng
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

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
                    <a href="${pageContext.request.contextPath}/student/home#recommended-courses">Khóa học</a>
                </li>
                <li class="breadcrumb-item active">Lịch sử đăng ký</li>
            </ol>
        </nav>

        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
            <div>
                <h1 class="checkout-title mb-1">Lịch sử đăng ký</h1>
                <p class="checkout-subtitle mb-0">Theo dõi trạng thái đăng ký và hoàn tất thanh toán còn dang dở.</p>
            </div>
            <a class="btn btn-primary btn-sm"
               href="${pageContext.request.contextPath}/student/home#recommended-courses">
                <i class="bi bi-plus-lg me-1"></i> Đăng ký khóa mới
            </a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger"><c:out value="${error}" /></div>
        </c:if>

        <div class="row g-3 mb-4">
            <div class="col-6 col-md-3">
                <div class="reg-stat-card">
                    <div>
                        <div class="reg-stat-label">Tổng</div>
                        <div class="reg-stat-value"><c:out value="${total}" /></div>
                    </div>
                    <div class="reg-stat-icon gray"><i class="bi bi-journal-text"></i></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="reg-stat-card">
                    <div>
                        <div class="reg-stat-label">Chờ thanh toán</div>
                        <div class="reg-stat-value" style="color:#ea580c"><c:out value="${pendingCount}" /></div>
                    </div>
                    <div class="reg-stat-icon amber"><i class="bi bi-clock-history"></i></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="reg-stat-card">
                    <div>
                        <div class="reg-stat-label">Đang học</div>
                        <div class="reg-stat-value" style="color:#2563eb"><c:out value="${activeCount}" /></div>
                    </div>
                    <div class="reg-stat-icon blue"><i class="bi bi-play-circle"></i></div>
                </div>
            </div>
            <div class="col-6 col-md-3">
                <div class="reg-stat-card">
                    <div>
                        <div class="reg-stat-label">Hoàn thành</div>
                        <div class="reg-stat-value" style="color:#16a34a"><c:out value="${completedCount}" /></div>
                    </div>
                    <div class="reg-stat-icon green"><i class="bi bi-check2-circle"></i></div>
                </div>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty registrations}">
                <div class="checkout-card reg-empty text-center">
                    <i class="bi bi-inbox d-block mb-3"></i>
                    <p class="text-muted mb-3">Bạn chưa có đăng ký khóa học nào.</p>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/student/home#recommended-courses">
                        Xem danh sách khóa học
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="checkout-card p-0 overflow-hidden reg-table-wrap">
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 align-middle reg-table">
                            <thead class="table-light">
                            <tr>
                                <th scope="col">#</th>
                                <th scope="col">Khóa học</th>
                                <th scope="col">Giảng viên</th>
                                <th scope="col">Học phí</th>
                                <th scope="col">Trạng thái</th>
                                <th scope="col">Ngày đăng ký</th>
                                <th scope="col" class="text-end">Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${registrations}" var="reg" varStatus="st">
                                <tr>
                                    <td class="text-muted"><c:out value="${st.index + 1}" /></td>
                                    <td>
                                        <span class="reg-course-title"><c:out value="${reg.courseTitle}" /></span>
                                        <div class="small text-muted mt-1">
                                            <c:out value="${reg.courseCategoryName}" />
                                            <span class="mx-1">·</span>
                                            Mã #<c:out value="${reg.registrationId}" />
                                        </div>
                                    </td>
                                    <td><c:out value="${reg.instructorName}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${reg.originalPrice == null || reg.originalPrice <= 0}">
                                                <span class="text-success fw-semibold">Miễn phí</span>
                                            </c:when>
                                            <c:otherwise>
                                                <strong><fmt:formatNumber value="${reg.originalPrice}" type="number" maxFractionDigits="0" /> đ</strong>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${reg.status == 'ACTIVE'}">
                                                <span class="reg-badge active"><i class="bi bi-dot"></i> Đang học</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'COMPLETED'}">
                                                <span class="reg-badge completed"><i class="bi bi-check-lg"></i> Hoàn thành</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'PENDING_PAYMENT'}">
                                                <span class="reg-badge pending"><i class="bi bi-hourglass-split"></i> Chờ thanh toán</span>
                                            </c:when>
                                            <c:when test="${reg.status == 'CANCELLED'}">
                                                <span class="reg-badge cancelled">Đã hủy</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="reg-badge cancelled"><c:out value="${reg.status}" /></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-nowrap text-secondary small">
                                        <c:if test="${reg.enrolledAt != null}">
                                            ${fn:replace(fn:substring(reg.enrolledAt, 0, 16), 'T', ' ')}
                                        </c:if>
                                    </td>
                                    <td>
                                        <div class="reg-actions">
                                            <a class="btn btn-sm btn-outline-secondary"
                                               href="${pageContext.request.contextPath}/courses/detail?id=${reg.courseId}">
                                                Chi tiết
                                            </a>
                                            <c:if test="${reg.status == 'PENDING_PAYMENT'}">
                                                <a class="btn btn-sm btn-primary"
                                                   href="${pageContext.request.contextPath}/courses/checkout?id=${reg.courseId}">
                                                    Thanh toán
                                                </a>
                                            </c:if>
                                            <c:if test="${reg.status == 'ACTIVE' || reg.status == 'COMPLETED'}">
                                                <a class="btn btn-sm btn-success"
                                                   href="${pageContext.request.contextPath}/student/my-courses">
                                                    Học
                                                </a>
                                            </c:if>
                                        </div>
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
