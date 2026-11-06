<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Course Detail - LMS Admin</title>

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
                    <h4 class="fw-bold mb-1">Course Detail &amp; Update</h4>
                    <p class="text-muted small mb-0">Xem và trực tiếp cập nhật các thông tin khóa học: tiêu đề, danh mục, giá, ảnh đại diện, mô tả, module và bài học.</p>
                </div>

                <div class="d-flex gap-2 flex-wrap">
                    <%-- Publish button (show if not published) --%>
                    <c:if test="${course.status != 'PUBLISHED'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/courses" id="publishCourseForm">
                            <input type="hidden" name="action" value="publish">
                            <input type="hidden" name="id" value="${course.courseId}">
                            <input type="hidden" name="from" value="detail">
                            <button type="button" id="btnPublish${course.courseId}"
                                    class="btn btn-outline-success btn-course-status"
                                    data-form="publishCourseForm"
                                    data-action="publish"
                                    data-id="${course.courseId}"
                                    data-title="<c:out value='${course.title}'/>">
                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>
                                Publish Course
                            </button>
                        </form>
                    </c:if>

                    <%-- Draft button (show if not draft) --%>
                    <c:if test="${course.status != 'DRAFT'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/courses" id="draftCourseForm">
                            <input type="hidden" name="action" value="draft">
                            <input type="hidden" name="id" value="${course.courseId}">
                            <input type="hidden" name="from" value="detail">
                            <button type="button" id="btnDraft${course.courseId}"
                                    class="btn btn-outline-warning text-dark btn-course-status"
                                    data-form="draftCourseForm"
                                    data-action="draft"
                                    data-id="${course.courseId}"
                                    data-title="<c:out value='${course.title}'/>">
                                <i class="fa-solid fa-file-pen me-1"></i>
                                Revert to Draft
                            </button>
                        </form>
                    </c:if>

                    <%-- Back to Course List --%>
                    <a href="${pageContext.request.contextPath}/admin/courses" class="btn btn-outline-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i>
                        Back to Course List
                    </a>
                </div>
            </div>

            <%-- Alert messages --%>
            <div id="fileErrorAlert" class="alert alert-danger alert-dismissible fade show d-none" role="alert">
                <i class="fa-solid fa-circle-exclamation me-2"></i>
                <span id="fileErrorMessage"></span>
                <button type="button" class="btn-close" onclick="this.parentElement.classList.add('d-none')"></button>
            </div>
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

            <%-- Card 1: Course Information & Update Form --%>
            <div class="admin-card mb-4">
                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-circle-info me-2 text-primary"></i>Course Information &amp; Update (Thông tin &amp; Cập nhật khóa học)
                    </h6>
                    <span class="badge text-bg-light border">ID: #${course.courseId}</span>
                </div>

                <div class="admin-card-body">
                    <form method="post" action="${pageContext.request.contextPath}/admin/courses" id="updateCourseForm" enctype="multipart/form-data">
                        <input type="hidden" name="action" value="updateCourse">
                        <input type="hidden" name="id" value="${course.courseId}">

                        <div class="row g-4 align-items-start">

                            <%-- Cột trái: Thumbnail & Trạng thái --%>
                            <div class="col-lg-3 text-center">
                                <div class="rounded border bg-light d-flex align-items-center justify-content-center shadow-sm mx-auto overflow-hidden"
                                     style="width: 100%; max-width: 220px; height: 140px;" id="thumbnailContainer">
                                    <c:choose>
                                        <c:when test="${not empty course.thumbnail}">
                                            <c:set var="resolvedThumb" value="${course.thumbnail.startsWith('http') ? course.thumbnail : pageContext.request.contextPath.concat('/').concat(course.thumbnail)}" />
                                            <img src="${resolvedThumb}" alt="Course Thumbnail" id="detailThumbnailImg"
                                                 style="width: 100%; height: 100%; object-fit: cover;"
                                                 onerror="this.style.display='none'; document.getElementById('thumbPlaceholder').classList.remove('d-none'); document.getElementById('thumbPlaceholder').classList.add('d-flex');">
                                            <div id="thumbPlaceholder" class="d-none align-items-center justify-content-center w-100 h-100">
                                                <i class="fa-solid fa-graduation-cap fa-3x text-primary"></i>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <img id="detailThumbnailImg" class="d-none w-100 h-100" style="object-fit: cover;" alt="Course Thumbnail">
                                            <div id="thumbPlaceholder" class="d-flex align-items-center justify-content-center w-100 h-100">
                                                <i class="fa-solid fa-graduation-cap fa-3x text-primary"></i>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="mt-2 text-center">
                                    <label for="detailThumbnailInput" class="btn btn-sm btn-outline-primary mb-1">
                                        <i class="fa-solid fa-camera me-1"></i> Chọn ảnh từ máy
                                    </label>
                                    <input type="file" id="detailThumbnailInput" name="thumbnail" class="d-none"
                                           accept="image/png,image/jpeg,image/gif,image/webp">
                                    <div class="form-text" style="font-size: 11px;">
                                        JPG, PNG, GIF, WEBP (Tối đa 5MB)
                                    </div>
                                    <div id="thumbnailFileName" class="small text-muted text-truncate mx-auto" style="max-width: 200px;"></div>
                                </div>

                                <div class="mt-3">
                                    <c:choose>
                                        <c:when test="${course.status == 'PUBLISHED'}">
                                            <span class="badge text-bg-success px-3 py-2 fs-6">
                                                <i class="fa-solid fa-circle-check me-1"></i>Published
                                            </span>
                                        </c:when>
                                        <c:when test="${course.status == 'DRAFT'}">
                                            <span class="badge text-bg-warning px-3 py-2 fs-6 text-dark">
                                                <i class="fa-solid fa-file-pen me-1"></i>Draft
                                            </span>
                                        </c:when>
                                        <c:when test="${course.status == 'ARCHIVED'}">
                                            <span class="badge text-bg-secondary px-3 py-2 fs-6">
                                                <i class="fa-solid fa-box-archive me-1"></i>Archived
                                            </span>
                                        </c:when>
                                        <c:when test="${course.status == 'INACTIVE'}">
                                            <span class="badge text-bg-danger px-3 py-2 fs-6">
                                                <i class="fa-solid fa-circle-xmark me-1"></i>Inactive
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge text-bg-light border px-3 py-2 fs-6">
                                                <c:out value="${course.status}"/>
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="mt-3 text-start small">
                                    <div class="mb-1 text-muted">
                                        <i class="fa-solid fa-layer-group text-primary me-1"></i><strong>${courseRow.moduleCount}</strong> modules
                                    </div>
                                    <div class="mb-1 text-muted">
                                        <i class="fa-solid fa-file-lines text-info me-1"></i><strong>${course.lessonCount}</strong> lessons
                                    </div>
                                    <div class="text-muted">
                                        <i class="fa-solid fa-users text-success me-1"></i><strong>${course.studentCount}</strong> enrolled students
                                    </div>
                                </div>
                            </div>

                            <%-- Cột phải: Form chỉnh sửa các trường --%>
                            <div class="col-lg-9">
                                <div class="row g-3">

                                    <%-- Course Title --%>
                                    <div class="col-12">
                                        <label for="detailTitle" class="form-label fw-semibold">
                                            Course Title (Tên khóa học) <span class="text-danger">*</span>
                                        </label>
                                        <input type="text" class="form-control fs-6" id="detailTitle" name="title"
                                               required maxlength="200"
                                               value="<c:out value='${course.title}'/>">
                                    </div>

                                    <%-- Category --%>
                                    <div class="col-md-6">
                                        <label for="detailCategory" class="form-label fw-semibold">
                                            Category (Danh mục) <span class="text-danger">*</span>
                                        </label>
                                        <select class="form-select" id="detailCategory" name="categoryId" required>
                                            <option value="">-- Chọn danh mục --</option>
                                            <c:forEach items="${categories}" var="cat">
                                                <option value="${cat.settingId}" ${course.categoryId == cat.settingId ? 'selected' : ''}>
                                                    <c:out value="${cat.settingName}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <%-- Price --%>
                                    <div class="col-md-6">
                                        <label for="detailPrice" class="form-label fw-semibold">
                                            Price (Học phí) <span class="text-danger">*</span>
                                        </label>
                                        <div class="input-group">
                                            <input type="number" step="any" min="0" class="form-control" id="detailPrice" name="price"
                                                   required placeholder="0"
                                                   value="<c:out value='${course.price}'/>">
                                            <span class="input-group-text">₫ (VND)</span>
                                        </div>
                                        <div class="form-text">Nhập số thực &ge; 0 (VD: 499000, hoặc 0 nếu miễn phí).</div>
                                    </div>

                                    <%-- Assigned Expert --%>
                                    <div class="col-md-12">
                                        <label for="detailExpert" class="form-label fw-semibold">
                                            Assigned Expert (Giảng viên phụ trách)
                                        </label>
                                        <select class="form-select" id="detailExpert" name="expertId">
                                            <option value="">-- Chọn Giảng viên phụ trách --</option>
                                            <c:forEach items="${experts}" var="exp">
                                                <option value="${exp.userId}" ${course.createdBy == exp.userId ? 'selected' : ''}>
                                                    <c:out value="${exp.fullName}"/> (<c:out value="${exp.email}"/>)
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <%-- Course Description --%>
                                    <div class="col-12">
                                        <label for="detailDescription" class="form-label fw-semibold">
                                            Course Description (Mô tả khóa học)
                                        </label>
                                        <textarea class="form-control" id="detailDescription" name="description" rows="4"
                                                  placeholder="Nhập mô tả khóa học..."><c:out value="${course.description}"/></textarea>
                                    </div>

                                </div>

                                <div class="mt-4 pt-3 border-top text-end">
                                    <button type="submit" class="btn btn-primary px-4 py-2 fw-semibold">
                                        <i class="fa-solid fa-floppy-disk me-2"></i>Save Course Information
                                    </button>
                                </div>
                            </div>

                        </div>
                    </form>
                </div>
            </div>

            <%-- Card 2: Course Curriculum (Modules & Lessons) --%>
            <div class="admin-card">
                <div class="admin-card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div class="d-flex align-items-center gap-2">
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-list-check me-2 text-primary"></i>Course Curriculum (Chương &amp; Bài học)
                        </h6>
                        <span class="badge bg-secondary-subtle text-secondary border">
                            ${courseRow.moduleCount} Modules &bull; ${course.lessonCount} Lessons
                        </span>
                    </div>

                    <%-- Nút thêm Module mới --%>
                    <button class="btn btn-sm btn-outline-primary" type="button" data-bs-toggle="collapse" data-bs-target="#addModuleCollapse">
                        <i class="fa-solid fa-plus me-1"></i>Thêm Module / Chương mới
                    </button>
                </div>

                <div class="admin-card-body">

                    <%-- Form thêm Module mới (Collapsible) --%>
                    <div class="collapse mb-3" id="addModuleCollapse">
                        <div class="p-3 border rounded bg-light">
                            <h6 class="fw-bold mb-2 text-primary"><i class="fa-solid fa-folder-plus me-1"></i>Thêm Chương mới cho khóa học</h6>
                            <form method="post" action="${pageContext.request.contextPath}/admin/courses" class="row g-2 align-items-end">
                                <input type="hidden" name="action" value="addModule">
                                <input type="hidden" name="id" value="${course.courseId}">
                                <div class="col-md-9">
                                    <label class="form-label small fw-semibold" for="newModuleTitle">Tên chương mới <span class="text-danger">*</span></label>
                                    <input type="text" class="form-control form-control-sm" id="newModuleTitle" name="moduleTitle"
                                           placeholder="VD: Chương ${courseRow.moduleCount + 1}: Kiến trúc nâng cao" required>
                                </div>
                                <div class="col-md-3">
                                    <button type="submit" class="btn btn-primary btn-sm w-100">
                                        <i class="fa-solid fa-check me-1"></i>Tạo chương
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${empty modules}">
                            <div class="text-center text-muted py-4">
                                <i class="fa-solid fa-folder-open me-2 fa-2x mb-2 d-block"></i>
                                Chưa có chương / bài học nào trong khóa học này. Hãy thêm module hoặc để Expert bổ sung.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="accordion" id="curriculumAccordion">
                                <c:forEach items="${modules}" var="m" varStatus="mst">
                                    <div class="accordion-item mb-3 border rounded shadow-sm">
                                        <h2 class="accordion-header d-flex align-items-center bg-light" id="heading${m.moduleId}">
                                            <button class="accordion-button ${mst.first ? '' : 'collapsed'} fw-semibold bg-light text-dark"
                                                    type="button"
                                                    data-bs-toggle="collapse"
                                                    data-bs-target="#collapse${m.moduleId}"
                                                    aria-expanded="${mst.first ? 'true' : 'false'}"
                                                    aria-controls="collapse${m.moduleId}">
                                                <i class="fa-solid fa-folder-open text-primary me-2"></i>
                                                Module ${m.orderIndex}: <c:out value="${m.title}"/>
                                                <span class="badge bg-white text-secondary border ms-2 small">
                                                    ${fn:length(m.lessons)} bài học
                                                </span>
                                            </button>
                                        </h2>
                                        <div id="collapse${m.moduleId}"
                                             class="accordion-collapse collapse ${mst.first ? 'show' : ''}"
                                             aria-labelledby="heading${m.moduleId}">
                                            <div class="accordion-body p-3">

                                                <%-- Quick Add Lesson Bar --%>
                                                <div class="p-2 mb-3 bg-light rounded border d-flex justify-content-between align-items-center">
                                                    <span class="small fw-semibold text-secondary">
                                                        <i class="fa-solid fa-list-ol me-1"></i>Danh sách bài học của Module ${m.orderIndex}
                                                    </span>
                                                    <button class="btn btn-outline-primary btn-sm py-0 px-2" style="font-size: 12px;"
                                                            type="button" data-bs-toggle="collapse" data-bs-target="#addLessonCollapse${m.moduleId}">
                                                        <i class="fa-solid fa-plus me-1"></i>Thêm bài học
                                                    </button>
                                                </div>

                                                <%-- Form Thêm bài học mới (Collapsible) --%>
                                                <div class="collapse mb-3" id="addLessonCollapse${m.moduleId}">
                                                    <form method="post" action="${pageContext.request.contextPath}/admin/courses" class="p-3 border rounded bg-white row g-2 align-items-end">
                                                        <input type="hidden" name="action" value="addLesson">
                                                        <input type="hidden" name="id" value="${course.courseId}">
                                                        <input type="hidden" name="moduleId" value="${m.moduleId}">
                                                        <div class="col-md-9">
                                                            <label class="form-label small fw-semibold">Tên bài học mới <span class="text-danger">*</span></label>
                                                            <input type="text" class="form-control form-control-sm" name="lessonTitle"
                                                                   placeholder="VD: Bài ${fn:length(m.lessons) + 1}: Hướng dẫn thực hành" required>
                                                        </div>
                                                        <div class="col-md-3">
                                                            <button type="submit" class="btn btn-success btn-sm w-100">
                                                                <i class="fa-solid fa-plus me-1"></i>Lưu bài học
                                                            </button>
                                                        </div>
                                                    </form>
                                                </div>

                                                <c:choose>
                                                    <c:when test="${empty m.lessons}">
                                                        <div class="p-3 text-muted small fst-italic text-center">
                                                            <i class="fa-regular fa-clock me-1"></i>Chưa có bài học nào trong chương này.
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <ul class="list-group list-group-flush">
                                                            <c:forEach items="${m.lessons}" var="lesson" varStatus="lst">
                                                                <li class="list-group-item py-3 px-3 border rounded mb-2 bg-white">
                                                                    <div class="d-flex align-items-center justify-content-between mb-2">
                                                                        <div class="d-flex align-items-center gap-2">
                                                                            <span class="badge bg-light text-dark border">
                                                                                ${m.orderIndex}.${lst.count}
                                                                            </span>
                                                                            <i class="fa-regular fa-file-lines text-primary"></i>
                                                                            <strong class="fs-6"><c:out value="${lesson.title}"/></strong>
                                                                        </div>
                                                                        <small class="text-muted">ID: #${lesson.lessonId}</small>
                                                                    </div>

                                                                    <%-- Form cập nhật nội dung bài học --%>
                                                                    <form method="post" action="${pageContext.request.contextPath}/admin/courses">
                                                                        <input type="hidden" name="action" value="saveLesson">
                                                                        <input type="hidden" name="id" value="${course.courseId}">
                                                                        <input type="hidden" name="lessonId" value="${lesson.lessonId}">

                                                                        <div class="mb-2">
                                                                            <label class="form-label small fw-semibold" for="lessonContent${lesson.lessonId}">Nội dung bài học (Lesson content)</label>
                                                                            <textarea class="form-control form-control-sm" id="lessonContent${lesson.lessonId}"
                                                                                      name="content" rows="4"
                                                                                      placeholder="Nhập nội dung bài học hoặc tóm tắt..."><c:out value="${lesson.content}"/></textarea>
                                                                        </div>

                                                                        <div class="row g-2 align-items-end">
                                                                            <div class="col-md-9">
                                                                                <label class="form-label small fw-semibold" for="lessonVideo${lesson.lessonId}">Video URL (Youtube Embed link)</label>
                                                                                <input class="form-control form-control-sm" type="url" id="lessonVideo${lesson.lessonId}"
                                                                                       name="videoUrl" value="<c:out value='${lesson.videoUrl}'/>"
                                                                                       placeholder="https://www.youtube.com/embed/...">
                                                                            </div>
                                                                            <div class="col-md-3 d-grid">
                                                                                <button class="btn btn-outline-primary btn-sm" type="submit">
                                                                                    <i class="fa-solid fa-floppy-disk me-1"></i>Save Lesson
                                                                                </button>
                                                                            </div>
                                                                        </div>
                                                                    </form>
                                                                </li>
                                                            </c:forEach>
                                                        </ul>
                                                    </c:otherwise>
                                                </c:choose>

                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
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

    // Preview thumbnail khi chọn file mới từ máy
    const thumbInput = document.getElementById('detailThumbnailInput');
    const thumbImg = document.getElementById('detailThumbnailImg');
    const thumbPlaceholder = document.getElementById('thumbPlaceholder');
    const thumbFileName = document.getElementById('thumbnailFileName');

    if (thumbInput) {
        thumbInput.addEventListener('change', function () {
            const file = this.files && this.files[0];
            if (!file) return;

            if (file.size > 5 * 1024 * 1024) {
                const errAlert = document.getElementById('fileErrorAlert');
                const errMsg = document.getElementById('fileErrorMessage');
                if (errAlert && errMsg) {
                    errMsg.textContent = 'Dung lượng ảnh đại diện không được vượt quá 5MB!';
                    errAlert.classList.remove('d-none');
                }
                this.value = '';
                return;
            } else {
                const errAlert = document.getElementById('fileErrorAlert');
                if (errAlert) errAlert.classList.add('d-none');
            }

            if (thumbFileName) thumbFileName.textContent = file.name;
            const reader = new FileReader();
            reader.onload = function (e) {
                thumbImg.src = e.target.result;
                thumbImg.style.display = 'block';
                thumbImg.classList.remove('d-none');
                if (thumbPlaceholder) {
                    thumbPlaceholder.classList.remove('d-flex');
                    thumbPlaceholder.classList.add('d-none');
                    thumbPlaceholder.style.display = 'none';
                }
            };
            reader.readAsDataURL(file);
        });
    }
</script>

</body>
</html>
