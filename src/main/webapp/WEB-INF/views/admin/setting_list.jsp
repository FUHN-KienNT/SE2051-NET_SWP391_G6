<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>System Settings - LMS</title>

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
                    <h4 class="fw-bold mb-1">System Settings</h4>
                    <p class="text-muted mb-0">Quản lý cấu hình vai trò (Role), danh mục (Category) và cài đặt hệ thống.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/settings?action=createForm"
                   class="btn btn-primary d-inline-flex align-items-center gap-2">
                    <i class="fa-solid fa-plus"></i>
                    <span>New Setting</span>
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

            <%-- Setting List Card --%>
            <div class="admin-card">

                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-sliders me-2 text-primary"></i>
                        Setting List
                    </h6>
                    <span class="badge bg-primary-subtle text-primary border">
                        Tổng cộng: ${totalCount != null ? totalCount : 0} cấu hình
                    </span>
                </div>

                <div class="admin-card-body">

                    <%-- Search and filter --%>
                    <form id="searchForm" action="${pageContext.request.contextPath}/admin/settings"
                          method="post" class="row g-2 mb-4">

                        <input type="hidden" name="action" value="search">
                        <input type="hidden" name="page" id="pageInput"
                               value="${currentPage != null ? currentPage : 1}">

                        <%-- Search keyword --%>
                        <div class="col-lg-5">
                            <div class="input-group">
                                <span class="input-group-text bg-white">
                                    <i class="fa-solid fa-search text-muted"></i>
                                </span>
                                <input type="text"
                                       class="form-control"
                                       name="search"
                                       placeholder="Tìm kiếm theo tên cấu hình hoặc mô tả..."
                                       value="<c:out value='${search}'/>">
                            </div>
                        </div>

                        <%-- Type filter --%>
                        <div class="col-lg-3">
                            <select class="form-select" name="type">
                                <option value="">All Types</option>
                                <c:forEach items="${types}" var="t">
                                    <option value="${t}" ${type == t ? 'selected' : ''}>
                                        <c:out value="${t}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- Status filter --%>
                        <div class="col-lg-2">
                            <select class="form-select" name="status">
                                <option value="">All Status</option>
                                <option value="ACTIVE" ${status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                                <option value="INACTIVE" ${status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                            </select>
                        </div>

                        <%-- Buttons --%>
                        <div class="col-lg-2 d-flex gap-2">
                            <button type="submit" class="btn btn-primary flex-grow-1">
                                <i class="fa-solid fa-filter me-1"></i>Filter
                            </button>
                            <a href="${pageContext.request.contextPath}/admin/settings"
                               class="btn btn-outline-secondary" title="Reset filter">
                                <i class="fa-solid fa-rotate-left"></i>
                            </a>
                        </div>

                    </form>

                    <%-- Table --%>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th style="width: 80px;">ID</th>
                                    <th style="width: 140px;">Setting Type</th>
                                    <th>Setting Name</th>
                                    <th>Description</th>
                                    <th style="width: 100px;" class="text-center">Order</th>
                                    <th style="width: 110px;" class="text-center">Status</th>
                                    <th class="text-center" style="width: 280px; min-width: 280px;">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${settings}" var="s">
                                    <tr>
                                        <%-- ID --%>
                                        <td>
                                            <span class="text-muted fw-semibold">#${s.settingId}</span>
                                        </td>

                                        <%-- Setting Type --%>
                                        <td>
                                            <c:choose>
                                                <c:when test="${s.settingType == 'ROLE'}">
                                                    <span class="badge bg-primary-subtle text-primary border">
                                                        <i class="fa-solid fa-shield-halved me-1"></i>ROLE
                                                    </span>
                                                </c:when>
                                                <c:when test="${s.settingType == 'CATEGORY'}">
                                                    <span class="badge bg-info-subtle text-info-emphasis border">
                                                        <i class="fa-solid fa-tags me-1"></i>CATEGORY
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-light border">
                                                        <c:out value="${s.settingType}"/>
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Setting Name --%>
                                        <td>
                                            <span class="fw-semibold text-dark">
                                                <c:out value="${s.settingName}"/>
                                            </span>
                                        </td>

                                        <%-- Description --%>
                                        <td>
                                            <span class="text-muted small">
                                                <c:out value="${empty s.description ? '-' : s.description}"/>
                                            </span>
                                        </td>

                                        <%-- Order --%>
                                        <td class="text-center">
                                            <span class="badge bg-light text-dark border">
                                                ${s.displayOrder}
                                            </span>
                                        </td>

                                        <%-- Status --%>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${fn:toUpperCase(s.status) == 'ACTIVE'}">
                                                    <span class="badge text-bg-success">
                                                        <i class="fa-solid fa-circle-check me-1"></i>Active
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-secondary">
                                                        <i class="fa-solid fa-ban me-1"></i>Inactive
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Actions: Details | Update | Active/Deactive --%>
                                        <td class="text-center">
                                            <div class="d-inline-flex gap-1 flex-nowrap align-items-center justify-content-center">

                                                <%-- Detail --%>
                                                <form action="${pageContext.request.contextPath}/admin/settings"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="detail">
                                                    <input type="hidden" name="id" value="${s.settingId}">
                                                    <button type="submit" class="btn btn-sm btn-outline-primary btn-action-table">
                                                        <i class="fa-solid fa-eye me-1"></i>Detail
                                                    </button>
                                                </form>

                                                <%-- Update --%>
                                                <form action="${pageContext.request.contextPath}/admin/settings"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="updateForm">
                                                    <input type="hidden" name="id" value="${s.settingId}">
                                                    <button type="submit" class="btn btn-sm btn-outline-warning btn-action-table">
                                                        <i class="fa-solid fa-pen me-1"></i>Update
                                                    </button>
                                                </form>

                                                <%-- Active / Deactive --%>
                                                <form id="statusForm_${s.settingId}"
                                                      action="${pageContext.request.contextPath}/admin/settings"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action"
                                                           value="${fn:toUpperCase(s.status) == 'ACTIVE' ? 'deactivate' : 'activate'}">
                                                    <input type="hidden" name="id" value="${s.settingId}">
                                                    <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                    <input type="hidden" name="type" value="<c:out value='${type}'/>">
                                                    <input type="hidden" name="status" value="">
                                                    <input type="hidden" name="page" value="${currentPage}">

                                                    <c:choose>
                                                        <c:when test="${fn:toUpperCase(s.status) == 'ACTIVE'}">
                                                            <button type="button"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table btn-status-toggle"
                                                                    data-id="${s.settingId}"
                                                                    data-name="<c:out value='${s.settingName}'/>"
                                                                    data-type="<c:out value='${s.settingType}'/>"
                                                                    data-action="deactivate">
                                                                <i class="fa-solid fa-ban me-1"></i>Deactive
                                                            </button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <button type="button"
                                                                    class="btn btn-sm btn-outline-success btn-action-table btn-status-toggle"
                                                                    data-id="${s.settingId}"
                                                                    data-name="<c:out value='${s.settingName}'/>"
                                                                    data-type="<c:out value='${s.settingType}'/>"
                                                                    data-action="activate">
                                                                <i class="fa-solid fa-circle-check me-1"></i>Active
                                                            </button>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </form>

                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>

                                <%-- Empty result --%>
                                <c:if test="${empty settings}">
                                    <tr>
                                        <td colspan="7" class="text-center text-muted py-4">
                                            <i class="fa-solid fa-sliders me-2"></i>
                                            Không tìm thấy cấu hình nào phù hợp.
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

<!-- Alert Dialog Modal: Confirm Status Change -->
<div class="modal fade" id="statusConfirmModal" tabindex="-1" aria-labelledby="statusConfirmModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content shadow border-0 rounded-3">
            <div class="modal-header border-0 pb-0" id="statusModalHeader">
                <h5 class="modal-title d-flex align-items-center gap-2 fw-bold" id="statusConfirmModalLabel">
                    <i id="statusModalIcon" class="fa-solid fa-triangle-exclamation fs-4 text-warning"></i>
                    <span id="statusModalTitle">Xác nhận thay đổi trạng thái</span>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body py-3">
                <p id="statusModalMessage" class="mb-3 text-secondary fs-6">
                    Bạn có chắc chắn muốn thay đổi trạng thái cấu hình này không?
                </p>
                <div class="p-3 bg-light rounded-3 border">
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">Tên cấu hình:</span>
                        <strong id="statusModalName" class="text-dark"></strong>
                    </div>
                    <div class="d-flex justify-content-between">
                        <span class="text-muted small">Loại (Setting Type):</span>
                        <span id="statusModalType" class="badge bg-secondary-subtle text-secondary"></span>
                    </div>
                </div>
            </div>
            <div class="modal-footer border-0 pt-0">
                <button type="button" class="btn btn-secondary px-3" data-bs-dismiss="modal">
                    <i class="fa-solid fa-xmark me-1"></i>Hủy bỏ
                </button>
                <button type="button" id="confirmStatusBtn" class="btn btn-danger px-4">
                    <i id="statusModalBtnIcon" class="fa-solid fa-check me-1"></i>
                    <span id="statusModalBtnText">Xác nhận</span>
                </button>
            </div>
        </div>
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

    let pendingFormId = null;
    let statusModalInstance = null;

    document.addEventListener("DOMContentLoaded", () => {
        const modalEl = document.getElementById('statusConfirmModal');
        if (modalEl && typeof bootstrap !== 'undefined') {
            statusModalInstance = new bootstrap.Modal(modalEl);
        }

        document.querySelectorAll('.btn-status-toggle').forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                const settingId = this.getAttribute('data-id');
                const settingName = this.getAttribute('data-name');
                const settingType = this.getAttribute('data-type');
                const action = this.getAttribute('data-action');
                pendingFormId = 'statusForm_' + settingId;

                const form = document.getElementById(pendingFormId);
                if (form) {
                    const actionInput = form.querySelector('input[name="action"]');
                    if (actionInput && action) {
                        actionInput.value = action;
                    }
                }

                const modalIcon = document.getElementById('statusModalIcon');
                const modalTitle = document.getElementById('statusModalTitle');
                const modalMessage = document.getElementById('statusModalMessage');
                const modalName = document.getElementById('statusModalName');
                const modalType = document.getElementById('statusModalType');
                const confirmBtn = document.getElementById('confirmStatusBtn');
                const btnIcon = document.getElementById('statusModalBtnIcon');
                const btnText = document.getElementById('statusModalBtnText');

                if (modalName) modalName.textContent = settingName;
                if (modalType) modalType.textContent = settingType;

                if (action === 'deactivate') {
                    if (modalTitle) {
                        modalTitle.textContent = 'Xác nhận vô hiệu hóa cài đặt';
                        modalTitle.className = 'text-danger fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-ban text-danger fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn vô hiệu hóa (Deactivate) cấu hình này không? Cấu hình sẽ tạm thời không khả dụng trong hệ thống.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-danger px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-ban me-1';
                    if (btnText) btnText.textContent = 'Vô hiệu hóa';
                } else {
                    if (modalTitle) {
                        modalTitle.textContent = 'Xác nhận kích hoạt cài đặt';
                        modalTitle.className = 'text-success fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-circle-check text-success fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn kích hoạt (Activate) cấu hình này không? Cấu hình sẽ khả dụng trở lại trong hệ thống.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-success px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-circle-check me-1';
                    if (btnText) btnText.textContent = 'Kích hoạt';
                }

                if (statusModalInstance) {
                    statusModalInstance.show();
                }
            });
        });

        document.getElementById('confirmStatusBtn')?.addEventListener('click', function() {
            if (pendingFormId) {
                const form = document.getElementById(pendingFormId);
                if (form) {
                    form.submit();
                }
            }
        });
    });
</script>

</body>
</html>
