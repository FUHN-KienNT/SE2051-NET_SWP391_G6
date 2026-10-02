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
                            <h1 class="welcome-title">Xin chào,
                                <c:out value="${not empty studentName ? studentName : 'Tris Student'}" />! 👋
                            </h1>
                            <p class="welcome-description mb-0">
                                Tiếp tục hành trình học tập của bạn và hoàn thành các khóa học đang tham gia. Hệ thống
                                sẵn sàng đồng bộ bài học và bài kiểm tra trắc nghiệm.
                            </p>
                        </div>
                        <div class="flex-shrink-0 mt-2 mt-md-0">
                            <a href="${pageContext.request.contextPath}/courses" class="btn-explore-courses">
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
                                    <c:out value="${learningCourseCount != null ? learningCourseCount : 3}" />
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
                                    <c:out value="${completedCourseCount != null ? completedCourseCount : 5}" />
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
                                    <c:out value="${completedLessonCount != null ? completedLessonCount : 24}" />
                                </div>
                                <span class="stat-badge cyan">
                                    <i class="bi bi-camera-video-fill"></i> +3 bài tuần này
                                </span>
                            </div>
                            <div class="stat-icon cyan">
                                <i class="bi bi-camera-video-fill"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Card 4: Chứng chỉ đạt được -->
                    <div class="col-12 col-sm-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">CHỨNG CHỈ ĐẠT ĐƯỢC</div>
                                <div class="stat-value">
                                    <c:out value="${certificateCount != null ? certificateCount : 3}" />
                                </div>
                                <span class="stat-badge amber">
                                    <i class="bi bi-award-fill"></i> Đã cấp chứng chỉ
                                </span>
                            </div>
                            <div class="stat-icon amber">
                                <i class="bi bi-lightbulb-fill"></i>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════════
             3. SECTION TIẾP TỤC HỌC
             ══════════════════════════════════════════════ -->
                <section class="mb-5">
                    <div class="section-header-wrap mb-3">
                        <div class="section-header">
                            <div class="d-flex align-items-center">
                                <h2 class="section-title">Tiếp tục học</h2>
                                <span class="section-badge ms-2">3 khóa đang diễn ra</span>
                            </div>
                            <p class="section-desc">Tiếp tục nội dung bài học chưa hoàn tất của bạn</p>
                        </div>
                        <div class="mt-2 mt-md-0">
                            <a href="${pageContext.request.contextPath}/my-courses" class="btn-section-outline">
                                Xem tất cả khóa của tôi
                            </a>
                        </div>
                    </div>

                    <!-- 3 Course Cards Đang Học -->
                    <div class="row g-4">
                        <c:forEach var="course" items="${learningCourses}">
                            <div class="col-12 col-md-6 col-lg-4">
                                <div class="course-card">
                                    <div class="course-thumbnail-wrapper">
                                        <img src="${pageContext.request.contextPath}${course.thumbnail}"
                                            alt="${course.title}">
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
                                        <h3 class="course-title" title="${course.title}">
                                            <c:out value="${course.title}" />
                                        </h3>
                                        <div class="course-progress-info">
                                            <span class="progress-info-label">Tiến độ:
                                                <c:out value="${course.progress}" />%
                                            </span>
                                            <span class="progress-info-count">Đã học
                                                <c:out value="${course.completedLessons}" />/
                                                <c:out value="${course.totalLessons}" /> bài
                                            </span>
                                        </div>
                                        <div class="course-progress-bar">
                                            <div class="progress-bar-fill" style="width: <c:out value="
                                                ${course.progress}" />%;">
                                        </div>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/course/learn?id=${course.courseId}"
                                        class="btn-continue-learn">
                                        <i class="bi bi-play-fill"></i> Tiếp tục học
                                    </a>
                                </div>
                            </div>
                    </div>
                    </c:forEach>
            </div>
            </section>

            <!-- ══════════════════════════════════════════════
             4. SECTION KHÓA HỌC ĐỀ XUẤT CHO BẠN
             ══════════════════════════════════════════════ -->
            <section class="mb-4">
                <div class="section-header-wrap mb-3">
                    <div class="section-header">
                        <h2 class="section-title">Khóa học đề xuất cho bạn</h2>
                        <p class="section-desc">Dựa theo lộ trình học chuyên sâu về Kỹ thuật phần mềm & Backend</p>
                    </div>
                    <div class="mt-2 mt-md-0">
                        <a href="${pageContext.request.contextPath}/courses" class="btn-section-primary-outline">
                            Khám phá tất cả
                        </a>
                    </div>
                </div>

                <!-- 3 Course Cards Đề Xuất -->
                <div class="row g-4">
                    <c:forEach var="course" items="${recommendedCourses}">
                        <div class="col-12 col-md-6 col-lg-4">
                            <div class="course-card">
                                <div class="course-thumbnail-wrapper">
                                    <img src="${pageContext.request.contextPath}${course.thumbnail}"
                                        alt="${course.title}">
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
                                        <span class="course-rating">
                                            <i class="bi bi-star-fill"></i>
                                            <c:out value="${course.rating}" /> (
                                            <c:out value="${course.reviewCount}" />)
                                        </span>
                                    </div>
                                    <h3 class="course-title-recommended" title="${course.title}">
                                        <c:out value="${course.title}" />
                                    </h3>
                                    <p class="course-desc-recommended">
                                        <c:out value="${course.description}" />
                                    </p>
                                    <a href="${pageContext.request.contextPath}/course/detail?id=${course.courseId}"
                                        class="btn-view-course">
                                        Xem khóa học
                                    </a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </section>

            </div>
        </main>

        <!-- Footer -->
        <jsp:include page="/WEB-INF/views/common/footer.jsp" />