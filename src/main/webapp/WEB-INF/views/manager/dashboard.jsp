<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Manager Dashboard - LMS" />
    <jsp:param name="customCss" value="assets/css/student-home.css" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">

    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-2 mb-4">
        <div>
            <h2 class="h4 fw-bold mb-1">Manager Dashboard</h2>
            <p class="text-muted small mb-0">Quản lý đăng ký khóa học</p>
        </div>

    </div>

    <div class="row g-3 mb-4">
        <div class="col-6 col-lg-3">
            <div class="bg-white border rounded shadow-sm p-3">
                <div class="text-muted small">Tổng đăng ký</div>
                <div class="fs-4 fw-bold"><c:out value="${totalRegistrations}" /></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="bg-white border rounded shadow-sm p-3">
                <div class="text-muted small">Đã gửi</div>
                <div class="fs-4 fw-bold"><c:out value="${submittedCount}" /></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="bg-white border rounded shadow-sm p-3">
                <div class="text-muted small">Đã phê duyệt</div>
                <div class="fs-4 fw-bold"><c:out value="${approvedCount}" /></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="bg-white border rounded shadow-sm p-3">
                <div class="text-muted small">Đã thanh toán / Hủy</div>
                <div class="fs-4 fw-bold">
                    <c:out value="${paidCount}" /> / <c:out value="${cancelledCount}" />
                </div>
            </div>
        </div>
    </div>

  <%--  <div class="bg-white border rounded shadow-sm p-4 mb-4">
        <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Truy cập nhanh</h3>
        <div class="d-flex flex-wrap gap-2">
            <a href="${pageContext.request.contextPath}/manager/registrations/detail?id=1"
               class="btn btn-outline-primary">
                <i class="bi bi-person-vcard me-1"></i>Registration Detail
            </a>
            <%-- TODO: /manager/registrations khi có Registration List 
        </div>
    </div>   --%>

    <div class="table-responsive bg-white border rounded shadow-sm">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Học viên</th>
                    <th>Khóa học</th>
                    <th>Trạng thái</th>
                    <th>Ngày đăng ký</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty registrations}">
                        <tr>
                            <td colspan="6" class="text-center text-muted py-4">
                                Chưa có đăng ký nào.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="reg" items="${registrations}">
                            <tr>
                                <td><c:out value="${reg.registrationId}" /></td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${reg.studentFullName}" /></div>
                                    <div class="small text-muted"><c:out value="${reg.studentEmail}" /></div>
                                </td>
                                <td><c:out value="${reg.courseTitle}" /></td>
                                <td>
                                    <span class="badge text-bg-light border">
                                        <c:out value="${reg.status}" />
                                    </span>
                                </td>
                                <td class="small"><c:out value="${reg.enrolledAt}" /></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/manager/registrations/detail?id=${reg.registrationId}"
                                       class="btn btn-sm btn-outline-primary">
                                        Chi tiết
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
