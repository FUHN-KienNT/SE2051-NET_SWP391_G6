
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Create New User - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">

    <!-- Sidebar -->
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">

        <!-- Topbar -->
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <!-- Page heading -->
            <div class="page-heading d-flex flex-wrap
                        justify-content-between align-items-center gap-3">

                <div>
                    <h4>Create New User</h4>
                    <p>Create a new account in the LMS.</p>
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
                <div class="alert alert-danger alert-dismissible fade show"
                     role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${error}"/>

                    <button type="button"
                            class="btn-close"
                            data-bs-dismiss="alert"
                            aria-label="Close">
                    </button>
                </div>
            </c:if>

            <!-- Create form -->
            <div class="admin-card">

                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-user-plus me-2 text-primary"></i>
                        User Information
                    </h6>
                </div>

                <div class="admin-card-body">

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/users"
                          id="createUserForm">

                        <input type="hidden"
                               name="action"
                               value="create">

                        <div class="row g-4">

                            <!-- Full Name -->
                            <div class="col-md-6">
                                <label for="fullName"
                                       class="form-label fw-semibold">
                                    Full Name
                                    <span class="text-danger">*</span>
                                </label>

                                <input type="text"
                                       class="form-control"
                                       id="fullName"
                                       name="fullName"
                                       value="<c:out value='${param.fullName}'/>"
                                       placeholder="Enter full name"
                                       maxlength="100"
                                       required>
                            </div>

                            <!-- Email -->
                            <div class="col-md-6">
                                <label for="email"
                                       class="form-label fw-semibold">
                                    Email
                                    <span class="text-danger">*</span>
                                </label>

                                <input type="email"
                                       class="form-control"
                                       id="email"
                                       name="email"
                                       value="<c:out value='${param.email}'/>"
                                       placeholder="example@lms.com"
                                       maxlength="255"
                                       required>
                            </div>

                            <!-- Password -->
                            <div class="col-md-6">
                                <label for="password"
                                       class="form-label fw-semibold">
                                    Password
                                    <span class="text-danger">*</span>
                                </label>

                                <input type="password"
                                       class="form-control"
                                       id="password"
                                       name="password"
                                       placeholder="Enter password"
                                       required>

                                <div class="form-text">
                                    Enter the initial password for this account.
                                </div>
                            </div>

                            <!-- Role -->
                            <div class="col-md-6">
                                <label for="roleId"
                                       class="form-label fw-semibold">
                                    Role
                                    <span class="text-danger">*</span>
                                </label>

                                <select class="form-select"
                                        id="roleId"
                                        name="roleId"
                                        required>

                                    <option value="">
                                        -- Select Role --
                                    </option>

                                    <c:forEach items="${roles}" var="role">
                                        <option value="${role.roleId}"
                                            ${param.roleId == role.roleId
                                                ? 'selected' : ''}>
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
                                    <span class="text-danger">*</span>
                                </label>

                                <select class="form-select"
                                        id="status"
                                        name="status"
                                        required>

                                    <option value="ACTIVE"
                                        ${empty param.status
                                            || param.status == 'ACTIVE'
                                            ? 'selected' : ''}>
                                        Active
                                    </option>

                                    <option value="INACTIVE"
                                        ${param.status == 'INACTIVE'
                                            ? 'selected' : ''}>
                                        Inactive
                                    </option>

                                    <option value="LOCKED"
                                        ${param.status == 'LOCKED'
                                            ? 'selected' : ''}>
                                        Locked
                                    </option>
                                </select>
                            </div>

                        </div>

                        <hr class="my-4">

                        <!-- Buttons -->
                        <div class="d-flex justify-content-end gap-2">

                            <button type="reset"
                                    class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-left me-1"></i>
                                Reset
                            </button>

                            <button type="submit"
                                    class="btn btn-primary">
                                <i class="fa-solid fa-floppy-disk me-1"></i>
                                Create User
                            </button>

                        </div>

                    </form>
                </div>
            </div>

        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js">
</script>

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