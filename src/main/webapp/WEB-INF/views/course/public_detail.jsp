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

    <c:if test="${not empty error}">
        <div class="alert alert-warning" role="alert">
            <c:out value="${error}" />
        </div>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-primary btn-sm">
            Quay lại danh sách
        </a>
    </c:if>

    <c:if test="${empty error and not empty course}">
        <h2 class="h4 fw-bold mb-3">
            <c:out value="${course.title}" />
        </h2>
        <p class="text-muted small mb-2">
            Danh mục:
            <c:out value="${course.categoryName}" />
            &nbsp;|&nbsp; Status:
            <c:out value="${course.status}" />
        </p>
        <p class="mb-3">
            <c:out value="${course.description}" />
        </p>
        <ul class="list-unstyled small text-muted mb-4">
            <li>Số bài học: <c:out value="${course.lessonCount}" /></li>
            <li>Học viên: <c:out value="${course.studentCount}" /></li>
            <li>Ngày tạo: <c:out value="${course.createdDate}" /></li>
        </ul>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-secondary btn-sm">
            Quay lại danh sách
        </a>
        <%-- TODO Course Checkout --%>
        <a href="#" class="btn btn-primary btn-sm ms-2">Đăng ký khóa học</a>
    </c:if>

    <c:if test="${empty error and empty course}">
        <p class="text-muted">Course Detail – Coming soon</p>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-primary btn-sm">
            Quay lại danh sách
        </a>
    </c:if>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />