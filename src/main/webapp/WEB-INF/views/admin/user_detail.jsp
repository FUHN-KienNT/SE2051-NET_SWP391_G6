<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>User Detail - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <style>
        .profile-header {
            display: flex;
            align-items: center;
            gap: 18px;
        }

        .profile-icon {
            width: 76px;
            height: 76px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            background: #e8f0fe;
            color: #3978bd;
            font-size: 30px;
        }

        .info-label {
            font-size: 13px;
            color: #6c757d;
            margin-bottom: 5px;
        }

        .form-label {
            font-size: 14px;
            font-weight: 600;
        }
    </style>
</head>

<body>
<div class="admin-wrapper d-flex">

    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">

        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <!-- Page heading -->
            <div class="page-heading">
                <div class="d-flex flex-wrap justify-content-between
                            align-items-center gap-2">

                    <div>
                        <h4>User Detail</h4>
                        <p>View and manage user account information.</p>
                    </div>

                    <a href="${pageContext.request.contextPath}/admin/users"
                       class="btn btn-outline-secondary btn-sm">
                        <i class="fa-solid fa-arrow-left me-1"></i>
                        Back to User List
                    </a>
                </div>
            </div>

            <!-- Notifications -->
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
                    <button type="button" class="btn-close"
                            data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                </div>
            </c:if>

            <c:if test="${not empty userDetail}">

                <!-- User summary -->
                <div class="admin-card mb-4">
                    <div class="admin-card-body">
                        <div class="profile-header">

                            <div class="profile-icon">
                                <i class="fa-solid fa-user"></i>
                            </div>

                            <div class="flex-grow-1">
                                <h5 class="fw-bold mb-1">
                                    <c:out value="${userDetail.fullName}"/>
                                </h5>

                                <p class="text-muted mb-2">
                                    <c:out value="${userDetail.email}"/>
                                </p>

                                <span class="badge text-bg-light border">
                                    <c:out value="${userDetail.roleName}"/>
                                </span>

                                <c:choose>
                                    <c:when test="${userDetail.status == 'ACTIVE'}">
                                        <span class="badge text-bg-success">
                                            Active
                                        </span>
                                    </c:when>
                                    <c:when test="${userDetail.status == 'LOCKED'}">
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
                            </div>

                            <div class="text-end d-none d-md-block">
                                <div class="info-label">User ID</div>
                                <div class="fw-bold">
                                    #${userDetail.userId}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Edit user -->
                <div class="admin-card">

                    <div class="admin-card-header">
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-user-pen me-2 text-primary"></i>
                            Account Information
                        </h6>
                    </div>

                    <div class="admin-card-body">

                        <form method="post"
                              action="${pageContext.request.contextPath}/admin/users">

                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="userId"
                                   value="${userDetail.userId}">

                            <div class="row g-4">

                                <!-- Full name -->
                                <div class="col-md-6">
                                    <label class="form-label" for="fullName">
                                        Full Name
                                        <span class="text-danger">*</span>
                                    </label>

                                    <input type="text"
                                           class="form-control"
                                           id="fullName"
                                           name="fullName"
                                           maxlength="100"
                                           required
                                           value="<c:out value='${userDetail.fullName}'/>">
                                </div>

                                <!-- Email -->
                                <div class="col-md-6">
                                    <label class="form-label" for="email">
                                        Email Address
                                        <span class="text-danger">*</span>
                                    </label>

                                    <input type="email"
                                           class="form-control"
                                           id="email"
                                           name="email"
                                           maxlength="255"
                                           required
                                           value="<c:out value='${userDetail.email}'/>">
                                </div>

                                <!-- Role -->
                                <div class="col-md-6">
                                    <label class="form-label" for="roleId">
                                        Role
                                        <span class="text-danger">*</span>
                                    </label>

                                    <select class="form-select"
                                            id="roleId"
                                            name="roleId"
                                            required>

                                        <option value="1"
                                            ${userDetail.roleId == 1
                                                ? 'selected' : ''}>
                                            Admin
                                        </option>

                                        <option value="2"
                                            ${userDetail.roleId == 2
                                                ? 'selected' : ''}>
                                            Manager
                                        </option>

                                        <option value="3"
                                            ${userDetail.roleId == 3
                                                ? 'selected' : ''}>
                                            Expert
                                        </option>

                                        <option value="4"
                                            ${userDetail.roleId == 4
                                                ? 'selected' : ''}>
                                            Student
                                        </option>
                                    </select>
                                </div>

                                <!-- Status -->
                                <div class="col-md-6">
                                    <label class="form-label" for="status">
                                        Account Status
                                        <span class="text-danger">*</span>
                                    </label>

                                    <select class="form-select"
                                            id="status"
                                            name="status"
                                            required>

                                        <option value="ACTIVE"
                                            ${userDetail.status == 'ACTIVE'
                                                ? 'selected' : ''}>
                                            Active
                                        </option>

                                        <option value="INACTIVE"
                                            ${userDetail.status == 'INACTIVE'
                                                ? 'selected' : ''}>
                                            Inactive
                                        </option>

                                        <option value="LOCKED"
                                            ${userDetail.status == 'LOCKED'
                                                ? 'selected' : ''}>
                                            Locked
                                        </option>
                                    </select>
                                </div>
                            </div>

                            <hr class="my-4">

                            <div class="d-flex justify-content-end gap-2">

                                <a href="${pageContext.request.contextPath}/admin/users"
                                   class="btn btn-light border">
                                    Cancel
                                </a>

                                <button type="submit" class="btn btn-primary">
                                    <i class="fa-solid fa-floppy-disk me-1"></i>
                                    Save Changes
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </c:if>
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
</script>

</body>
</html>