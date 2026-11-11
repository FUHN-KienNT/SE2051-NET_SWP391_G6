
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>User Management - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <style>
        .btn-action-table {
            width: 94px;
            min-width: 94px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            white-space: nowrap;
            padding-left: 6px;
            padding-right: 6px;
        }
    </style>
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
            <div class="page-heading d-flex flex-wrap
                        justify-content-between align-items-center gap-3">

                <div>
                    <h4>User Management</h4>
                    <p>Manage system accounts and user information.</p>
                </div>

                <%-- Open create user form --%>
                <form method="post"
                      action="${pageContext.request.contextPath}/admin/users">
                      

                    <input type="hidden"
                           name="action"
                           value="createForm">

                    <button type="submit" class="btn btn-primary">
                        <i class="fa-solid fa-plus me-1"></i>
                        Create New User
                    </button>
                </form>
            </div>

            <%-- Success message --%>
            <c:if test="${created == true}">
                <div class="alert alert-success alert-dismissible fade show"
                     role="alert">

                    <i class="fa-solid fa-circle-check me-2"></i>
                    User created successfully.

                    <button type="button"
                            class="btn-close"
                            data-bs-dismiss="alert">
                    </button>
                </div>
            </c:if>

            <%-- Success message for update --%>
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty warningMessage}">
                <div class="alert alert-warning alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-triangle-exclamation me-2"></i>
                    <c:out value="${warningMessage}"/>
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

            <%-- User list card --%>
            <div class="admin-card">

                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">User List</h6>
                </div>

                <div class="admin-card-body">

                    <%-- Search and filter --%>
                    <form id="searchForm" action="${pageContext.request.contextPath}/admin/users"
                          method="post"
                          class="row g-2 mb-4">

                        <input type="hidden"
                               name="action"
                               value="search">
                               
                        <input type="hidden"
                               name="page"
                               id="pageInput"
                               value="${currentPage != null ? currentPage : 1}">

                        <%-- Search by name or email --%>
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

                        <%-- Role filter --%>
                        <div class="col-lg-3">

                            <select class="form-select" name="roleId">

                                <option value="">All Roles</option>

                                <c:forEach items="${roles}" var="role">

                                    <option value="${role.roleId}"
                                        ${roleId != null &&
                                          roleId == role.roleId
                                            ? 'selected' : ''}>

                                        <c:out value="${role.roleName}"/>

                                    </option>

                                </c:forEach>

                            </select>
                        </div>

                        <%-- Status filter --%>
                        <div class="col-lg-2">

                            <select class="form-select" name="status">

                                <option value="">All Status</option>

                                <option value="ACTIVE"
                                    ${status == 'ACTIVE'
                                        ? 'selected' : ''}>
                                    Active
                                </option>

                                <option value="INACTIVE"
                                    ${status == 'INACTIVE'
                                        ? 'selected' : ''}>
                                    Inactive
                                </option>

                                <option value="LOCKED"
                                    ${status == 'LOCKED'
                                        ? 'selected' : ''}>
                                    Locked
                                </option>

                            </select>
                        </div>

                        <%-- Filter and reset --%>
                        <div class="col-lg-2 d-flex gap-2">

                            <button type="submit"
                                    class="btn btn-primary flex-grow-1"
                                    onclick="document.getElementById('pageInput').value = 1;">
                                Filter
                            </button>

                            <button type="submit"
                                    form="resetFilterForm"
                                    class="btn btn-outline-secondary"
                                    title="Reset filters">

                                <i class="fa-solid fa-rotate-left"></i>

                            </button>
                        </div>

                    </form>

                    <%-- Reset form --%>
                    <form id="resetFilterForm"
                          action="${pageContext.request.contextPath}/admin/users"
                          method="post">

                        <input type="hidden"
                               name="action"
                               value="list">

                    </form>

                    <%-- User table --%>
                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead class="table-light">

                                <tr>
                                    <th>ID</th>
                                    <th>Full Name</th>
                                    <th>Email</th>
                                    <th>Phone Number</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th class="text-center" style="width: 310px; min-width: 310px;">Action</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach items="${users}" var="u">

                                    <tr>

                                        <%-- User ID --%>
                                        <td>
                                            #<c:out value="${u.userId}"/>
                                        </td>

                                        <%-- Full name --%>
                                        <td>

                                            <div class="d-flex align-items-center gap-2">

                                                <c:choose>
                                                    <c:when test="${u.hasAvatar}">
                                                        <img src="${pageContext.request.contextPath}/admin/users?action=avatar&id=${u.userId}"
                                                             alt="avatar" class="rounded-circle"
                                                             style="width:36px;height:36px;object-fit:cover;">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="admin-avatar">
                                                            <i class="fa-solid fa-user"></i>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>

                                                <span class="fw-semibold">
                                                    <c:out value="${u.fullName}"/>
                                                </span>

                                            </div>

                                        </td>

                                        <%-- Email --%>
                                        <td>
                                            <c:out value="${u.email}"/>
                                        </td>

                                        <%-- Phone Number --%>
                                        <td>
                                            <c:out value="${empty u.phone ? '-' : u.phone}"/>
                                        </td>

                                        <%-- Role --%>
                                        <td>

                                            <span class="badge text-bg-light border">
                                                <c:out value="${u.roleName}"/>
                                            </span>

                                        </td>

                                        <%-- Status --%>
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

                                        <%-- Actions: Details | Update | Active/Deactive --%>
                                        <td class="text-center" style="width: 310px; min-width: 310px;">

                                            <div class="d-inline-flex gap-1 flex-nowrap align-items-center justify-content-center">

                                                <form action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="detail">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <button type="submit" id="btnDetail${u.userId}"
                                                            class="btn btn-sm btn-outline-primary btn-action-table">
                                                        <i class="fa-solid fa-eye me-1"></i>Details
                                                    </button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="updateForm">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <button type="submit" id="btnUpdate${u.userId}"
                                                            class="btn btn-sm btn-outline-warning btn-action-table">
                                                        <i class="fa-solid fa-pen me-1"></i>Update
                                                    </button>
                                                </form>

                                                <form id="statusForm_${u.userId}"
                                                      action="${pageContext.request.contextPath}/admin/users"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action"
                                                           value="${u.status == 'ACTIVE' ? 'deactivate' : 'activate'}">
                                                    <input type="hidden" name="id" value="${u.userId}">
                                                    <%-- giữ bộ lọc và trang hiện tại --%>
                                                    <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                    <input type="hidden" name="roleId" value="${roleId}">
                                                    <input type="hidden" name="status" value="${status}">
                                                    <input type="hidden" name="page" value="${currentPage}">

                                                    <c:choose>
                                                        <c:when test="${u.status == 'ACTIVE'}">
                                                            <button type="button" id="btnDeactivate${u.userId}"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table btn-status-toggle"
                                                                    data-id="${u.userId}"
                                                                    data-name="<c:out value='${u.fullName}'/>"
                                                                    data-email="<c:out value='${u.email}'/>"
                                                                    data-action="deactivate"
                                                                    ${u.userId == currentUserId ? 'disabled title="You cannot deactivate yourself"' : ''}>
                                                                <i class="fa-solid fa-user-slash me-1"></i>Deactive
                                                            </button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <button type="button" id="btnActivate${u.userId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table btn-status-toggle"
                                                                    data-id="${u.userId}"
                                                                    data-name="<c:out value='${u.fullName}'/>"
                                                                    data-email="<c:out value='${u.email}'/>"
                                                                    data-action="activate">
                                                                <i class="fa-solid fa-user-check me-1"></i>Active
                                                            </button>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </form>

                                            </div>

                                        </td>

                                    </tr>

                                </c:forEach>

                                <%-- Empty result --%>
                                <c:if test="${empty users}">

                                    <tr>
                                        <td colspan="7"
                                            class="text-center text-muted py-4">

                                            <i class="fa-solid fa-user-slash me-2"></i>
                                            No users found.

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
                    Bạn có chắc chắn muốn thay đổi trạng thái tài khoản này?
                </p>
                <div class="p-3 bg-light rounded-3 border">
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">Người dùng:</span>
                        <strong id="statusModalUser" class="text-dark"></strong>
                    </div>
                    <div class="d-flex justify-content-between">
                        <span class="text-muted small">Email:</span>
                        <span id="statusModalEmail" class="text-secondary small"></span>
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
                const userId = this.getAttribute('data-id');
                const userName = this.getAttribute('data-name');
                const userEmail = this.getAttribute('data-email');
                const action = this.getAttribute('data-action');
                pendingFormId = 'statusForm_' + userId;

                const modalIcon = document.getElementById('statusModalIcon');
                const modalTitle = document.getElementById('statusModalTitle');
                const modalMessage = document.getElementById('statusModalMessage');
                const modalUser = document.getElementById('statusModalUser');
                const modalEmail = document.getElementById('statusModalEmail');
                const confirmBtn = document.getElementById('confirmStatusBtn');
                const btnIcon = document.getElementById('statusModalBtnIcon');
                const btnText = document.getElementById('statusModalBtnText');

                if (modalUser) modalUser.textContent = userName;
                if (modalEmail) modalEmail.textContent = userEmail;

                if (action === 'deactivate') {
                    if (modalTitle) {
                        modalTitle.textContent = 'Xác nhận vô hiệu hóa tài khoản';
                        modalTitle.className = 'text-danger fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-user-slash text-danger fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn vô hiệu hóa (Deactivate) tài khoản này không? Người dùng sẽ không thể đăng nhập vào hệ thống.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-danger px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-user-slash me-1';
                    if (btnText) btnText.textContent = 'Vô hiệu hóa';
                } else {
                    if (modalTitle) {
                        modalTitle.textContent = 'Xác nhận kích hoạt tài khoản';
                        modalTitle.className = 'text-success fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-user-check text-success fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn kích hoạt (Activate) tài khoản này không? Người dùng sẽ có thể đăng nhập lại vào hệ thống.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-success px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-user-check me-1';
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

