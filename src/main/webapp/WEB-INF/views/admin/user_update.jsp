
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Update User - LMS</title>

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
                    <h4>Update User</h4>
                    <p>ID, full name, email and phone number cannot be changed.</p>
                </div>

                <form method="post"
                      action="${pageContext.request.contextPath}/admin/users">
                    <input type="hidden" name="action" value="list">
                    <button type="submit" class="btn btn-outline-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i>
                        Back to User List
                    </button>
                </form>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-user-pen me-2"></i>
                        Account Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <form method="post" enctype="multipart/form-data" id="updateUserForm"
                          action="${pageContext.request.contextPath}/admin/users">

                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="userId" value="${user.userId}">

                        <div class="row g-4">

                            <!-- Avatar -->
                            <div class="col-md-3 text-center">
                                <img id="avatarPreview" alt="Avatar"
                                     class="rounded-circle border shadow-sm ${userDetail.hasAvatar ? '' : 'd-none'}"
                                     style="width:150px;height:150px;object-fit:cover;"
                                     src="<c:if test='${userDetail.hasAvatar}'>${pageContext.request.contextPath}/admin/users?action=avatar&amp;id=${user.userId}</c:if>">
                                <div id="avatarPlaceholder"
                                     class="rounded-circle border bg-light d-inline-flex align-items-center
                                            justify-content-center ${userDetail.hasAvatar ? 'd-none' : ''}"
                                     style="width:150px;height:150px;">
                                    <i class="fa-solid fa-user fa-4x text-secondary"></i>
                                </div>

                                <label for="avatar" class="btn btn-sm btn-outline-primary mt-3">
                                    <i class="fa-solid fa-upload me-1"></i> Change Avatar
                                </label>
                                <input type="file" id="avatar" name="avatar" class="d-none"
                                       accept="image/png,image/jpeg,image/gif,image/webp">
                                <div class="form-text">JPG, PNG, GIF, WEBP - max 2MB</div>
                            </div>

                            <div class="col-md-9">
                                <div class="row g-3">

                                    <!-- Read-only fields -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold">User ID</label>
                                        <input type="text" class="form-control bg-light"
                                               value="#${user.userId}" readonly disabled>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold">Full Name</label>
                                        <input type="text" class="form-control bg-light"
                                               value="<c:out value='${user.fullName}'/>" readonly disabled>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold">Email</label>
                                        <input type="email" class="form-control bg-light"
                                               value="<c:out value='${user.email}'/>" readonly disabled>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold">Phone Number</label>
                                        <input type="text" class="form-control bg-light"
                                               value="<c:out value='${user.phone}'/>" readonly disabled>
                                    </div>

                                    <!-- Editable: Address -->
                                    <div class="col-12">
                                        <label for="address" class="form-label fw-semibold">Address</label>
                                        <input type="text" class="form-control" id="address" name="address"
                                               maxlength="255"
                                               value="<c:out value='${user.address}'/>">
                                    </div>

                                    <!-- Editable: Role (radio) -->
                                    <div class="col-12">
                                        <label class="form-label fw-semibold d-block">
                                            Role <span class="text-danger">*</span>
                                        </label>
                                        <div class="d-flex flex-wrap gap-2">
                                            <c:forEach items="${roles}" var="role">
                                                <input type="radio" class="btn-check" name="roleId"
                                                       id="role${role.roleId}" value="${role.roleId}"
                                                       autocomplete="off" required
                                                       ${user.roleId == role.roleId ? 'checked' : ''}>
                                                <label class="btn btn-outline-primary" for="role${role.roleId}">
                                                    <c:out value="${role.roleName}"/>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </div>

                                    <!-- Editable: Note -->
                                    <div class="col-12">
                                        <label for="note" class="form-label fw-semibold">Note for User</label>
                                        <textarea class="form-control" id="note" name="note" rows="4"
                                                  placeholder="This note will be included in the notification email"><c:out value="${user.note}"/></textarea>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <hr class="my-4">

                        <div class="d-flex justify-content-end gap-2">
                            <button type="reset" class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-left me-1"></i>
                                Reset
                            </button>

                            <button type="submit" id="btnSaveUser" class="btn btn-primary">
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
<script>
    document.getElementById("avatar").addEventListener("change", function () {
        const file = this.files[0];
        if (!file) return;
        if (file.size > 2 * 1024 * 1024) {
            alert("Avatar must be at most 2MB.");
            this.value = "";
            return;
        }
        const preview = document.getElementById("avatarPreview");
        preview.src = URL.createObjectURL(file);
        preview.classList.remove("d-none");
        document.getElementById("avatarPlaceholder").classList.add("d-none");
    });
</script>
</body>
</html>
