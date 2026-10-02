<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>

<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>User Management - LMS</title>

```
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
      rel="stylesheet">
<link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
      rel="stylesheet">

<link rel="stylesheet"
      href="${pageContext.request.contextPath}/assets/css/admin.css">
```

</head>
<body>

<div class="admin-wrapper d-flex">
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

```
<div class="admin-main">
    <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

    <main class="admin-content">

        <!-- Page heading -->
        <div class="page-heading d-flex flex-wrap justify-content-between
                    align-items-center gap-3">
            <div>
                <h4>User Management</h4>
                <p>Manage system accounts and user information.</p>
            </div>

            <a href="${pageContext.request.contextPath}/admin/users?action=create"
               class="btn btn-primary">
                <i class="fa-solid fa-plus me-1"></i>
                Create New User
            </a>
        </div>

        <!-- Notifications -->
        <c:if test="${param.created == '1'}">
            <div class="alert alert-success alert-dismissible fade show">
                User created successfully.
                <button type="button" class="btn-close"
                        data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="alert alert-danger">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <!-- User List Card -->
        <div class="admin-card">
            <div class="admin-card-header">
                <h6 class="fw-bold mb-0">User List</h6>
            </div>

            <div class="admin-card-body">

                <!-- Search and Filter -->
                <form method="post"
                      action="${pageContext.request.contextPath}/admin/users"
                      class="row g-2 mb-4">

                    <input type="hidden" name="action" value="search">

                    <!-- Search -->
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

                    <!-- Role -->
                    <div class="col-lg-3">
                        <select class="form-select" name="roleId">
                            <option value="">All Roles</option>

                            <c:forEach items="${roles}" var="role">
                                <option value="${role.roleId}"
                                    <c:if test="${roleId == role.roleId}">
                                        selected
                                    </c:if>>
                                    <c:out value="${role.roleName}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <!-- Status -->
                    <div class="col-lg-2">
                        <select class="form-select" name="status">
                            <option value="">All Status</option>

                            <option value="ACTIVE"
                                <c:if test="${status == 'ACTIVE'}">
                                    selected
                                </c:if>>
                                Active
                            </option>

                            <option value="INACTIVE"
                                <c:if test="${status == 'INACTIVE'}">
                                    selected
                                </c:if>>
                                Inactive
                            </option>

                            <option value="LOCKED"
                                <c:if test="${status == 'LOCKED'}">
                                    selected
                                </c:if>>
                                Locked
                            </option>
                        </select>
                    </div>

                    <!-- Buttons -->
                    <div class="col-lg-2 d-flex gap-2">
                        <button type="submit"
                                class="btn btn-primary flex-grow-1">
                            <i class="fa-solid fa-filter me-1"></i>
                            Filter
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/users"
                           class="btn btn-outline-secondary"
                           title="Reset filters">
                            <i class="fa-solid fa-rotate-left"></i>
                        </a>
                    </div>
                </form>

                <!-- User Table -->
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>ID</th>
                                <th>Full Name</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Status</th>
                                <th class="text-center">Action</th>
                            </tr>
                        </thead>

                        <tbody>
                            <c:forEach items="${users}" var="u">
                                <tr>
                                    <td>#${u.userId}</td>

                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <div class="admin-avatar">
                                                <i class="fa-solid fa-user"></i>
                                            </div>

                                            <span class="fw-semibold">
                                                <c:out value="${u.fullName}"/>
                                            </span>
                                        </div>
                                    </td>

                                    <td>
                                        <c:out value="${u.email}"/>
                                    </td>

                                    <td>
                                        <span class="badge text-bg-light border">
                                            <c:out value="${u.roleName}"/>
                                        </span>
                                    </td>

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

                                    <td class="text-center">
                                        <a class="btn btn-sm btn-outline-primary"
                                           href="${pageContext.request.contextPath}/admin/users?action=detail&id=${u.userId}">
                                            <i class="fa-solid fa-eye me-1"></i>
                                            Details
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>

                            <c:if test="${empty users}">
                                <tr>
                                    <td colspan="6"
                                        class="text-center text-muted py-4">
                                        No users found.
                                    </td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>

            </div>
        </div>
    </main>
</div>
```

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
</script>

</body>
</html>
