<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- Header (Navbar, HTML head, CSS) -->
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Khóa học của tôi - LMS" />
    <jsp:param name="customCss" value="assets/css/my-courses.css" />
    <jsp:param name="activeNav" value="my-courses" />
</jsp:include>

<main class="my-courses-page flex-grow-1 py-4">
    <div class="container">

        <!-- ══════════════════════════════════════════════
             1. PAGE TITLE & DESCRIPTION
             ══════════════════════════════════════════════ -->
        <section class="mb-3">
            <h1 class="mc-page-title">Khóa học của tôi</h1>
            <p class="mc-page-desc">Theo dõi tiến độ và tiếp tục hành trình học tập của bạn.</p>
        </section>

        <!-- ══════════════════════════════════════════════
             2. STATISTICS CARDS (4 cột)
             ══════════════════════════════════════════════ -->
        <section class="row g-3 mb-3">
            <!-- Tất cả khóa học -->
            <div class="col-6 col-lg-3">
                <div class="mc-stat-card">
                    <div>
                        <div class="mc-stat-label">Tất cả khóa học</div>
                        <div class="mc-stat-value blue"><c:out value="${totalCourses}" /></div>
                    </div>
                    <div class="mc-stat-icon blue">
                        <i class="bi bi-journal-bookmark"></i>
                    </div>
                </div>
            </div>
            <!-- Đang học -->
            <div class="col-6 col-lg-3">
                <div class="mc-stat-card">
                    <div>
                        <div class="mc-stat-label">Đang học</div>
                        <div class="mc-stat-value blue"><c:out value="${inProgressCount}" /></div>
                    </div>
                    <div class="mc-stat-icon blue">
                        <i class="bi bi-play-circle"></i>
                    </div>
                </div>
            </div>
            <!-- Chưa bắt đầu -->
            <div class="col-6 col-lg-3">
                <div class="mc-stat-card">
                    <div>
                        <div class="mc-stat-label">Chưa bắt đầu</div>
                        <div class="mc-stat-value gray"><c:out value="${notStartedCount}" /></div>
                    </div>
                    <div class="mc-stat-icon gray">
                        <i class="bi bi-bookmark"></i>
                    </div>
                </div>
            </div>
            <!-- Đã hoàn thành -->
            <div class="col-6 col-lg-3">
                <div class="mc-stat-card">
                    <div>
                        <div class="mc-stat-label">Đã hoàn thành</div>
                        <div class="mc-stat-value green"><c:out value="${completedCount}" /></div>
                    </div>
                    <div class="mc-stat-icon green">
                        <i class="bi bi-patch-check-fill"></i>
                    </div>
                </div>
            </div>
        </section>

        <!-- ══════════════════════════════════════════════
             3. TOOLBAR: Search + Filters + Sort + View Toggle
             ══════════════════════════════════════════════ -->
        <section class="mc-toolbar mb-4">
            <div class="row g-2 align-items-center">
                <!-- Tìm kiếm -->
                <div class="col-12 col-md-3">
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-search"></i></span>
                        <input type="text" class="form-control" id="mcSearchInput"
                               placeholder="Tìm kiếm theo tên khóa học...">
                    </div>
                </div>
                <!-- Lọc trạng thái -->
                <div class="col-6 col-md-2">
                    <select class="form-select" id="mcStatusFilter">
                        <option value="">Tất cả trạng thái</option>
                        <option value="Đang học">Đang học</option>
                        <option value="Chưa bắt đầu">Chưa bắt đầu</option>
                        <option value="Đã hoàn thành">Đã hoàn thành</option>
                    </select>
                </div>
                <!-- Lọc danh mục -->
                <div class="col-6 col-md-2">
                    <select class="form-select" id="mcCategoryFilter">
                        <option value="">Tất cả danh mục</option>
                        <option value="Phát triển Web">Phát triển Web</option>
                        <option value="Lập trình">Lập trình</option>
                        <option value="Cơ sở dữ liệu">Cơ sở dữ liệu</option>
                    </select>
                </div>
                <!-- Sắp xếp -->
                <div class="col-8 col-md-3">
                    <select class="form-select" id="mcSortSelect">
                        <option value="">Sắp xếp mặc định</option>
                        <option value="name-asc">Tên A → Z</option>
                        <option value="name-desc">Tên Z → A</option>
                        <option value="progress-asc">Tiến độ tăng dần</option>
                        <option value="progress-desc">Tiến độ giảm dần</option>
                    </select>
                </div>
                <!-- View toggle -->
                <div class="col-4 col-md-2 text-end">
                    <div class="btn-group mc-view-toggle" role="group">
                        <button type="button" class="btn active" id="mcViewGrid" title="Dạng lưới">
                            <i class="bi bi-grid-3x3-gap-fill"></i>
                        </button>
                        <button type="button" class="btn" id="mcViewList" title="Dạng danh sách">
                            <i class="bi bi-list-ul"></i>
                        </button>
                    </div>
                </div>
            </div>
        </section>

        <!-- ══════════════════════════════════════════════
             4. COURSE CARDS GRID
             ══════════════════════════════════════════════ -->
        <section class="row g-3 mb-4" id="mcCourseGrid">
            <c:forEach var="course" items="${myCourses}">

                <%-- Determine CSS color class --%>
                <c:set var="colorClass" value="blue" />
                <c:set var="badgeClass" value="in-progress" />
                <c:if test="${course.status == 'Chưa bắt đầu'}">
                    <c:set var="colorClass" value="gray" />
                    <c:set var="badgeClass" value="not-started" />
                </c:if>
                <c:if test="${course.status == 'Đã hoàn thành'}">
                    <c:set var="colorClass" value="green" />
                    <c:set var="badgeClass" value="completed" />
                </c:if>

                <div class="col-12 col-md-6 col-lg-4 mc-course-col"
                     data-title="${course.title}"
                     data-status="${course.status}"
                     data-category="${course.categoryName}"
                     data-progress="${course.progressPercent}">
                    <div class="mc-card">
                        <!-- Thumbnail -->
                        <div class="mc-thumb-wrapper">
                            <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                 alt="${course.title}"
                                 onerror="this.style.display='none'">
                            <span class="mc-status-badge ${badgeClass}">
                                <c:out value="${course.status}" />
                            </span>
                        </div>

                        <!-- Card body -->
                        <div class="mc-card-body">
                            <!-- Category -->
                            <span class="mc-category-tag"><c:out value="${course.categoryName}" /></span>

                            <!-- Title -->
                            <h5 class="mc-title"><c:out value="${course.title}" /></h5>

                            <!-- Instructor -->
                            <div class="mc-instructor">
                                <i class="bi bi-person"></i>
                                Giảng viên: <c:out value="${course.expertName}" />
                            </div>

                            <!-- Progress info -->
                            <div class="mc-progress-info">
                                <span class="mc-progress-lessons">
                                    <c:out value="${course.completedLessons}" />/<c:out value="${course.totalLessons}" /> bài học
                                </span>
                                <span class="mc-progress-percent ${colorClass}">
                                    <c:out value="${course.progressPercent}" />%
                                </span>
                            </div>

                            <!-- Progress bar -->
                            <div class="mc-progress-bar">
                                <div class="mc-bar-fill ${colorClass}"
                                     style="width: ${course.progressPercent}%"></div>
                            </div>

                            <!-- Action button -->
                            <c:choose>
                                <c:when test="${course.status == 'Đang học'}">
                                    <a href="${pageContext.request.contextPath}/lesson?courseId=${course.courseId}&lessonId=${not empty course.lastLessonId ? course.lastLessonId : 1}"
                                       class="mc-btn-continue">
                                        <i class="bi bi-play-fill"></i> Tiếp tục học
                                    </a>
                                </c:when>
                                <c:when test="${course.status == 'Chưa bắt đầu'}">
                                    <a href="${pageContext.request.contextPath}/lesson?courseId=${course.courseId}&lessonId=1"
                                       class="mc-btn-start">
                                        <i class="bi bi-play-circle"></i> Bắt đầu học
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/lesson?courseId=${course.courseId}&lessonId=1"
                                       class="mc-btn-review">
                                        <i class="bi bi-arrow-counterclockwise"></i> Xem lại khóa học
                                    </a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </section>

        <!-- ══════════════════════════════════════════════
             5. PAGINATION
             ══════════════════════════════════════════════ -->
        <section class="mc-pagination-wrapper mb-2">
            <div class="mc-pagination-info" id="mcPaginationInfo">
                Hiển thị 1 - <c:out value="${totalCourses}" /> trong tổng số <c:out value="${totalCourses}" /> khóa học
            </div>
            <nav>
                <ul class="pagination mc-pagination mb-0">
                    <li class="page-item disabled">
                        <a class="page-link" href="#"><i class="bi bi-chevron-left"></i> Trang trước</a>
                    </li>
                    <li class="page-item active">
                        <a class="page-link" href="#">1</a>
                    </li>
                    <li class="page-item">
                        <a class="page-link" href="#">2</a>
                    </li>
                    <li class="page-item disabled">
                        <a class="page-link" href="#">Trang sau <i class="bi bi-chevron-right"></i></a>
                    </li>
                </ul>
            </nav>
        </section>

    </div>
</main>

<!-- Footer (chung cho toàn bộ project) -->
<jsp:include page="/WEB-INF/views/common/footer-mycourses.jsp" />

<!-- Custom JS -->
<script src="${pageContext.request.contextPath}/assets/js/my-courses.js"></script>
