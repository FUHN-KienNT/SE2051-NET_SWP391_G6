<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Account Information - LMS Administration</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css">

    <style>
        .profile-avatar-container {
            position: relative;
            display: inline-block;
        }
        .profile-avatar-img {
            width: 160px;
            height: 160px;
            object-fit: cover;
            border-radius: 50%;
            border: 4px solid #fff;
            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
        }
        .profile-avatar-placeholder {
            width: 160px;
            height: 160px;
            border-radius: 50%;
            background-color: #f1f5f9;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            border: 4px solid #fff;
            box-shadow: 0 4px 12px rgba(0,0,0,0.08);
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
            <div class="page-heading d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4 class="fw-bold mb-1">Admin Account Information</h4>
                    <p class="text-muted mb-0">Xem chi tiết hồ sơ quản trị viên và cập nhật ảnh đại diện, số điện thoại, địa chỉ, họ và tên.</p>
                </div>

                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i> Back to Dashboard
                    </a>
                </div>
            </div>

            <!-- Alerts -->
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Main card: Account Information -->
            <div class="admin-card">
                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-id-card me-2 text-primary"></i>
                        Account Information
                    </h6>
                    <span class="badge bg-primary-subtle text-primary border px-2 py-1">
                        <i class="fa-solid fa-shield-halved me-1"></i>Administrator Profile
                    </span>
                </div>

                <div class="admin-card-body p-4">
                    <form method="post" enctype="multipart/form-data" id="adminProfileForm"
                          action="${pageContext.request.contextPath}/admin/profile">

                        <div class="row g-4 align-items-start">

                            <!-- Cột trái: Avatar & Huy hiệu trạng thái -->
                            <div class="col-lg-3 col-md-4 text-center border-end">
                                <div class="profile-avatar-container mb-3">
                                    <img id="avatarPreview" alt="Avatar"
                                         class="profile-avatar-img ${adminUser.hasAvatar ? '' : 'd-none'}"
                                         src="<c:if test='${adminUser.hasAvatar}'>${pageContext.request.contextPath}/admin/profile?action=avatar&amp;t=${System.currentTimeMillis()}</c:if>">
                                    <div id="avatarPlaceholder"
                                         class="profile-avatar-placeholder ${adminUser.hasAvatar ? 'd-none' : ''}">
                                        <i class="fa-solid fa-user-shield fa-4x text-secondary"></i>
                                    </div>
                                </div>

                                <div>
                                    <label for="avatarInput" class="btn btn-sm btn-outline-primary mb-1">
                                        <i class="fa-solid fa-camera me-1"></i> Change Avatar
                                    </label>
                                    <input type="file" id="avatarInput" name="avatar" class="d-none"
                                           accept="image/png,image/jpeg,image/gif,image/webp">
                                    <div class="form-text text-muted" style="font-size: 11px;">
                                        JPG, PNG, GIF, WEBP (Tối đa 2MB)
                                    </div>
                                </div>

                                <div class="mt-4 pt-3 border-top d-flex flex-column gap-2 align-items-center">
                                    <span class="badge text-bg-success px-3 py-2 fs-6">
                                        <i class="fa-solid fa-circle-check me-1"></i>Active
                                    </span>
                                    <span class="badge bg-light text-dark border px-3 py-2">
                                        Role: <strong><c:out value="${empty adminUser.roleName ? 'ADMIN' : adminUser.roleName}"/></strong>
                                    </span>
                                </div>
                            </div>

                            <!-- Cột phải: Các trường thông tin tài khoản -->
                            <div class="col-lg-9 col-md-8 ps-lg-4">
                                <div class="row g-3">

                                    <!-- Read-only: Admin ID -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold text-muted small">Admin ID</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted"><i class="fa-solid fa-hashtag"></i></span>
                                            <input type="text" class="form-control bg-light"
                                                   value="${adminUser.userId}" readonly disabled>
                                        </div>
                                    </div>

                                    <!-- Read-only: Email -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold text-muted small">Email (Tài khoản)</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted"><i class="fa-solid fa-envelope"></i></span>
                                            <input type="email" class="form-control bg-light"
                                                   value="<c:out value='${adminUser.email}'/>" readonly disabled>
                                        </div>
                                        <small class="text-muted" style="font-size: 11px;">Email đăng nhập cố định và không thể thay đổi</small>
                                    </div>

                                    <!-- Read-only: Role -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold text-muted small">Hệ thống phân quyền (Role)</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted"><i class="fa-solid fa-user-gear"></i></span>
                                            <input type="text" class="form-control bg-light"
                                                   value="<c:out value="${not empty adminUser.roleName ? adminUser.roleName : 'ADMIN'}"/>" readonly disabled>
                                        </div>
                                    </div>

                                    <!-- Editable: Full Name -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small">
                                            Full Name (Họ và tên) <span class="text-danger">*</span>
                                        </label>
                                        <div class="input-group">
                                            <span class="input-group-text"><i class="fa-solid fa-user text-primary"></i></span>
                                            <input type="text" class="form-control" name="fullName" id="fullName"
                                                   value="<c:out value='${adminUser.fullName}'/>" required maxlength="100"
                                                   placeholder="Nhập họ và tên đầy đủ">
                                        </div>
                                    </div>

                                    <!-- Editable: Phone Number -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small">
                                            Phone Number (Số điện thoại)
                                        </label>
                                        <div class="input-group">
                                            <span class="input-group-text"><i class="fa-solid fa-phone text-primary"></i></span>
                                            <input type="text" class="form-control" name="phone" id="phone"
                                                   value="<c:out value='${adminUser.phone}'/>" maxlength="20"
                                                   placeholder="VD: 0912345678">
                                        </div>
                                    </div>

                                    <!-- Editable: Address -->
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small">
                                            Address (Địa chỉ liên hệ)
                                        </label>
                                        <div class="input-group">
                                            <span class="input-group-text"><i class="fa-solid fa-location-dot text-primary"></i></span>
                                            <input type="text" class="form-control" name="address" id="address"
                                                   value="<c:out value='${adminUser.address}'/>" maxlength="255"
                                                   placeholder="VD: Hà Nội, Việt Nam">
                                        </div>
                                    </div>

                                    <!-- Submit buttons -->
                                    <div class="col-12 mt-4 pt-3 border-top d-flex gap-2 justify-content-end">
                                        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary px-4">
                                            Hủy bỏ
                                        </a>
                                        <button type="submit" class="btn btn-primary px-4 fw-semibold" id="btnSaveProfile">
                                            <i class="fa-solid fa-floppy-disk me-1"></i> Lưu thay đổi
                                        </button>
                                    </div>

                                </div>
                            </div>

                        </div>
                    </form>
                </div>
            </div>

        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js"></script>

<script>
    // Preview avatar tức thì khi người dùng chọn file
    const avatarInput = document.getElementById('avatarInput');
    const avatarPreview = document.getElementById('avatarPreview');
    const avatarPlaceholder = document.getElementById('avatarPlaceholder');

    if (avatarInput) {
        avatarInput.addEventListener('change', function () {
            const file = this.files && this.files[0];
            if (!file) return;

            // Kiểm tra dung lượng tối đa 2MB
            if (file.size > 2 * 1024 * 1024) {
                alert('Dung lượng ảnh đại diện không được vượt quá 2MB!');
                this.value = '';
                return;
            }

            const reader = new FileReader();
            reader.onload = function (e) {
                avatarPreview.src = e.target.result;
                avatarPreview.classList.remove('d-none');
                if (avatarPlaceholder) {
                    avatarPlaceholder.classList.add('d-none');
                }
            };
            reader.readAsDataURL(file);
        });
    }
</script>

</body>
</html>
