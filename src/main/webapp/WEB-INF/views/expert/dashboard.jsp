<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!-- Header (mở HTML, HEAD, BODY, Navbar) -->
        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Expert Dashboard - LMS" />
            <jsp:param name="customCss" value="assets/css/expert-dashboard.css" />
        </jsp:include>

        <main class="expert-dashboard flex-grow-1 py-4">
            <div class="container">

                <!-- ══════════════════════════════════════════
             1. HERO SECTION
             ══════════════════════════════════════════ -->
                <section class="hero-card mb-4">
                    <div class="d-flex flex-column flex-lg-row align-items-lg-center justify-content-between gap-3">
                        <div>
                            <div class="hero-badge mb-3">
                                <i class="bi bi-patch-check-fill"></i>
                                Giảng viên chuyên gia đã xác minh
                            </div>
                            <h1 class="hero-title">Xin chào, Expert Instructor! 👋</h1>
                            <p class="hero-description mb-0">
                                Quản lý khóa học, bài học và ngân hàng câu hỏi của bạn.
                                Hệ thống hỗ trợ biên soạn nội dung, tạo đề kiểm tra tự động
                                và theo dõi quy trình phê duyệt trực tuyến với Manager.
                            </p>
                        </div>
                        <div class="hero-actions d-flex gap-2 flex-shrink-0">
                            <a href="${pageContext.request.contextPath}/expert/course/create"
                                class="btn btn-primary d-flex align-items-center gap-2 shadow-sm">
                                <i class="bi bi-plus-lg"></i> Tạo khóa học
                            </a>
                            <a href="#courseListSection"
                                class="btn btn-outline-primary d-flex align-items-center gap-2">
                                <i class="bi bi-journal-bookmark"></i> Khóa học của tôi
                            </a>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════
             2. STATISTICS
             ══════════════════════════════════════════ -->
                <section class="row g-3 mb-4">
                    <!-- Tổng khóa học -->
                    <div class="col-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Tổng khóa học</div>
                                <div class="stat-value">${totalCourses}</div>
                            </div>
                            <div class="stat-icon blue">
                                <i class="bi bi-journal-richtext"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Đang chờ duyệt -->
                    <div class="col-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Đang chờ duyệt</div>
                                <div class="stat-value">${pendingCourses}</div>
                                <div class="stat-sub"><i class="bi bi-hourglass-split"></i> Cần Manager duyệt</div>
                            </div>
                            <div class="stat-icon amber">
                                <i class="bi bi-clock-history"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Đã xuất bản -->
                    <div class="col-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Đã xuất bản</div>
                                <div class="stat-value">${publishedCourses}</div>
                                <div class="stat-sub"><i class="bi bi-check-circle"></i> Đang hoạt động</div>
                            </div>
                            <div class="stat-icon green">
                                <i class="bi bi-check2-circle"></i>
                            </div>
                        </div>
                    </div>

                    <!-- Tổng số học viên -->
                    <div class="col-6 col-lg-3">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Tổng số học viên</div>
                                <div class="stat-value">${totalStudents}</div>
                            </div>
                            <div class="stat-icon purple">
                                <i class="bi bi-people"></i>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════
             3. COURSE STATUS OVERVIEW (Progress Bar)
             ══════════════════════════════════════════ -->
                <section class="overview-card mb-4">
                    <div
                        class="d-flex flex-column flex-md-row align-items-md-center justify-content-between mb-3 gap-2">
                        <div>
                            <h2 class="card-title mb-1">Tình trạng tổng quan các khóa học</h2>
                            <p class="card-subtitle mb-0">Tỉ lệ phân bổ các khóa học theo trạng thái phê duyệt</p>
                        </div>
                        <div class="status-legend">
                            <div class="legend-item">
                                <span class="legend-dot" style="background:#94a3b8;"></span>
                                Bản nháp (DRAFT): ${draftCourses}
                            </div>
                            <div class="legend-item">
                                <span class="legend-dot" style="background:#f59e0b;"></span>
                                Chờ duyệt (PENDING): ${pendingCourses}
                            </div>
                            <div class="legend-item">
                                <span class="legend-dot" style="background:#22c55e;"></span>
                                Đã xuất bản (PUBLISHED): ${publishedCourses}
                            </div>
                            <div class="legend-item">
                                <span class="legend-dot" style="background:#ef4444;"></span>
                                Bị từ chối (REJECTED): ${rejectedCourses}
                            </div>
                        </div>
                    </div>


                </section>

                <!-- ══════════════════════════════════════════
             4. QUICK ACTIONS
             ══════════════════════════════════════════ -->
                <section class="mb-4">
                    <h2 class="section-title mb-3">Thao tác nhanh</h2>
                    <div class="row g-3">
                        <!-- Tạo khóa học -->
                        <div class="col-6 col-lg-3">
                            <div class="quick-action-card">
                                <div class="qa-icon blue"><i class="bi bi-plus-square-dotted"></i></div>
                                <div class="qa-title">Tạo khóa học</div>
                                <p class="qa-desc">Tạo khóa học mới và cấu hình thông tin tổng quan bài giảng.</p>
                                <a href="${pageContext.request.contextPath}/expert/course/create"
                                    class="btn btn-outline-primary qa-btn w-100 mt-auto">
                                    <i class="bi bi-plus-lg me-1"></i> Bắt đầu tạo
                                </a>
                            </div>
                        </div>

                        <!-- Quản lý bài học -->
                        <div class="col-6 col-lg-3">
                            <div class="quick-action-card">
                                <div class="qa-icon teal"><i class="bi bi-collection-play"></i></div>
                                <div class="qa-title">Quản lý bài học</div>
                                <p class="qa-desc">Tạo và chỉnh sửa lesson, tài liệu và video đa phương tiện.</p>
                                <a href="${pageContext.request.contextPath}/expert/lessons"
                                    class="btn btn-outline-primary qa-btn w-100 mt-auto">
                                    <i class="bi bi-list-ul me-1"></i> Xem danh sách
                                </a>
                            </div>
                        </div>

                        <!-- Quản lý Quiz -->
                        <div class="col-6 col-lg-3">
                            <div class="quick-action-card">
                                <div class="qa-icon amber"><i class="bi bi-ui-checks-grid"></i></div>
                                <div class="qa-title">Quản lý Quiz</div>
                                <p class="qa-desc">Tạo và quản lý bài kiểm tra trắc nghiệm, thang điểm và thời gian.</p>
                                <a href="${pageContext.request.contextPath}/expert/quizzes"
                                    class="btn btn-outline-primary qa-btn w-100 mt-auto">
                                    <i class="bi bi-pencil-square me-1"></i> Thiết lập Quiz
                                </a>
                            </div>
                        </div>

                        <!-- Ngân hàng câu hỏi -->
                        <div class="col-6 col-lg-3">
                            <div class="quick-action-card">
                                <div class="qa-icon rose"><i class="bi bi-database"></i></div>
                                <div class="qa-title">Ngân hàng câu hỏi</div>
                                <p class="qa-desc">Quản lý kho câu hỏi theo chủ đề, mức độ khó và phân loại.</p>
                                <a href="${pageContext.request.contextPath}/expert/questions"
                                    class="btn btn-outline-primary qa-btn w-100 mt-auto">
                                    <i class="bi bi-box-arrow-up-right me-1"></i> Mở ngân hàng
                                </a>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- ══════════════════════════════════════════
             5. COURSE LIST (Filter + Cards)
             ══════════════════════════════════════════ -->
                <section id="courseListSection" class="mb-5">
                    <div
                        class="d-flex flex-column flex-md-row align-items-md-center justify-content-between mb-3 gap-2">
                        <div>
                            <h2 class="section-title mb-1">Khóa học của tôi</h2>
                            <p class="section-subtitle mb-0">Danh sách các khóa học phụ trách biên soạn và giảng dạy</p>
                        </div>

                        <!-- Filter Tabs -->
                        <div class="filter-tabs">
                            <button class="filter-tab active" data-status="ALL">
                                Tất cả (${totalCourses})
                            </button>
                            <button class="filter-tab" data-status="PUBLISHED">
                                Đã xuất bản (${publishedCourses})
                            </button>
                            <button class="filter-tab" data-status="PENDING">
                                Chờ duyệt (${pendingCourses})
                            </button>
                            <button class="filter-tab" data-status="DRAFT">
                                Bản nháp (${draftCourses})
                            </button>
                            <button class="filter-tab" data-status="REJECTED">
                                Bị từ chối (${rejectedCourses})
                            </button>
                        </div>
                    </div>

                    <!-- Course Grid -->
                    <div class="row g-3">
                        <c:forEach var="course" items="${courses}">
                            <div class="col-12 col-md-6 col-lg-4 course-card-wrapper"
                                data-course-status="${course.status}">
                                <div class="course-card">
                                    <!-- Thumbnail -->
                                    <div class="course-thumb-wrapper">
                                        <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                            alt="${course.title}" class="course-thumb" loading="lazy"
                                            onerror="this.onerror=null; this.src='https://placehold.co/600x350/1e293b/64748b?text=LMS+Course';">
                                    </div>

                                    <!-- Body -->
                                    <div class="course-body">
                                        <!-- Category + Status (trên cùng một dòng) -->
                                        <div class="d-flex align-items-center justify-content-between mb-2">
                                            <span class="course-category-badge">
                                                <c:out value="${course.categoryName}" />
                                            </span>

                                            <c:choose>
                                                <c:when test="${course.status == 'PUBLISHED'}">
                                                    <span class="status-badge published">
                                                        <i class="bi bi-check-circle-fill"></i> PUBLISHED
                                                    </span>
                                                </c:when>
                                                <c:when test="${course.status == 'PENDING'}">
                                                    <span class="status-badge pending">
                                                        <i class="bi bi-clock-fill"></i> PENDING
                                                    </span>
                                                </c:when>
                                                <c:when test="${course.status == 'DRAFT'}">
                                                    <span class="status-badge draft">
                                                        <i class="bi bi-pencil-fill"></i> DRAFT
                                                    </span>
                                                </c:when>
                                                <c:when test="${course.status == 'REJECTED'}">
                                                    <span class="status-badge rejected">
                                                        <i class="bi bi-x-circle-fill"></i> REJECTED
                                                    </span>
                                                </c:when>
                                            </c:choose>
                                        </div>

                                        <!-- Title -->
                                        <h3 class="course-title">
                                            <c:out value="${course.title}" />
                                        </h3>

                                        <!-- Pending helper text -->
                                        <c:if test="${course.status == 'PENDING'}">
                                            <div class="course-pending-text">
                                                <i class="bi bi-hourglass-split"></i>
                                                Đang chờ Manager duyệt
                                            </div>
                                        </c:if>

                                        <!-- Rejection alert -->
                                        <c:if
                                            test="${course.status == 'REJECTED' and not empty course.rejectionReason}">
                                            <div class="course-rejection-alert">
                                                <i class="bi bi-exclamation-triangle-fill"></i>
                                                <span>
                                                    <c:out value="${course.rejectionReason}" />
                                                </span>
                                            </div>
                                        </c:if>

                                        <!-- Meta info -->
                                        <div class="course-meta">
                                            <span class="course-meta-item">
                                                <i class="bi bi-book"></i> ${course.lessonCount} bài học
                                            </span>
                                            <span class="course-meta-item">
                                                <i class="bi bi-people"></i> ${course.studentCount} học viên
                                            </span>
                                            <span class="course-meta-item">
                                                <i class="bi bi-calendar3"></i> ${course.createdDate}
                                            </span>
                                        </div>
                                    </div>

                                    <!-- Footer buttons -->
                                    <div class="course-footer">
                                        <c:choose>
                                            <c:when test="${course.status == 'PUBLISHED'}">
                                                <a href="${pageContext.request.contextPath}/expert/course/detail?id=${course.courseId}"
                                                    class="btn btn-outline-primary flex-grow-1">
                                                    Xem chi tiết
                                                </a>
                                            </c:when>
                                            <c:when test="${course.status == 'PENDING'}">
                                                <a href="${pageContext.request.contextPath}/expert/course/detail?id=${course.courseId}"
                                                    class="btn btn-outline-primary flex-grow-1">
                                                    Xem chi tiết
                                                </a>
                                            </c:when>
                                            <c:when test="${course.status == 'DRAFT'}">
                                                <a href="${pageContext.request.contextPath}/expert/course/detail?id=${course.courseId}"
                                                    class="btn btn-outline-primary flex-grow-1">
                                                    Xem chi tiết
                                                </a>
                                                <a href="${pageContext.request.contextPath}/expert/course/edit?id=${course.courseId}"
                                                    class="btn btn-outline-success">
                                                    <i class="bi bi-pencil"></i> Gửi duyệt
                                                </a>
                                            </c:when>
                                            <c:when test="${course.status == 'REJECTED'}">
                                                <a href="${pageContext.request.contextPath}/expert/course/detail?id=${course.courseId}"
                                                    class="btn btn-outline-primary flex-grow-1">
                                                    Xem chi tiết
                                                </a>
                                                <a href="${pageContext.request.contextPath}/expert/course/edit?id=${course.courseId}"
                                                    class="btn btn-outline-warning">
                                                    <i class="bi bi-pencil"></i> Chỉnh sửa
                                                </a>
                                            </c:when>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </section>

            </div>
        </main>

        <!-- JS riêng cho trang Expert Dashboard -->
        <script src="${pageContext.request.contextPath}/assets/js/expert-dashboard.js"></script>

        <!-- Footer (đóng BODY, HTML) -->
        <jsp:include page="/WEB-INF/views/common/footer.jsp" />