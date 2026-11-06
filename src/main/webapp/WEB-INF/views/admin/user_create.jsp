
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
                          enctype="multipart/form-data"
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

                            <!-- Auto-generated Password -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">
                                    Password
                                </label>

                                <div class="input-group">
                                    <span class="input-group-text bg-light text-muted">
                                        <i class="fa-solid fa-key"></i>
                                    </span>
                                    <input type="text"
                                           class="form-control bg-light text-muted"
                                           value="Hệ thống tự động sinh ngẫu nhiên"
                                           readonly disabled>
                                </div>

                                <div class="form-text text-primary">
                                    <i class="fa-solid fa-circle-info me-1"></i>
                                    Mật khẩu ngẫu nhiên an toàn sẽ được hệ thống tự động sinh và gửi đến email của người dùng.
                                </div>
                            </div>

                            <!-- Phone -->
                            <div class="col-md-6">
                                <label for="phone" class="form-label fw-semibold">Phone Number</label>
                                <input type="tel" class="form-control" id="phone" name="phone"
                                       value="<c:out value='${param.phone}'/>"
                                       placeholder="0xxxxxxxxx" pattern="0[0-9]{9,10}" maxlength="11">
                            </div>

                            <!-- Address -->
                            <div class="col-md-6">
                                <label for="address" class="form-label fw-semibold">Address</label>
                                <input type="text" class="form-control" id="address" name="address"
                                       value="<c:out value='${param.address}'/>"
                                       placeholder="Enter address" maxlength="255">
                            </div>

                            <!-- Avatar -->
                            <div class="col-md-6">
                                <label for="avatar" class="form-label fw-semibold">Avatar</label>
                                <input type="file" class="form-control" id="avatar" name="avatar"
                                       accept="image/png,image/jpeg,image/gif,image/webp">
                                <div class="form-text">JPG, PNG, GIF, WEBP - max 2MB</div>
                            </div>

                            <!-- Note -->
                            <div class="col-12">
                                <label for="note" class="form-label fw-semibold">Note for User</label>
                                <textarea class="form-control" id="note" name="note" rows="3"
                                          placeholder="Optional note"><c:out value="${param.note}"/></textarea>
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