<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Setting Detail - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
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
            <div class="page-heading d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4 class="fw-bold mb-1">Setting Detail</h4>
                    <p class="text-muted mb-0">Xem và cập nhật thông tin chi tiết cấu hình hệ thống.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/settings" class="btn btn-outline-secondary">
                    <i class="fa-solid fa-arrow-left me-1"></i>
                    Back to Setting List
                </a>
            </div>

            <%-- Alerts --%>
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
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

            <div class="admin-card">
                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-sliders me-2 text-primary"></i>
                        Setting Information &amp; Edit
                    </h6>
                    <span class="badge ${setting.status == 'ACTIVE' ? 'bg-success-subtle text-success border border-success-subtle' : 'bg-secondary-subtle text-secondary border'} px-3 py-2 fs-6">
                        <i class="fa-solid ${setting.status == 'ACTIVE' ? 'fa-circle-check' : 'fa-ban'} me-1"></i>
                        Trạng thái hiện tại: ${setting.status == 'ACTIVE' ? 'Active' : 'Inactive'}
                    </span>
                </div>

                <div class="admin-card-body">
                    <form action="${pageContext.request.contextPath}/admin/settings" method="post">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="settingId" value="${setting.settingId}">

                        <div class="row g-3">

                            <%-- Setting ID --%>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Setting ID</label>
                                <input type="text" class="form-control bg-light fs-6"
                                       value="#${setting.settingId}" readonly disabled>
                            </div>

                            <%-- Setting Type (Combo Box) --%>
                            <div class="col-md-6">
                                <label for="settingType" class="form-label fw-semibold">
                                    Setting Type <span class="text-danger">*</span>
                                </label>
                                <select class="form-select" id="settingType" name="settingType" required>
                                    <option value="ROLE" ${setting.settingType == 'ROLE' ? 'selected' : ''}>ROLE (Vai trò tài khoản)</option>
                                    <option value="CATEGORY" ${setting.settingType == 'CATEGORY' ? 'selected' : ''}>CATEGORY (Danh mục khóa học)</option>
                                    <c:forEach items="${types}" var="t">
                                        <c:if test="${t != 'ROLE' && t != 'CATEGORY'}">
                                            <option value="${t}" ${setting.settingType == t ? 'selected' : ''}>
                                                <c:out value="${t}"/>
                                            </option>
                                        </c:if>
                                    </c:forEach>
                                </select>
                                <div class="form-text">Chọn loại cấu hình từ danh sách các loại (Type) trong hệ thống.</div>
                            </div>

                            <%-- Setting Name --%>
                            <div class="col-md-6">
                                <label for="settingName" class="form-label fw-semibold">
                                    Setting Name <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control" id="settingName" name="settingName"
                                       value="<c:out value='${setting.settingName}'/>"
                                       placeholder="Tên cấu hình..." maxlength="100" required>
                            </div>

                            <%-- Display Order --%>
                            <div class="col-md-6">
                                <label for="displayOrder" class="form-label fw-semibold">
                                    Display Order <span class="text-danger">*</span>
                                </label>
                                <input type="number" class="form-control" id="displayOrder" name="displayOrder"
                                       value="${setting.displayOrder != null ? setting.displayOrder : 1}"
                                       min="1" required>
                                <div class="form-text">Thứ tự ưu tiên sắp xếp (số càng nhỏ càng xuất hiện trước).</div>
                            </div>

                            <%-- Status (Radio Buttons) --%>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold d-block">
                                    Status <span class="text-danger">*</span>
                                </label>
                                <div class="d-flex align-items-center gap-4 mt-2">
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="status" id="statusActive"
                                               value="ACTIVE" ${setting.status == 'ACTIVE' ? 'checked' : ''} required>
                                        <label class="form-check-label d-flex align-items-center gap-1 text-success fw-semibold" for="statusActive">
                                            <i class="fa-solid fa-circle-check"></i>
                                            Active (Kích hoạt)
                                        </label>
                                    </div>
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="status" id="statusInactive"
                                               value="INACTIVE" ${setting.status == 'INACTIVE' ? 'checked' : ''}>
                                        <label class="form-check-label d-flex align-items-center gap-1 text-secondary fw-semibold" for="statusInactive">
                                            <i class="fa-solid fa-ban"></i>
                                            Inactive (Vô hiệu hóa)
                                        </label>
                                    </div>
                                </div>
                            </div>

                            <%-- Description --%>
                            <div class="col-12">
                                <label for="description" class="form-label fw-semibold">
                                    Description
                                </label>
                                <textarea class="form-control" id="description" name="description" rows="4"
                                          placeholder="Nhập mô tả chi tiết về cấu hình này..."><c:out value="${setting.description}"/></textarea>
                            </div>

                        </div>

                        <hr class="my-4">

                        <div class="d-flex justify-content-end gap-2">
                            <button type="reset" class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-left me-1"></i>
                                Reset
                            </button>
                            <button type="submit" class="btn btn-primary px-4">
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
