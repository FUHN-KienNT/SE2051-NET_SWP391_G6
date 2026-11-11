<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Create New Setting - LMS</title>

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
                    <h4 class="fw-bold mb-1">Create New Setting</h4>
                    <p class="text-muted mb-0">Thêm cấu hình vai trò hoặc danh mục mới vào hệ thống.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/settings" class="btn btn-outline-secondary">
                    <i class="fa-solid fa-arrow-left me-1"></i>
                    Back to Setting List
                </a>
            </div>

            <%-- Error alert --%>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-plus-circle me-2 text-primary"></i>
                        Setting Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <form action="${pageContext.request.contextPath}/admin/settings" method="post">
                        <input type="hidden" name="action" value="create">

                        <div class="row g-3">

                            <%-- Setting Type (Text Input) --%>
                            <div class="col-md-6">
                                <label for="settingType" class="form-label fw-semibold">
                                    Setting Type <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control" id="settingType" name="settingType"
                                       list="settingTypeList"
                                       value="<c:out value='${settingType}'/>"
                                       placeholder="Nhập loại cấu hình (VD: ROLE, CATEGORY...)"
                                       maxlength="30" required>
                                <datalist id="settingTypeList">
                                    <option value="ROLE">ROLE (Vai trò)</option>
                                    <option value="CATEGORY">CATEGORY (Danh mục)</option>
                                    <c:forEach items="${types}" var="t">
                                        <c:if test="${t != 'ROLE' && t != 'CATEGORY'}">
                                            <option value="${t}"></option>
                                        </c:if>
                                    </c:forEach>
                                </datalist>
                                <div class="form-text">Nhập loại cấu hình dạng văn bản (VD: ROLE, CATEGORY...).</div>
                            </div>

                            <%-- Setting Name --%>
                            <div class="col-md-6">
                                <label for="settingName" class="form-label fw-semibold">
                                    Setting Name <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control" id="settingName" name="settingName"
                                       value="<c:out value='${settingName}'/>"
                                       placeholder="Ví dụ: Lập trình Python, Data Science..."
                                       maxlength="100" required>
                                <div class="form-text">Tên định danh của cài đặt (duy nhất trong cùng loại).</div>
                            </div>

                            <%-- Display Order --%>
                            <div class="col-md-6">
                                <label for="displayOrder" class="form-label fw-semibold">
                                    Display Order <span class="text-danger">*</span>
                                </label>
                                <input type="number" class="form-control" id="displayOrder" name="displayOrder"
                                       value="${displayOrder != null ? displayOrder : 1}"
                                       min="1" required>
                                <div class="form-text">Thứ tự hiển thị trong danh sách hoặc menu chọn.</div>
                            </div>

                            <%-- Status (Radio Buttons) --%>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold d-block">
                                    Status <span class="text-danger">*</span>
                                </label>
                                <div class="d-flex align-items-center gap-4 mt-2">
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="status" id="statusActive"
                                               value="ACTIVE" ${status == null || status == 'ACTIVE' ? 'checked' : ''} required>
                                        <label class="form-check-label d-flex align-items-center gap-1 text-success fw-semibold" for="statusActive">
                                            <i class="fa-solid fa-circle-check"></i>
                                            Active (Kích hoạt)
                                        </label>
                                    </div>
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="status" id="statusInactive"
                                               value="INACTIVE" ${status == 'INACTIVE' ? 'checked' : ''}>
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
                                          placeholder="Nhập ghi chú hoặc mô tả chi tiết về cấu hình này..."><c:out value="${description}"/></textarea>
                            </div>

                        </div>

                        <hr class="my-4">

                        <div class="d-flex justify-content-end gap-2">
                            <button type="reset" class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-left me-1"></i>
                                Reset
                            </button>
                            <button type="submit" class="btn btn-primary">
                                <i class="fa-solid fa-floppy-disk me-1"></i>
                                Create Setting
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
