
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>User Management - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <style>
        .btn-action-table {
            width: 94px;
            min-width: 94px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            white-space: nowrap;
            padding-left: 6px;
            padding-right: 6px;
        }
    </style>
</head>

<body>

<div class="admin-wrapper d-flex">

    <%-- Sidebar --%>
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">

        <%-- Topbar --%>
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <%-- Page heading --%>
            <div class="page-heading d-flex flex-wrap
                        justify-content-between align-items-center gap-3">

                <div>
                    <h4>User Management</h4>
                    <p>Manage system accounts and user information.</p>
                </div>

                <%-- Open create user form --%>
                <form method="post"
                      action="${pageContext.request.contextPath}/admin/users">
                      

                    <input type="hidden"
                           name="action"
                           value="createForm">

                    <button type="submit" class="btn btn-primary">
                        <i class="fa-solid fa-plus me-1"></i>
                        Create New User
                    </button>
                </form>
            </div>

            <%-- Success message --%>
            <c:if test="${created == true}">
                <div class="alert alert-success alert-dismissible fade show"
                     role="alert">

                    <i class="fa-solid fa-circle-check me-2"></i>
                    User created successfully.

                    <button type="button"
                            class="btn-close"
                            data-bs-dismiss="alert">
                    </button>
                </div>
            </c:if>

            <%-- Success message for update --%>
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty warningMessage}">
                <div class="alert alert-warning alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-triangle-exclamation me-2"></i>
                    <c:out value="${warningMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <%-- User list card --%>
            <div class="admin-card">

                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">User List</h6>
                </div>

                <div class="admin-card-body">

                    <%-- Search and filter --%>
                    <form id="searchForm" action="${pageContext.request.contextPath}/admin/users"
                          method="post"
                          class="row g-2 mb-4">

                        <input type="hidden"
                               name="action"
                               value="search">
                               
                        <input type="hidden"
                               name="page"
                               id="pageInput"
                               value="${currentPage != null ? currentPage : 1}">

                        <%-- Search by name or email --%>
                        <div class="col-lg-5">

                            <div class="input-group">

                                <span class="input-group-text bg-white">
                                    <i class="fa-solid fa-search text-muted"></i>
                                </span>

                                <input type="text"
                                       class="form-control"
                                       name="search"
                                       placeholder="Search by name or email"
                                       value="<c:out value='${search}'/>">
                            </div>
                        </div>

                        <%-- Role filter --%>
                        <div class="col-lg-3">

                            <select class="form-select" name="roleId">

                                <option value="">All Roles</option>

                                <c:forEach items="${roles}" var="role">

                                    <option value="${role.roleId}"
                                        ${roleId != null &&
                                          roleId == role.roleId
                                            ? 'selected' : ''}>

                                        <c:out value="${role.roleName}"/>

                                    </option>

                                </c:forEach>

                            </select>
                        </div>

                        <%-- Status filter --%>
                        <div class="col-lg-2">

                            <select class="form-select" name="status">

                                <option value="">All Status</option>

                                <option value="ACTIVE"
                                    ${status == 'ACTIVE'
                                        ? 'selected' : ''}>
                                    Active
                                </option>

                                <option value="INACTIVE"
                                    ${status == 'INACTIVE'
                                        ? 'selected' : ''}>
                                    Inactive
                                </option>

                                <option value="LOCKED"
                                    ${status == 'LOCKED'
                                        ? 'selected' : ''}>
                                    Locked
                                </option>

                            </select>
                        </div>

                        <%-- Filter and reset --%>
                        <div class="col-lg-2 d-flex gap-2">

                            <button type="submit"
                                    class="btn btn-primary flex-grow-1"
                                    onclick="document.getElementById('pageInput').value = 1;">
                                Filter
                            </button>

                            <button type="submit"
                                    form="resetFilterForm"
                                    class="btn btn-outline-secondary"
                                    title="Reset filters">

                                <i class="fa-solid fa-rotate-left"></i>

                            </button>
                        </div>

                    </form>

                    <%-- Reset form --%>
                    <form id="resetFilterForm"
                          action="${pageContext.request.contextPath}/admin/users"
                          method="post">

                        <input type="hidden"
                               name="action"
                               value="list">

                    </form>

                    <%-- User table --%>
                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead class="table-light">

                                <tr>
                                    <th>ID</th>
                                    <th>Full Name</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th class="text-center" style="width: 310px; min-width: 310px;">Action</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach items="${users}" var="u">

                                    <tr>

                                        <%-- User ID --%>
                                        <td>
                                            #<c:out value="${u.userId}"/>
                                        </td>

                                        <%-- Full name --%>
                                        <td>

                                            <div class="d-flex align-items-center gap-2">

                                                <c:choose>
                                                    <c:when test="${u.hasAvatar}">
                                                        <img src="${pageContext.request.contextPath}/admin/users?action=avatar&id=${u.userId}"
                                                             alt="avatar" class="rounded-circle"
                                                             style="width:36px;height:36px;object-fit:cover;">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="admin-avatar">
                                                            <i class="fa-solid fa-user"></i>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>

                                                <span class="fw-semibold">
                                                    <c:out value="${u.fullName}"/>
                                                </span>

                                            </div>

                                        </td>

                                        <%-- Email --%>
                                        <td>
                                            <c:out value="${u.email}"/>
                                        </td>

                                        <%-- Role --%>
                                        <td>

                                            <span class="badge text-bg-light border">
                                                <c:out value="${u.roleName}"/>
                                            </span>

                                        </td>

                                        <%-- Status --%>
                                        <td>

                                            <c:choose>

                                                <c:when test="${u.status == 'ACTIVE'}">
                                                    <span class="badge text-bg-success">
                                                        Active
                                                    </span>
                                                </c:when>

                                                <c:when test="${u.status == 'LOCKED'}">
                                                    <span class="badge text-bg-danger">
                                                        Locked
                                                    </span>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="badge text-bg-secondary">
                                                        Inactive
                                                    </span>
                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <%-- Actions: Details | Update | Active/Deactive --%>
                                        <td class="text-center" style="width: 310px; min-width: 310px;">

                                            <div class="d-inline-flex gap-1 flex-nowrap align-items-center justify-content-center">

                                                <form action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="detail">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <button type="submit" id="btnDetail${u.userId}"
                                                            class="btn btn-sm btn-outline-primary btn-action-table">
                                                        <i class="fa-solid fa-eye me-1"></i>Details
                                                    </button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="updateForm">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <button type="submit" id="btnUpdate${u.userId}"
                                                            class="btn btn-sm btn-outline-warning btn-action-table">
                                                        <i class="fa-solid fa-pen me-1"></i>Update
                                                    </button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block"
                                                      onsubmit="return confirm('${u.status == 'ACTIVE' ? 'Deactivate' : 'Activate'} this account?');">
                                                    <input type="hidden" name="action"
                                                           value="${u.status == 'ACTIVE' ? 'deactivate' : 'activate'}">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <%-- giữ bộ lọc và trang hiện tại --%>
                                                    <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                    <input type="hidden" name="roleId" value="${roleId}">
                                                    <input type="hidden" name="status" value="${status}">
                                                    <input type="hidden" name="page" value="${currentPage}">

                                                    <c:choose>
                                                        <c:when test="${u.status == 'ACTIVE'}">
                                                            <button type="submit" id="btnDeactivate${u.userId}"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table"
                                                                    ${u.userId == currentUserId ? 'disabled title="You cannot deactivate yourself"' : ''}>
                                                                <i class="fa-solid fa-user-slash me-1"></i>Deactive
                                                            </button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <button type="submit" id="btnActivate${u.userId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table">
                                                                <i class="fa-solid fa-user-check me-1"></i>Active
                                                            </button>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </form>

                                            </div>

                                        </td>

                                    </tr>

                                </c:forEach>

                                <%-- Empty result --%>
                                <c:if test="${empty users}">

                                    <tr>
                                        <td colspan="6"
                                            class="text-center text-muted py-4">

                                            <i class="fa-solid fa-user-slash me-2"></i>
                                            No users found.

                                        </td>
                                    </tr>

                                </c:if>

                            </tbody>

                        </table>

                    </div>

                    <%-- Pagination --%>
                    <c:if test="${totalPages > 1}">
                        <nav aria-label="Page navigation" class="mt-4">
                            <ul class="pagination justify-content-center">
                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link" href="#" onclick="goToPage(${currentPage - 1}); return false;">Prev</a>
                                </li>
                                
                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                                        <a class="page-link" href="#" onclick="goToPage(${i}); return false;">${i}</a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link" href="#" onclick="goToPage(${currentPage + 1}); return false;">Next</a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>

                </div>

            </div>

        </main>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js"></script>

<script>
    const toggle = document.getElementById("sidebarToggle");
    const sidebar = document.querySelector(".admin-sidebar");

    if (toggle && sidebar) {
        toggle.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }
    
    function goToPage(page) {
        document.getElementById('pageInput').value = page;
        document.getElementById('searchForm').submit();
    }
</script>

</body>
</html>

