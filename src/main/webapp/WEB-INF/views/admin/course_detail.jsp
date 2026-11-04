<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Course Detail - LMS</title>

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

            <c:if test="${not empty successMessage}">
                <div class="alert alert-success" role="status"><c:out value="${successMessage}"/></div>
            </c:if>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></div>
            </c:if>

            <%-- Page heading --%>
            <div class="page-heading d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4>Course Detail</h4>
                    <p>View course overview, curriculum modules, lessons, and statistics.</p>
                </div>

                <div class="d-flex gap-2 flex-wrap">
                    <%-- Publish button (show if not published) --%>
                    <c:if test="${course.status != 'PUBLISHED'}">
                        <form method="post"
                              action="${pageContext.request.contextPath}/admin/courses"
                              onsubmit="return confirm('Xuất bản (Publish) khóa học này?');">
                            <input type="hidden" name="action" value="publish">
                            <input type="hidden" name="id" value="${course.courseId}">
                            <input type="hidden" name="from" value="detail">
                            <button type="submit" id="btnPublish${course.courseId}"
                                    class="btn btn-outline-success">
                                <i class="fa-solid fa-cloud-arrow-up me-1"></i>
                                Publish Course
                            </button>
                        </form>
                    </c:if>

                    <%-- Draft button (show if not draft) --%>
                    <c:if test="${course.status != 'DRAFT'}">
                        <form method="post"
                              action="${pageContext.request.contextPath}/admin/courses"
                              onsubmit="return confirm('Chuyển khóa học này về trạng thái Draft để Giảng viên có thể chỉnh sửa?');">
                            <input type="hidden" name="action" value="draft">
                            <input type="hidden" name="id" value="${course.courseId}">
                            <input type="hidden" name="from" value="detail">
                            <button type="submit" id="btnDraft${course.courseId}"
                                    class="btn btn-outline-warning text-dark">
                                <i class="fa-solid fa-file-pen me-1"></i>
                                Revert to Draft
                            </button>
                        </form>
                    </c:if>

                    <%-- Reject button (show if not inactive) --%>
                    <c:if test="${course.status != 'INACTIVE'}">
                        <form method="post"
                              action="${pageContext.request.contextPath}/admin/courses"
                              onsubmit="return confirm('Từ chối (Reject) khóa học này và chuyển sang Inactive?');">
                            <input type="hidden" name="action" value="reject">
                            <input type="hidden" name="id" value="${course.courseId}">
                            <input type="hidden" name="from" value="detail">
                            <button type="submit" id="btnReject${course.courseId}"
                                    class="btn btn-outline-danger">
                                <i class="fa-solid fa-ban me-1"></i>
                                Reject Course
                            </button>
                        </form>
                    </c:if>

                    <%-- Back to Course List --%>
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/courses">
                        <input type="hidden" name="action" value="list">
                        <button type="submit" class="btn btn-outline-secondary">
                            <i class="fa-solid fa-arrow-left me-1"></i>
                            Back to Course List
                        </button>
                    </form>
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

            <%-- Card 1: Course Overview --%>
            <div class="admin-card mb-4">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-circle-info me-2 text-primary"></i>Course Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <div class="row g-4 align-items-start">

                        <!-- Icon / Illustration & Status -->
                        <div class="col-md-3 text-center">
                            <div class="rounded border bg-light d-inline-flex align-items-center justify-content-center shadow-sm"
                                 style="width:140px;height:140px;">
                                <i class="fa-solid fa-graduation-cap fa-4x text-primary"></i>
                            </div>

                            <div class="mt-3">
                                <c:choose>
                                    <c:when test="${course.status == 'PUBLISHED'}">
                                        <span class="badge text-bg-success px-3 py-2">
                                            <i class="fa-solid fa-circle-check me-1"></i>Published
                                        </span>
                                    </c:when>
                                    <c:when test="${course.status == 'DRAFT'}">
                                        <span class="badge text-bg-warning px-3 py-2">
                                            <i class="fa-solid fa-file-pen me-1"></i>Draft
                                        </span>
                                    </c:when>
                                    <c:when test="${course.status == 'ARCHIVED'}">
                                        <span class="badge text-bg-secondary px-3 py-2">
                                            <i class="fa-solid fa-box-archive me-1"></i>Archived
                                        </span>
                                    </c:when>
                                    <c:when test="${course.status == 'INACTIVE'}">
                                        <span class="badge text-bg-danger px-3 py-2">
                                            <i class="fa-solid fa-circle-xmark me-1"></i>Inactive
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge text-bg-light border px-3 py-2">
                                            <c:out value="${course.status}"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- Course Details -->
                        <div class="col-md-9">
                            <table class="table table-borderless mb-0">
                                <tbody>
                                <tr>
                                    <th class="text-muted" style="width:180px;">Course ID</th>
                                    <td class="fw-semibold">#<c:out value="${course.courseId}"/></td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Course Title</th>
                                    <td>
                                        <span class="fs-5 fw-bold text-dark"><c:out value="${course.title}"/></span>
                                    </td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Category</th>
                                    <td>
                                        <span class="badge text-bg-light border">
                                            <c:out value="${empty course.categoryName ? 'Uncategorized' : course.categoryName}"/>
                                        </span>
                                    </td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Instructor</th>
                                    <td class="fw-semibold">
                                        <c:out value="${empty course.instructorName ? '-' : course.instructorName}"/>
                                    </td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Instructor Email</th>
                                    <td>
                                        <c:out value="${empty courseRow.instructorEmail ? '-' : courseRow.instructorEmail}"/>
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <hr class="my-4 text-secondary opacity-25">

                    <%-- Quick Metrics Row --%>
                    <div class="row g-3">
                        <div class="col-sm-6 col-lg-3">
                            <div class="p-3 bg-light rounded border text-center">
                                <div class="text-muted small mb-1">
                                    <i class="fa-solid fa-layer-group me-1 text-primary"></i>Total Modules
                                </div>
                                <h4 class="fw-bold mb-0 text-dark"><c:out value="${courseRow.moduleCount}"/></h4>
                            </div>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <div class="p-3 bg-light rounded border text-center">
                                <div class="text-muted small mb-1">
                                    <i class="fa-solid fa-file-lines me-1 text-info"></i>Total Lessons
                                </div>
                                <h4 class="fw-bold mb-0 text-dark"><c:out value="${course.lessonCount}"/></h4>
                            </div>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <div class="p-3 bg-light rounded border text-center">
                                <div class="text-muted small mb-1">
                                    <i class="fa-solid fa-circle-question me-1 text-warning"></i>Total Quizzes
                                </div>
                                <h4 class="fw-bold mb-0 text-dark"><c:out value="${courseRow.quizCount}"/></h4>
                            </div>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <div class="p-3 bg-light rounded border text-center">
                                <div class="text-muted small mb-1">
                                    <i class="fa-solid fa-users me-1 text-success"></i>Enrolled Students
                                </div>
                                <h4 class="fw-bold mb-0 text-dark"><c:out value="${course.studentCount}"/></h4>
                            </div>
                        </div>
                    </div>

                </div>
            </div>

            <%-- Card 2: Curriculum Structure (Modules & Lessons) --%>
            <div class="admin-card">
                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-list-check me-2 text-primary"></i>Course Curriculum
                    </h6>
                    <span class="badge bg-secondary-subtle text-secondary border">
                        ${courseRow.moduleCount} Modules &bull; ${course.lessonCount} Lessons
                    </span>
                </div>

                <div class="admin-card-body">
                    <c:choose>
                        <c:when test="${empty modules}">
                            <div class="text-center text-muted py-4">
                                <i class="fa-solid fa-folder-open me-2"></i>
                                No curriculum modules found for this course.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="accordion" id="curriculumAccordion">
                                <c:forEach items="${modules}" var="m" varStatus="mst">
                                    <div class="accordion-item mb-2 border rounded">
                                        <h2 class="accordion-header" id="heading${m.moduleId}">
                                            <button class="accordion-button ${mst.first ? '' : 'collapsed'} fw-semibold bg-light"
                                                    type="button"
                                                    data-bs-toggle="collapse"
                                                    data-bs-target="#collapse${m.moduleId}"
                                                    aria-expanded="${mst.first ? 'true' : 'false'}"
                                                    aria-controls="collapse${m.moduleId}">
                                                <i class="fa-solid fa-folder-open text-primary me-2"></i>
                                                Module ${m.orderIndex}: <c:out value="${m.title}"/>
                                                <span class="badge bg-white text-dark border ms-2 small">
                                                    ${fn:length(m.lessons)} lessons
                                                </span>
                                            </button>
                                        </h2>
                                        <div id="collapse${m.moduleId}"
                                             class="accordion-collapse collapse ${mst.first ? 'show' : ''}"
                                             aria-labelledby="heading${m.moduleId}"
                                             data-bs-parent="#curriculumAccordion">
                                            <div class="accordion-body p-0">
                                                <c:choose>
                                                    <c:when test="${empty m.lessons}">
                                                        <div class="p-3 text-muted small fst-italic">
                                                            <i class="fa-regular fa-clock me-1"></i>No lessons have been created for this module yet.
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <ul class="list-group list-group-flush">
                                                            <c:forEach items="${m.lessons}" var="lesson" varStatus="lst">
                                                                <li class="list-group-item py-3 px-3">
                                                                    <div class="d-flex align-items-center gap-2 mb-2">
                                                                        <span class="badge bg-light text-muted border">
                                                                            ${m.orderIndex}.${lst.count}
                                                                        </span>
                                                                        <i class="fa-regular fa-file-lines text-primary"></i>
                                                                        <strong><c:out value="${lesson.title}"/></strong>
                                                                    </div>
                                                                    <form method="post" action="${pageContext.request.contextPath}/admin/courses">
                                                                        <input type="hidden" name="action" value="saveLesson">
                                                                        <input type="hidden" name="id" value="${course.courseId}">
                                                                        <input type="hidden" name="lessonId" value="${lesson.lessonId}">
                                                                        <div class="mb-2">
                                                                            <label class="form-label small" for="lessonContent${lesson.lessonId}">Lesson content</label>
                                                                            <textarea class="form-control" id="lessonContent${lesson.lessonId}"
                                                                                      name="content" rows="5"
                                                                                      placeholder="Nhập nội dung bài học (có thể dùng HTML)"><c:out value="${lesson.content}"/></textarea>
                                                                        </div>
                                                                        <div class="row g-2 align-items-end">
                                                                            <div class="col-md-9">
                                                                                <label class="form-label small" for="lessonVideo${lesson.lessonId}">Video URL</label>
                                                                                <input class="form-control" type="url" id="lessonVideo${lesson.lessonId}"
                                                                                       name="videoUrl" value="<c:out value='${lesson.videoUrl}'/>"
                                                                                       placeholder="https://www.youtube.com/embed/...">
                                                                            </div>
                                                                                      
<!--                                                                            <div class="col-md-3 d-grid">
                                                                                <button class="btn btn-primary" type="submit">
                                                                                    <i class="fa-solid fa-floppy-disk me-1"></i>Save lesson
                                                                                </button>
                                                                            </div>-->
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