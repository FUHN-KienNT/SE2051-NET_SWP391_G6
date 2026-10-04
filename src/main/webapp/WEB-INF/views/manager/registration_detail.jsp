<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Registration Detail - LMS" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">
    <h2>Registration Detail</h2>
    <p>Coming soon</p>

    <c:if test="${not empty error or empty registration}">
        <div class="alert alert-warning" role="alert">
            <c:choose>
                <c:when test="${not empty error}">
                    <c:out value="${error}" />
                </c:when>
                <c:otherwise>
                    Không tìm thấy đăng ký
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <c:if test="${not empty registration}">
        <p>ID: <c:out value="${registration.registrationId}" /></p>
        <p>Status: <c:out value="${registration.status}" /></p>
    </c:if>

    <p>
        <a href="${pageContext.request.contextPath}/manager/registrations">Quay lại</a>
    </p>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
