<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Course Management - LMS</title>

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
                    <h4>Course Management</h4>
                    <p>Manage system courses, categories, instructors, curriculum, and publication status.</p>
                </div>
            </div>

            <%-- Alert messages --%>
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

            <%-- Course list card --%>
            <div class="admin-card">

                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <div class="d-flex align-items-center gap-2">
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-book-open me-2 text-primary"></i>Course List
                        </h6>
                        <c:if test="${not empty totalCourses}">
                            <span class="badge bg-primary-subtle text-primary border">
                                Total: ${totalCourses} courses
                            </span>
                        </c:if>
                    </div>
                    <div>
                        <a href="${pageContext.request.contextPath}/admin/courses?action=createForm" class="btn btn-primary btn-sm">
                            <i class="fa-solid fa-plus me-1"></i>New Course
                        </a>
                    </div>
                </div>

                <div class="admin-card-body">

                    <%-- Search and filter --%>
                    <form id="searchForm" action="${pageContext.request.contextPath}/admin/courses"
                          method="post"
                          class="row g-2 mb-4">

                        <input type="hidden"
                               name="action"
                               value="search">

                        <input type="hidden"
                               name="page"
                               id="pageInput"
                               value="${currentPage != null ? currentPage : 1}">

                        <%-- Search by title --%>
                        <div class="col-lg-5">
                            <div class="input-group">
                                <span class="input-group-text bg-white">
                                    <i class="fa-solid fa-search text-muted"></i>
                                </span>
                                <input type="text"
                                       class="form-control"
                                       name="search"
                                       placeholder="Search by course title"
                                       value="<c:out value='${search}'/>">
                            </div>
                        </div>

                        <%-- Category filter --%>
                        <div class="col-lg-3">
                            <select class="form-select" name="categoryId">
                                <option value="">All Categories</option>
                                <c:forEach items="${categories}" var="cat">
                                    <option value="${cat.settingId}"
                                        ${categoryId != null && categoryId == cat.settingId ? 'selected' : ''}>
                                        <c:out value="${cat.settingName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- Status filter --%>
                        <div class="col-lg-2">
                            <select class="form-select" name="status">
                                <option value="">All Status</option>
                                <option value="PUBLISHED" ${status == 'PUBLISHED' ? 'selected' : ''}>Published</option>
                                <option value="DRAFT" ${status == 'DRAFT' ? 'selected' : ''}>Draft</option>
                                <option value="ARCHIVED" ${status == 'ARCHIVED' ? 'selected' : ''}>Archived</option>
                                <option value="INACTIVE" ${status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                            </select>
                        </div>

                        <%-- Filter and reset buttons --%>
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
                          action="${pageContext.request.contextPath}/admin/courses"
                          method="post">
                        <input type="hidden"
                               name="action"
                               value="list">
                    </form>

                    <%-- Course table --%>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th style="width: 70px;">ID</th>
                                    <th>Course Title</th>
                                    <th style="width: 170px;">Category</th>
                                    <th style="width: 150px;">Price</th>
                                    <th style="width: 130px;">Status</th>
                                    <th class="text-center" style="width: 210px; min-width: 210px;">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${courses}" var="c">
                                    <tr>
                                        <%-- Course ID --%>
                                        <td>
                                            #<c:out value="${c.course.courseId}"/>
                                        </td>

                                        <%-- Course Title --%>
                                        <td>
                                            <div class="d-flex align-items-center gap-2">
                                                <div class="admin-avatar" style="width:36px; height:36px; flex-shrink:0;">
                                                    <i class="fa-solid fa-book text-primary"></i>
                                                </div>
                                                <div>
                                                    <form action="${pageContext.request.contextPath}/admin/courses" method="post" class="m-0">
                                                        <input type="hidden" name="action" value="detail">
                                                        <input type="hidden" name="id" value="${c.course.courseId}">
                                                        <button type="submit" class="btn btn-link p-0 text-start text-dark fw-semibold text-decoration-none">
                                                            <c:out value="${c.course.title}"/>
                                                        </button>
                                                    </form>
                                                </div>
                                            </div>
                                        </td>

                                        <%-- Category --%>
                                        <td>
                                            <span class="badge text-bg-light border">
                                                <c:out value="${empty c.course.categoryName ? 'Uncategorized' : c.course.categoryName}"/>
                                            </span>
                                        </td>

                                        <%-- Price --%>
                                        <td>
                                            <c:choose>
                                                <c:when test="${c.course.price > 0}">
                                                    <span class="fw-bold text-success">
                                                        <fmt:formatNumber value="${c.course.price}" pattern="#,##0"/> ₫
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary-subtle text-secondary">Free</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Status --%>
                                        <td>
                                            <c:choose>
                                                <c:when test="${c.course.status == 'PUBLISHED'}">
                                                    <span class="badge text-bg-success">
                                                        <i class="fa-solid fa-circle-check me-1"></i>Published
                                                    </span>
                                                </c:when>
                                                <c:when test="${c.course.status == 'DRAFT'}">
                                                    <span class="badge text-bg-warning">
                                                        <i class="fa-solid fa-file-pen me-1"></i>Draft
                                                    </span>
                                                </c:when>
                                                <c:when test="${c.course.status == 'ARCHIVED'}">
                                                    <span class="badge text-bg-secondary">
                                                        <i class="fa-solid fa-box-archive me-1"></i>Archived
                                                    </span>
                                                </c:when>
                                                <c:when test="${c.course.status == 'INACTIVE'}">
                                                    <span class="badge text-bg-danger">
                                                        <i class="fa-solid fa-circle-xmark me-1"></i>Inactive
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-light border">
                                                        <c:out value="${c.course.status}"/>
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Actions: Details | Publish / Draft (No Reject) --%>
                                        <td class="text-center" style="width: 210px; min-width: 210px;">
                                            <div class="d-inline-flex gap-1 flex-nowrap align-items-center justify-content-center">

                                                <%-- Details button --%>
                                                <form action="${pageContext.request.contextPath}/admin/courses"
                                                      method="post" class="m-0 d-inline-block">
                                                    <input type="hidden" name="action" value="detail">
                                                    <input type="hidden" name="id" value="${c.course.courseId}">
                                                    <button type="submit" id="btnDetail${c.course.courseId}"
                                                            class="btn btn-sm btn-outline-primary btn-action-table"
                                                            title="View Details">
                                                        <i class="fa-solid fa-eye me-1"></i>Details
                                                    </button>
                                                </form>

                                                <c:choose>
                                                    <%-- Case 1: PUBLISHED -> Show Draft --%>
                                                    <c:when test="${c.course.status == 'PUBLISHED'}">
                                                        <form id="draftForm_${c.course.courseId}" action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block">
                                                            <input type="hidden" name="action" value="draft">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="button" id="btnDraft${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-warning btn-action-table text-dark btn-course-status"
                                                                    data-form="draftForm_${c.course.courseId}"
                                                                    data-action="draft"
                                                                    data-id="${c.course.courseId}"
                                                                    data-title="<c:out value='${c.course.title}'/>"
                                                                    title="Revert to Draft (Expert can edit and publish again)">
                                                                <i class="fa-solid fa-file-pen me-1"></i>Draft
                                                            </button>
                                                        </form>
                                                    </c:when>

                                                    <%-- Case 2: DRAFT -> Show Publish --%>
                                                    <c:when test="${c.course.status == 'DRAFT'}">
                                                        <form id="publishForm_${c.course.courseId}" action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block">
                                                            <input type="hidden" name="action" value="publish">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="button" id="btnPublish${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table btn-course-status"
                                                                    data-form="publishForm_${c.course.courseId}"
                                                                    data-action="publish"
                                                                    data-id="${c.course.courseId}"
                                                                    data-title="<c:out value='${c.course.title}'/>"
                                                                    title="Publish course">
                                                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>Publish
                                                            </button>
                                                        </form>
                                                    </c:when>

                                                    <%-- Case 3: INACTIVE / Other -> Show Publish & Draft --%>
                                                    <c:otherwise>
                                                        <form id="publishForm_${c.course.courseId}" action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block">
                                                            <input type="hidden" name="action" value="publish">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="button" id="btnPublish${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table btn-course-status"
                                                                    data-form="publishForm_${c.course.courseId}"
                                                                    data-action="publish"
                                                                    data-id="${c.course.courseId}"
                                                                    data-title="<c:out value='${c.course.title}'/>"
                                                                    title="Publish course">
                                                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>Publish
                                                            </button>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>

                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>

                                <%-- Empty result --%>
                                <c:if test="${empty courses}">
                                    <tr>
                                        <td colspan="6" class="text-center text-muted py-4">
                                            <i class="fa-solid fa-folder-open me-2"></i>
                                            No courses found.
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

<!-- Alert Dialog Modal: Confirm Course Status (Publish / Draft) -->
<div class="modal fade" id="courseStatusConfirmModal" tabindex="-1" aria-labelledby="courseStatusConfirmModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content shadow border-0 rounded-3">
            <div class="modal-header border-0 pb-0">
                <h5 class="modal-title d-flex align-items-center gap-2 fw-bold" id="courseStatusConfirmModalLabel">
                    <i id="courseModalIcon" class="fa-solid fa-cloud-arrow-up fs-4 text-success"></i>
                    <span id="courseModalHeading">Xác nhận xuất bản khóa học</span>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body py-3">
                <p id="courseModalMessage" class="mb-3 text-secondary fs-6">
                    Bạn có chắc chắn muốn xuất bản (Publish) khóa học này không? Khóa học sẽ được hiển thị công khai cho học viên đăng ký.
                </p>
                <div class="p-3 bg-light rounded-3 border">
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">Mã khóa học:</span>
                        <strong class="text-dark">#<span id="courseModalId"></span></strong>
                    </div>
                    <div>
                        <span class="text-muted small d-block mb-1">Tên khóa học:</span>
                        <strong id="courseModalTitle" class="text-dark"></strong>
                    </div>
                </div>
            </div>
            <div class="modal-footer border-0 pt-0">
                <button type="button" class="btn btn-secondary px-3" data-bs-dismiss="modal">
                    <i class="fa-solid fa-xmark me-1"></i>Hủy bỏ
                </button>
                <button type="button" id="confirmCourseStatusBtn" class="btn btn-success px-4">
                    <i id="courseModalBtnIcon" class="fa-solid fa-cloud-arrow-up me-1"></i>
                    <span id="courseModalBtnText">Xuất bản khóa học</span>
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

    // Modal Alert Dialog xác nhận Publish / Draft khóa học
    let pendingCourseForm = null;
    let courseStatusModal = null;

    document.addEventListener("DOMContentLoaded", () => {
        const modalEl = document.getElementById('courseStatusConfirmModal');
        if (modalEl && typeof bootstrap !== 'undefined') {
            courseStatusModal = new bootstrap.Modal(modalEl);
        }

        document.querySelectorAll('.btn-course-status').forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                const formId = this.getAttribute('data-form');
                const action = this.getAttribute('data-action');
                const courseId = this.getAttribute('data-id');
                const courseTitle = this.getAttribute('data-title');

                pendingCourseForm = document.getElementById(formId);

                const modalIcon = document.getElementById('courseModalIcon');
                const modalHeading = document.getElementById('courseModalHeading');
                const modalMessage = document.getElementById('courseModalMessage');
                const modalId = document.getElementById('courseModalId');
                const modalTitle = document.getElementById('courseModalTitle');
                const confirmBtn = document.getElementById('confirmCourseStatusBtn');
                const btnIcon = document.getElementById('courseModalBtnIcon');
                const btnText = document.getElementById('courseModalBtnText');

                if (modalId) modalId.textContent = courseId;
                if (modalTitle) modalTitle.textContent = courseTitle;

                if (action === 'publish') {
                    if (modalHeading) {
                        modalHeading.textContent = 'Xác nhận xuất bản khóa học';
                        modalHeading.className = 'text-success fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-cloud-arrow-up text-success fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn xuất bản (Publish) khóa học này không? Khóa học sẽ được kích hoạt công khai cho học viên xem và đăng ký học.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-success px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-cloud-arrow-up me-1';
                    if (btnText) btnText.textContent = 'Xuất bản khóa học';
                } else if (action === 'draft') {
                    if (modalHeading) {
                        modalHeading.textContent = 'Xác nhận chuyển về bản nháp (Draft)';
                        modalHeading.className = 'text-warning text-dark fw-bold';
                    }
                    if (modalIcon) modalIcon.className = 'fa-solid fa-file-pen text-warning fs-4';
                    if (modalMessage) modalMessage.textContent = 'Bạn có chắc chắn muốn chuyển khóa học này về trạng thái Draft không? Giảng viên phụ trách sẽ có thể tiếp tục bổ sung và chỉnh sửa nội dung bài học.';
                    if (confirmBtn) confirmBtn.className = 'btn btn-warning text-dark px-4';
                    if (btnIcon) btnIcon.className = 'fa-solid fa-file-pen me-1';
                    if (btnText) btnText.textContent = 'Chuyển về Draft';
                }

                if (courseStatusModal) {
                    courseStatusModal.show();
                }
            });
        });

        document.getElementById('confirmCourseStatusBtn')?.addEventListener('click', function() {
            if (pendingCourseForm) {
                pendingCourseForm.submit();
            }
        });
    });
</script>

</body>
</html>
