<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý bài học - LMS" />
    <jsp:param name="customCss" value="assets/css/expert-lesson-management.css" />
    <jsp:param name="activeNav" value="lesson-management" />
</jsp:include>

<main class="expert-lessons flex-grow-1 py-4">
    <div class="container">
        <section class="lesson-page-heading d-flex align-items-center gap-3">
            <span class="lesson-heading-icon"><i class="bi bi-journal-text"></i></span>
            <div class="flex-grow-1">
                <h1 class="lesson-heading-title">Quản lý bài học</h1>
                <p class="lesson-heading-description mb-0">
                    Quản lý, theo dõi và tổ chức bài học trong các khóa học phụ trách.
                </p>
            </div>
            <a href="${pageContext.request.contextPath}/expert/lesson/create"
               class="btn btn-primary d-flex align-items-center gap-2 flex-shrink-0 lesson-create-btn ms-auto">
                <i class="bi bi-plus-lg"></i> Tạo bài học
            </a>
        </section>

        <!-- Alert thông báo xóa -->
        <c:if test="${not empty deleteSuccess}">
            <div class="alert alert-success alert-dismissible fade show mt-3" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i><c:out value="${deleteSuccess}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty deleteError}">
            <div class="alert alert-danger alert-dismissible fade show mt-3" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${deleteError}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty createSuccess}">
            <div class="alert alert-success alert-dismissible fade show mt-3" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i><c:out value="${createSuccess}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>

        <section class="row g-3 lesson-statistics">
            <div class="col-12 col-md-6">
                <article class="lesson-stat-card">
                    <div>
                        <div class="lesson-stat-label">Tổng số bài học</div>
                        <div class="lesson-stat-value"><c:out value="${statistics.totalLessons}" /></div>
                    </div>
                    <span class="lesson-stat-icon blue"><i class="bi bi-journal-text"></i></span>
                </article>
            </div>
            <div class="col-12 col-md-6">
                <article class="lesson-stat-card">
                    <div>
                        <div class="lesson-stat-label">Khóa học phụ trách</div>
                        <div class="lesson-stat-value"><c:out value="${statistics.totalCourses}" /></div>
                    </div>
                    <span class="lesson-stat-icon slate"><i class="bi bi-mortarboard"></i></span>
                </article>
            </div>
        </section>

        <section class="lesson-panel lesson-filter-panel">
            <div class="d-flex align-items-center justify-content-between gap-2 mb-3">
                <h2 class="lesson-panel-title mb-0">
                    <i class="bi bi-funnel me-2"></i>Bộ lọc &amp; Tìm kiếm bài học
                </h2>
                <span class="lesson-filter-hint">Tìm theo tên, khóa học và Module</span>
            </div>
            <form class="row g-2 align-items-center" method="get"
                  action="${pageContext.request.contextPath}/expert/lessons">
                <div class="col-12 col-md-6 col-lg-4">
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-search"></i></span>
                        <input class="form-control" name="keyword" type="search"
                               value="<c:out value='${keyword}' />"
                               placeholder="Tìm kiếm theo tên bài học..." aria-label="Tìm tên bài học">
                    </div>
                </div>
                <div class="col-12 col-sm-6 col-lg-3">
                    <select class="form-select" id="filterCourse" name="courseId"
                            aria-label="Lọc theo khóa học">
                        <option value="">Tất cả khóa học</option>
                        <c:forEach var="course" items="${courses}">
                            <option value="${course.courseId}"
                                ${selectedCourseId == course.courseId ? 'selected' : ''}>
                                <c:out value="${course.title}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12 col-sm-6 col-lg-3">
                    <select class="form-select" id="filterModule" name="moduleId"
                            aria-label="Lọc theo Module">
                        <option value="">Tất cả Module</option>
                        <c:forEach var="module" items="${modules}">
                            <option value="${module.moduleId}" data-course-id="${module.courseId}"
                                ${selectedModuleId == module.moduleId ? 'selected' : ''}>
                                <c:out value="${module.title}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12 col-lg-2 d-flex gap-2">
                    <button class="btn btn-primary flex-grow-1" type="submit">
                        <i class="bi bi-funnel-fill me-1"></i>Lọc
                    </button>
                    <a class="btn btn-light lesson-reset-button"
                       href="${pageContext.request.contextPath}/expert/lessons"
                       title="Đặt lại bộ lọc" aria-label="Đặt lại bộ lọc">
                        <i class="bi bi-arrow-counterclockwise"></i>
                    </a>
                </div>
            </form>
        </section>

        <section class="lesson-panel lesson-table-panel">
            <div class="lesson-table-heading">
                <h2 class="lesson-panel-title mb-0">Danh sách chi tiết bài học</h2>
                <span class="lesson-result-count">
                    Tổng số: <c:out value="${totalItems}" /> bài học
                </span>
            </div>
            <div class="table-responsive">
                <table class="table lesson-table align-middle mb-0">
                    <thead>
                        <tr>
                            <th scope="col">STT</th>
                            <th scope="col">Tên bài học</th>
                            <th scope="col">Course</th>
                            <th scope="col">Module</th>
                            <th scope="col">Thứ tự</th>
                            <th scope="col" class="text-center">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty lessons}">
                                <c:forEach var="lesson" items="${lessons}" varStatus="status">
                                    <tr>
                                        <td><c:out value="${(currentPage - 1) * pageSize + status.index + 1}" /></td>
                                        <td class="lesson-name-cell"><c:out value="${lesson.title}" /></td>
                                        <td><c:out value="${lesson.courseTitle}" /></td>
                                        <td>
                                            <span class="lesson-module-badge">
                                                <c:out value="${lesson.moduleTitle}" />
                                            </span>
                                        </td>
                                        <td>
                                            <span class="lesson-order-badge">
                                                <c:out value="${lesson.orderIndex}" />
                                            </span>
                                        </td>
                                        <td>
                                            <div class="lesson-row-actions" aria-label="Thao tác bài học">
                                                <a class="lesson-action view" title="Xem" aria-label="Xem"
                                                   href="${pageContext.request.contextPath}/expert/lesson/detail?id=${lesson.lessonId}&mode=view">
                                                    <i class="bi bi-eye" aria-hidden="true"></i>
                                                </a>
                                                <a class="lesson-action edit" title="Sửa" aria-label="Sửa"
                                                   href="${pageContext.request.contextPath}/expert/lesson/detail?id=${lesson.lessonId}&mode=edit">
                                                    <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                </a>
                                                <form method="post" action="${pageContext.request.contextPath}/expert/lessons"
                                                      class="lesson-delete-form" data-lesson-title="<c:out value='${lesson.title}' />">
                                                    <input type="hidden" name="action" value="delete" />
                                                    <input type="hidden" name="lessonId" value="${lesson.lessonId}" />
                                                    <button type="submit" class="lesson-action delete" title="Xóa" aria-label="Xóa">
                                                        <i class="bi bi-trash3" aria-hidden="true"></i>
                                                    </button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6">
                                        <div class="lesson-empty-state">
                                            <i class="bi bi-journal-x" aria-hidden="true"></i>
                                            <strong>
                                                <c:choose>
                                                    <c:when test="${empty keyword and empty selectedCourseId and empty selectedModuleId}">
                                                        Chưa có bài học
                                                    </c:when>
                                                    <c:otherwise>Không tìm thấy bài học phù hợp</c:otherwise>
                                                </c:choose>
                                            </strong>
                                            <span>
                                                <c:choose>
                                                    <c:when test="${empty keyword and empty selectedCourseId and empty selectedModuleId}">
                                                        Các bài học thuộc khóa học bạn phụ trách sẽ hiển thị tại đây.
                                                    </c:when>
                                                    <c:otherwise>Thử thay đổi từ khóa hoặc đặt lại bộ lọc.</c:otherwise>
                                                </c:choose>
                                            </span>
                                        </div>
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
            <c:if test="${totalPages > 1}">
                <nav class="lesson-pagination" aria-label="Phân trang bài học">
                    <ul class="pagination mb-0">
                        <c:url var="previousPageUrl" value="/expert/lessons">
                            <c:param name="keyword" value="${keyword}" />
                            <c:param name="courseId" value="${selectedCourseId}" />
                            <c:param name="moduleId" value="${selectedModuleId}" />
                            <c:param name="page" value="${currentPage - 1}" />
                        </c:url>
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="${previousPageUrl}">‹ Trước</a>
                        </li>
                        <c:forEach var="pageNumber" begin="1" end="${totalPages}">
                            <c:url var="lessonPageUrl" value="/expert/lessons">
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="courseId" value="${selectedCourseId}" />
                                <c:param name="moduleId" value="${selectedModuleId}" />
                                <c:param name="page" value="${pageNumber}" />
                            </c:url>
                            <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${lessonPageUrl}"
                                   aria-current="${pageNumber == currentPage ? 'page' : ''}">
                                    <c:out value="${pageNumber}" />
                                </a>
                            </li>
                        </c:forEach>
                        <c:url var="nextPageUrl" value="/expert/lessons">
                            <c:param name="keyword" value="${keyword}" />
                            <c:param name="courseId" value="${selectedCourseId}" />
                            <c:param name="moduleId" value="${selectedModuleId}" />
                            <c:param name="page" value="${currentPage + 1}" />
                        </c:url>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="${nextPageUrl}">Sau ›</a>
                        </li>
                    </ul>
                </nav>
            </c:if>
        </section>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/js/expert-lesson-management.js"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
