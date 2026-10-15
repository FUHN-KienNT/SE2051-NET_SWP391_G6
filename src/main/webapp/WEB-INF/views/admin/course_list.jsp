<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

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
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-book-open me-2 text-primary"></i>Course List
                    </h6>
                    <c:if test="${not empty totalCourses}">
                        <span class="badge bg-primary-subtle text-primary border">
                            Total: ${totalCourses} courses
                        </span>
                    </c:if>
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
                                    <th>ID</th>
                                    <th>Course Title</th>
                                    <th>Category</th>
                                    <th>Instructor</th>
                                    <th class="text-center">Curriculum</th>
                                    <th class="text-center">Students</th>
                                    <th>Status</th>
                                    <th class="text-center" style="width: 310px; min-width: 310px;">Action</th>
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

                                        <%-- Instructor --%>
                                        <td>
                                            <div class="fw-semibold">
                                                <c:out value="${empty c.course.instructorName ? '-' : c.course.instructorName}"/>
                                            </div>
                                            <c:if test="${not empty c.instructorEmail}">
                                                <small class="text-muted"><c:out value="${c.instructorEmail}"/></small>
                                            </c:if>
                                        </td>

                                        <%-- Modules & Lessons & Quizzes --%>
                                        <td class="text-center">
                                            <div class="d-flex justify-content-center gap-1 flex-wrap">
                                                <span class="badge bg-secondary-subtle text-secondary" title="Modules">
                                                    <i class="fa-solid fa-layer-group me-1"></i>${c.moduleCount} m
                                                </span>
                                                <span class="badge bg-info-subtle text-info" title="Lessons">
                                                    <i class="fa-solid fa-file-lines me-1"></i>${c.course.lessonCount} l
                                                </span>
                                                <span class="badge bg-warning-subtle text-warning-emphasis" title="Quizzes">
                                                    <i class="fa-solid fa-circle-question me-1"></i>${c.quizCount} q
                                                </span>
                                            </div>
                                        </td>

                                        <%-- Students --%>
                                        <td class="text-center">
                                            <span class="fw-semibold">
                                                <i class="fa-solid fa-users me-1 text-muted"></i>${c.course.studentCount}
                                            </span>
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

                                        <%-- Actions: Details | Publish / Draft / Reject --%>
                                        <td class="text-center" style="width: 310px; min-width: 310px;">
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
                                                    <%-- Case 1: PUBLISHED -> Show Draft & Reject --%>
                                                    <c:when test="${c.course.status == 'PUBLISHED'}">
                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Chuyển khóa học này về trạng thái Draft để Giảng viên có thể chỉnh sửa?');">
                                                            <input type="hidden" name="action" value="draft">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnDraft${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-warning btn-action-table text-dark"
                                                                    title="Revert to Draft (Expert can edit and publish again)">
                                                                <i class="fa-solid fa-file-pen me-1"></i>Draft
                                                            </button>
                                                        </form>

                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Từ chối (Reject) khóa học này và chuyển sang Inactive?');">
                                                            <input type="hidden" name="action" value="reject">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnReject${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table"
                                                                    title="Reject course (Expert cannot publish)">
                                                                <i class="fa-solid fa-ban me-1"></i>Reject
                                                            </button>
                                                        </form>
                                                    </c:when>

                                                    <%-- Case 2: DRAFT -> Show Publish & Reject --%>
                                                    <c:when test="${c.course.status == 'DRAFT'}">
                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Xuất bản (Publish) khóa học này?');">
                                                            <input type="hidden" name="action" value="publish">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnPublish${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table"
                                                                    title="Publish course">
                                                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>Publish
                                                            </button>
                                                        </form>

                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Từ chối (Reject) khóa học này và chuyển sang Inactive?');">
                                                            <input type="hidden" name="action" value="reject">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnReject${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table"
                                                                    title="Reject course (Expert cannot publish)">
                                                                <i class="fa-solid fa-ban me-1"></i>Reject
                                                            </button>
                                                        </form>
                                                    </c:when>

                                                    <%-- Case 3: INACTIVE -> Show Publish & Draft --%>
                                                    <c:when test="${c.course.status == 'INACTIVE'}">
                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Xuất bản (Publish) khóa học này?');">
                                                            <input type="hidden" name="action" value="publish">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnPublish${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-success btn-action-table"
                                                                    title="Publish course">
                                                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>Publish
                                                            </button>
                                                        </form>

                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Chuyển khóa học này về trạng thái Draft để Giảng viên có thể chỉnh sửa lại?');">
                                                            <input type="hidden" name="action" value="draft">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnDraft${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-warning btn-action-table text-dark"
                                                                    title="Revert to Draft (Expert can edit and publish again)">
                                                                <i class="fa-solid fa-file-pen me-1"></i>Draft
                                                            </button>
                                                        </form>
                                                    </c:when>

                                                    <%-- Fallback (e.g. ARCHIVED): Show Draft & Reject --%>
                                                    <c:otherwise>
                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Chuyển khóa học này về trạng thái Draft?');">
                                                            <input type="hidden" name="action" value="draft">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnDraft${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-warning btn-action-table text-dark"
                                                                    title="Revert to Draft">
                                                                <i class="fa-solid fa-file-pen me-1"></i>Draft
                                                            </button>
                                                        </form>

                                                        <form action="${pageContext.request.contextPath}/admin/courses"
                                                              method="post" class="m-0 d-inline-block"
                                                              onsubmit="return confirm('Từ chối (Reject) khóa học này?');">
                                                            <input type="hidden" name="action" value="reject">
                                                            <input type="hidden" name="id" value="${c.course.courseId}">
                                                            <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                            <input type="hidden" name="categoryId" value="${categoryId}">
                                                            <input type="hidden" name="status" value="${status}">
                                                            <input type="hidden" name="page" value="${currentPage}">
                                                            <button type="submit" id="btnReject${c.course.courseId}"
                                                                    class="btn btn-sm btn-outline-danger btn-action-table"
                                                                    title="Reject course">
                                                                <i class="fa-solid fa-ban me-1"></i>Reject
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
                                        <td colspan="8" class="text-center text-muted py-4">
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
</script>

</body>
</html>
