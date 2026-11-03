<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!-- Header (Navbar, HTML head, CSS) -->
        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Student Home - LMS" />
            <jsp:param name="customCss" value="assets/css/student-home.css" />
            <jsp:param name="activeNav" value="home" />
        </jsp:include>

        <main class="student-home flex-grow-1 py-4">
            <div class="container">
                <c:if test="${dashboardError}">
                    <div class="alert alert-warning" role="alert">
                        Chưa tải được dữ liệu dashboard. Vui lòng thử lại sau.
                    </div>
                </c:if>

                <!-- ══════════════════════════════════════════════
             1. WELCOME CARD
             ══════════════════════════════════════════════ -->
                <section class="welcome-card mb-4">
                    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3">
                        <div>
                            <div class="welcome-badge mb-2">
                                <i class="bi bi-patch-check-fill"></i>
                                Học viên chính thức đã xác thực
                            </div>
                            <h1 class="welcome-title">Xin chào, <c:out value="${studentName}" />! 👋</h1>
                            <p class="welcome-description mb-0">
                                Tiếp tục hành trình học tập của bạn và hoàn thành các khóa học đang tham gia. Hệ thống
                                sẵn sàng đồng bộ bài học và bài kiểm tra trắc nghiệm.
                            </p>
                        </div>
                        <div class="flex-shrink-0 mt-2 mt-md-0">
                            <a href="#recommended-courses" class="btn-explore-courses">
                                <i class="bi bi-compass"></i> Khám phá khóa học
                            </a>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════════
             2. 4 STATISTICS CARDS
             ══════════════════════════════════════════════ -->
                <section class="row g-3 mb-4">
                    <!-- Card 1: Khóa học đang học -->
                    <div class="col-12 col-sm-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">KHÓA HỌC ĐANG HỌC</div>
                                <div class="stat-value">
                                    <c:out value="${learningCourseCount}" />
                                </div>
                                <span class="stat-badge blue">
                                    <i class="bi bi-circle-fill" style="font-size: 6px;"></i> Đang theo học
                                </span>
                            </div>
                            <div class="stat-icon blue">
                                <i class="bi bi-journal-bookmark-fill"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Card 2: Khóa đã hoàn thành -->
                    <div class="col-12 col-sm-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">KHÓA ĐÃ HOÀN THÀNH</div>
                                <div class="stat-value">
                                    <c:out value="${completedCourseCount}" />
                                </div>
                                <span class="stat-badge green">
                                    <i class="bi bi-check-circle-fill"></i> Đạt mục tiêu
                                </span>
                            </div>
                            <div class="stat-icon green">
                                <i class="bi bi-check-circle-fill"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Card 3: Bài học hoàn thành -->
                    <div class="col-12 col-sm-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">BÀI HỌC HOÀN THÀNH</div>
                                <div class="stat-value">
                                    <c:out value="${completedLessonCount}" />
                                </div>
                                <span class="stat-badge cyan">
                                    <i class="bi bi-camera-video-fill"></i>
                                    <c:out value="${completedLessonsThisWeek}" /> bài tuần này
                                </span>
                            </div>
                            <div class="stat-icon cyan">
                                <i class="bi bi-camera-video-fill"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Card 4: Bài kiểm tra đạt -->
                    <div class="col-12 col-sm-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">BÀI KIỂM TRA ĐẠT</div>
                                <div class="stat-value">
                                    <c:out value="${passedQuizCount}" />
                                </div>
                                <span class="stat-badge amber">
                                    <i class="bi bi-award-fill"></i> Đạt điểm qua môn
                                </span>
                            </div>
                            <div class="stat-icon amber">
                                <i class="bi bi-lightbulb-fill"></i>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════════
             3. SECTION KHÓA HỌC ĐỀ XUẤT CHO BẠN
             ══════════════════════════════════════════════ -->
            <section id="recommended-courses" class="mb-5">
                <div class="section-header-wrap mb-3">
                    <div class="section-header">
                        <h2 class="section-title">Khóa học đề xuất cho bạn</h2>
                        <p class="section-desc">Các khóa học phổ biến mà bạn chưa đăng ký</p>
                    </div>
                </div>

                <!-- Thanh tìm kiếm & bộ lọc khóa học đề xuất -->
                <form id="recommendedSearchForm" class="explore-filter mb-4" onsubmit="return false;">
                    <div class="explore-filter-grid">
                        <div class="explore-field">
                            <label class="explore-field-label" for="recommendedKeyword">
                                <i class="bi bi-search"></i> Tìm khóa học
                            </label>
                            <input id="recommendedKeyword" class="form-control" type="text"
                                   placeholder="Tìm kiếm khóa học theo tên, công nghệ...">
                        </div>
                        <div class="explore-field">
                            <label class="explore-field-label" for="recommendedCategory">
                                <i class="bi bi-grid"></i> Danh mục
                            </label>
                            <select id="recommendedCategory" class="form-select">
                                <option value="all">Tất cả danh mục</option>
                            </select>
                        </div>
                        <div class="explore-field">
                            <label class="explore-field-label" for="recommendedInstructor">
                                <i class="bi bi-person"></i> Giảng viên / Chuyên gia
                            </label>
                            <select id="recommendedInstructor" class="form-select">
                                <option value="all">Tất cả giảng viên</option>
                            </select>
                        </div>
                        <button type="button" id="recommendedSearchBtn" class="explore-search-btn" aria-label="Tìm kiếm">
                            <i class="bi bi-search"></i>
                        </button>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${dashboardError}">
                        <p class="text-muted">Không thể tải khóa học đề xuất lúc này.</p>
                    </c:when>
                    <c:when test="${not empty recommendedCourses}">
                        <div class="row g-4" id="recommendedCoursesList">
                            <c:forEach var="course" items="${recommendedCourses}">
                                <div class="col-12 col-md-6 col-lg-4 course-card-col"
                                     data-title="<c:out value='${course.title}' />"
                                     data-category="<c:out value='${course.categoryName}' />"
                                     data-instructor="<c:out value='${course.instructorName}' />">
                                    <div class="course-card">
                                        <div class="course-thumbnail-wrapper">
                                            <div class="course-thumbnail-placeholder" aria-hidden="true">
                                                <i class="bi bi-book-half"></i>
                                            </div>
                                            <c:if test="${not empty course.thumbnail}">
                                                <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                                     alt="" onerror="this.style.display='none'">
                                            </c:if>
                                            <span class="thumbnail-badge-lessons">
                                                <i class="bi bi-play-btn-fill"></i>
                                                <c:out value="${course.lessonCount}" /> bài học
                                            </span>
                                        </div>
                                        <div class="course-card-body">
                                            <div class="course-meta-top">
                                                <span class="course-category-tag">
                                                    <c:out value="${course.categoryName}" />
                                                </span>
                                                <span class="course-instructor">
                                                    <i class="bi bi-person-circle"></i>
                                                    <c:out value="${course.instructorName}" />
                                                </span>
                                            </div>
                                            <h3 class="course-title-recommended">
                                                <c:out value="${course.title}" />
                                            </h3>
                                            <p class="course-desc-recommended">
                                                <i class="bi bi-people me-1"></i>
                                                <c:out value="${course.studentCount}" /> học viên đang theo học
                                            </p>
                                            <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                               class="btn-view-course">Xem khóa học</a>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div id="recommendedNoResults" class="text-muted text-center py-4" style="display: none;">
                            <i class="bi bi-search fs-3 d-block mb-2 text-secondary"></i>
                            Không tìm thấy khóa học nào phù hợp với bộ lọc tìm kiếm.
                        </div>
                        <!-- Thanh phân trang Khóa học đề xuất -->
                        <div id="recommendedPagination" class="student-pagination-container mt-4"></div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted mb-0">Hiện chưa có khóa học mới để đề xuất.</p>
                    </c:otherwise>
                </c:choose>
            </section>

            <!-- ══════════════════════════════════════════════
             4. SECTION KHÓA HỌC CỦA TÔI
             ══════════════════════════════════════════════ -->
            <section id="learning-courses" class="mb-4">
                <div class="section-header-wrap mb-3">
                    <div class="section-header">
                        <div class="d-flex align-items-center">
                            <h2 class="section-title">Khóa học của tôi</h2>
                            <span class="section-badge ms-2">
                                <c:out value="${learningCourseCount}" /> khóa đang diễn ra
                            </span>
                        </div>
                        <p class="section-desc">Tiếp tục nội dung bài học chưa hoàn tất của bạn</p>
                    </div>
                </div>

                <form id="learningSearchForm" class="explore-filter mb-4" onsubmit="return false;">
                    <div class="explore-filter-grid">
                        <div class="explore-field">
                            <label class="explore-field-label" for="learningKeyword">
                                <i class="bi bi-search"></i> Tìm khóa học
                            </label>
                            <input id="learningKeyword" class="form-control" type="text"
                                   placeholder="Tìm trong khóa học của bạn...">
                        </div>
                        <div class="explore-field">
                            <label class="explore-field-label" for="learningCategory">
                                <i class="bi bi-grid"></i> Danh mục
                            </label>
                            <select id="learningCategory" class="form-select">
                                <option value="all">Tất cả danh mục</option>
                            </select>
                        </div>
                        <div class="explore-field">
                            <label class="explore-field-label" for="learningInstructor">
                                <i class="bi bi-person"></i> Giảng viên / Chuyên gia
                            </label>
                            <select id="learningInstructor" class="form-select">
                                <option value="all">Tất cả giảng viên</option>
                            </select>
                        </div>
                        <button type="button" id="learningSearchBtn" class="explore-search-btn" aria-label="Tìm kiếm khóa học của tôi">
                            <i class="bi bi-search"></i>
                        </button>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${dashboardError}">
                        <p class="text-muted">Không thể tải danh sách khóa học lúc này.</p>
                    </c:when>
                    <c:when test="${not empty learningCourses}">
                        <div class="row g-4" id="learningCoursesList">
                            <c:forEach var="course" items="${learningCourses}">
                                <div class="col-12 col-md-6 col-lg-4 course-card-col"
                                     data-title="<c:out value='${course.title}' />"
                                     data-category="<c:out value='${course.categoryName}' />"
                                     data-instructor="<c:out value='${course.instructorName}' />">
                                    <div class="course-card">
                                        <div class="course-thumbnail-wrapper">
                                            <div class="course-thumbnail-placeholder" aria-hidden="true">
                                                <i class="bi bi-mortarboard-fill"></i>
                                            </div>
                                            <c:if test="${not empty course.thumbnail}">
                                                <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                                     alt="" onerror="this.style.display='none'">
                                            </c:if>
                                            <span class="thumbnail-badge-learning">
                                                <i class="bi bi-clock-history"></i> Đang học
                                            </span>
                                        </div>
                                        <div class="course-card-body">
                                            <div class="course-meta-top">
                                                <span class="course-category-tag">
                                                    <c:out value="${course.categoryName}" />
                                                </span>
                                                <span class="course-instructor">
                                                    <i class="bi bi-person-circle"></i>
                                                    <c:out value="${course.instructorName}" />
                                                </span>
                                            </div>
                                            <h3 class="course-title">
                                                <c:out value="${course.title}" />
                                            </h3>
                                            <div class="course-progress-info">
                                                <span class="progress-info-label">Tiến độ: <c:out value="${course.progress}" />%</span>
                                                <span class="progress-info-count">Đã học
                                                    <c:out value="${course.completedLessons}" />/<c:out value="${course.totalLessons}" /> bài
                                                </span>
                                            </div>
                                            <div class="course-progress-bar" role="progressbar"
                                                 aria-valuenow="${course.progress}" aria-valuemin="0" aria-valuemax="100">
                                                <div class="progress-bar-fill" style="width: ${course.progress}%;"></div>
                                            </div>
                                            <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                               class="btn-continue-learn">
                                                <i class="bi bi-play-fill"></i> Xem khóa học
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div id="learningNoResults" class="text-muted text-center py-4" style="display: none;">
                            <i class="bi bi-search fs-3 d-block mb-2 text-secondary"></i>
                            Không tìm thấy khóa học nào phù hợp với bộ lọc tìm kiếm.
                        </div>
                        <!-- Thanh phân trang Khóa học của tôi -->
                        <div id="learningPagination" class="student-pagination-container mt-4"></div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted mb-0">Bạn chưa có khóa học nào đang theo học.</p>
                    </c:otherwise>
                </c:choose>
            </section>

            </div>
        </main>

        <!-- Footer -->
        <jsp:include page="/WEB-INF/views/common/footer.jsp" />

        <!-- Student Home Pagination & Interactions JS -->
        <script src="${pageContext.request.contextPath}/assets/js/student-home.js"></script>
