<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header class="admin-topbar">
    <div>
        <button class="btn btn-light border d-lg-none"
                type="button"
                id="sidebarToggle">
            <i class="fa-solid fa-bars"></i>
        </button>

        <span class="text-muted ms-2">Learning Management System</span>
    </div>

    <div class="d-flex align-items-center gap-2">
        <div class="admin-avatar">
            <i class="fa-solid fa-user-shield"></i>
        </div>
        <div class="d-none d-sm-block">
            <div class="fw-semibold">
                <c:choose>
                    <c:when test="${not empty sessionScope.user.fullName}">
                        <c:out value="${sessionScope.user.fullName}" />
                    </c:when>
                    <c:when test="${not empty sessionScope.account.email}">
                        <c:out value="${sessionScope.account.email}" />
                    </c:when>
                    <c:otherwise>Administrator</c:otherwise>
                </c:choose>
            </div>
            <small class="text-muted text-capitalize">
                <c:out value="${not empty sessionScope.user.role ? sessionScope.user.role.toLowerCase() : 'Admin'}" />
            </small>
        </div>
    </div>
</header>