```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>User Detail - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <!-- Page heading -->
            <div class="page-heading d-flex justify-content-between
                        align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4>User Detail</h4>
                    <p>Edit user account information.</p>
                </div>

                <form method="post"
                      action="${pageContext.request.contextPath}/admin/users">
                    <input type="hidden" name="action" value="list">
                    <button type="submit"
                            class="btn btn-outline-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i>
                        Back to User List
                    </button>
                </form>
            </div>

            <!-- Error message -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger">
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <c:if test="${not empty success}">
                <div class="alert alert-success">
                    <c:out value="${success}"/>
                </div>
            </c:if>

            <!-- User detail form -->
            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-user-pen me-2"></i>
                        Account Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/users">

                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="userId"
                               value="${user.userId}">

                        <div class="row g-4">

                            <!-- User ID -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">
                                    User ID
                                </label>
                                <input type="text"
                                       class="form-control"
                                       value="#${user.userId}"
                                       readonly>
                            </div>

                            <!-- Full Name -->
                            <div class="col-md-6">
                                <label for="fullName"
                                       class="form-label fw-semibold">
                                    Full Name
                                </label>
                                <input type="text"
                                       class="form-control"
                                       id="fullName"
                                       name="fullName"
                                       value="<c:out value='${user.fullName}'/>"
                                       required>
                            </div>

                            <!-- Email -->
                            <div class="col-md-6">
                                <label for="email"
                                       class="form-label fw-semibold">
                                    Email
                                </label>
                                <input type="email"
                                       class="form-control"
                                       id="email"
                                       name="email"
                                       value="<c:out value='${user.email}'/>"
                                       required>
                            </div>

                            <!-- Role -->
                            <div class="col-md-6">
                                <label for="roleId"
                                       class="form-label fw-semibold">
                                    Role
                                </label>

                                <select class="form-select"
                                        id="roleId"
                                        name="roleId"
                                        required>
                                    <option value="">Select Role</option>

                                    <c:forEach items="${roles}" var="role">
                                        <option value="${role.roleId}"
                                            ${user.roleId == role.roleId
                                                ? 'selected="selected"' : ''}>
                                            <c:out value="${role.roleName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Status -->
                            <div class="col-md-6">
                                <label for="status"
                                       class="form-label fw-semibold">
                                    Account Status
                                </label>

                                <select class="form-select"
                                        id="status"
                                        name="status"
                                        required>
                                    <option value="ACTIVE"
                                        ${user.status == 'ACTIVE'
                                            ? 'selected="selected"' : ''}>
                                        Active
                                    </option>

                                    <option value="INACTIVE"
                                        ${user.status == 'INACTIVE'
                                            ? 'selected="selected"' : ''}>
                                        Inactive
                                    </option>

                                    <option value="LOCKED"
                                        ${user.status == 'LOCKED'
                                            ? 'selected="selected"' : ''}>
                                        Locked
                                    </option>
                                </select>
                            </div>
                        </div>

                        <hr class="my-4">

                        <div class="d-flex justify-content-end gap-2">
                            <button type="reset"
                                    class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-left me-1"></i>
                                Reset
                            </button>

                            <button type="submit"
                                    class="btn btn-primary">
                                <i class="fa-solid fa-floppy-disk me-1"></i>
                                Save Changes
                            </button>
                        </div>
                    </form>
                </div>
            </div>

        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```
