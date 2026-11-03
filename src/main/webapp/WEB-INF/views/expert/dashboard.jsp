<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Expert Dashboard - LMS" />
    <jsp:param name="customCss" value="assets/css/expert-dashboard.css" />
</jsp:include>

<main class="expert-dashboard flex-grow-1 py-4">
    <div class="container">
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
                        Theo dõi nội dung giảng dạy và hoạt động học tập của học viên.
                    </p>
                </div>
                <div class="hero-actions d-flex gap-2 flex-shrink-0">
                    <a href="${pageContext.request.contextPath}/expert/course/create"
                       class="btn btn-primary d-flex align-items-center gap-2 shadow-sm">
                        <i class="bi bi-plus-lg"></i> Tạo khóa học
                    </a>
                    <a href="#courseListSection" class="btn btn-outline-primary d-flex align-items-center gap-2">
                        <i class="bi bi-journal-bookmark"></i> Khóa học của tôi
                    </a>
                </div>
            </div>
        </section>

        <c:if test="${dashboardError}">
            <div class="alert alert-warning" role="alert">
                Không thể tải dữ liệu dashboard. Vui lòng thử lại sau.
            </div>
        </c:if>

        <section class="row g-3 mb-4">
            <div class="col-12 col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Tổng khóa học</div>
                        <div class="stat-value"><c:out value="${totalCourses}" /></div>
                    </div>
                    <div class="stat-icon blue"><i class="bi bi-journal-richtext"></i></div>
                </div>
            </div>
            <div class="col-12 col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Tổng số bài học</div>
                        <div class="stat-value"><c:out value="${totalLessons}" /></div>
                    </div>
                    <div class="stat-icon blue"><i class="bi bi-collection-play"></i></div>
                </div>
            </div>
            <div class="col-12 col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Tổng số học viên</div>
                        <div class="stat-value"><c:out value="${totalStudents}" /></div>
                    </div>
                    <div class="stat-icon purple"><i class="bi bi-people"></i></div>
                </div>
            </div>
        </section>

        <section id="courseListSection" class="mb-5">
            <div class="mb-3">
                <h2 class="section-title mb-1">Khóa học của tôi</h2>
                <p class="section-subtitle mb-0">Danh sách khóa học bạn đã tạo</p>
            </div>

            <form class="expert-course-filter mb-4" method="get"
                  action="${pageContext.request.contextPath}/expert/dashboard">
                <div class="expert-course-filter-grid">
                    <div>
                        <label class="expert-course-filter-label" for="courseKeyword">
                            <i class="bi bi-search"></i> Tìm khóa học
                        </label>
                        <input id="courseKeyword" name="keyword" class="form-control" type="search"
                               value="<c:out value='${keyword}' />"
                               placeholder="Tìm theo tên khóa học hoặc danh mục">
                    </div>
                    <div>
                        <label class="expert-course-filter-label" for="courseCategory">
                            <i class="bi bi-grid"></i> Danh mục
                        </label>
                        <select id="courseCategory" name="categoryId" class="form-select">
                            <option value="">Tất cả danh mục</option>
                            <c:forEach var="category" items="${categories}">
                                <option value="${category.categoryId}"
                                    ${selectedCategoryId == category.categoryId ? 'selected' : ''}>
                                    <c:out value="${category.name}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <button class="expert-course-search-btn" type="submit">
                        <i class="bi bi-search"></i> Tìm kiếm
                    </button>
                </div>
            </form>

            <c:choose>
                <c:when test="${not empty courses}">
                    <p class="expert-course-count">
                        Tìm thấy <c:out value="${totalItems}" /> khóa học
                    </p>
                    <div class="row g-4 expert-course-grid">
                        <c:forEach var="course" items="${courses}">
                            <div class="col-12 col-md-6 col-lg-4">
                                <article class="expert-course-card">
                                    <div class="expert-course-thumbnail">
                                        <div class="expert-course-thumbnail-placeholder" aria-hidden="true">
                                            <i class="bi bi-book-half"></i>
                                        </div>
                                        <c:if test="${not empty course.thumbnail}">
                                            <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                                 alt="" loading="lazy" onerror="this.style.display='none'">
                                        </c:if>
                                        <span class="expert-course-lesson-count">
                                            <i class="bi bi-play-btn-fill"></i>
                                            <c:out value="${course.lessonCount}" /> bài học
                                        </span>
                                    </div>
                                    <div class="expert-course-body">
                                        <div class="expert-course-meta-top">
                                            <span class="expert-course-category">
                                                <c:out value="${course.categoryName}" />
                                            </span>
                                            <span class="expert-course-instructor">
                                                <i class="bi bi-person-circle"></i>
                                                <c:out value="${course.instructorName}" />
                                            </span>
                                        </div>
                                        <h3 class="expert-course-title"><c:out value="${course.title}" /></h3>
                                        <p class="expert-course-students">
                                            <i class="bi bi-people me-1"></i>
                                            <c:out value="${course.studentCount}" /> học viên đang theo học
                                        </p>
                                        <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                           class="expert-course-view-btn">Xem chi tiết</a>
                                    </div>
                                </article>
                            </div>
                        </c:forEach>
                    </div>

                    <c:if test="${totalPages > 1}">
                        <nav class="expert-course-pagination mt-4" aria-label="Phân trang khóa học của tôi">
                            <ul class="pagination justify-content-center mb-0">
                                <c:url var="previousPageUrl" value="/expert/dashboard">
                                    <c:param name="keyword" value="${keyword}" />
                                    <c:param name="categoryId" value="${selectedCategoryId}" />
                                    <c:param name="page" value="${currentPage - 1}" />
                                </c:url>
                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link" href="${previousPageUrl}" aria-label="Trang trước">&lsaquo;</a>
                                </li>
                                <c:forEach var="pageNumber" begin="1" end="${totalPages}">
                                    <c:url var="coursePageUrl" value="/expert/dashboard">
                                        <c:param name="keyword" value="${keyword}" />
                                        <c:param name="categoryId" value="${selectedCategoryId}" />
                                        <c:param name="page" value="${pageNumber}" />
                                    </c:url>
                                    <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                                        <a class="page-link" href="${coursePageUrl}"
                                           aria-current="${pageNumber == currentPage ? 'page' : ''}">
                                            <c:out value="${pageNumber}" />
                                        </a>
                                    </li>
                                </c:forEach>
                                <c:url var="nextPageUrl" value="/expert/dashboard">
                                    <c:param name="keyword" value="${keyword}" />
                                    <c:param name="categoryId" value="${selectedCategoryId}" />
                                    <c:param name="page" value="${currentPage + 1}" />
                                </c:url>
                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link" href="${nextPageUrl}" aria-label="Trang sau">&rsaquo;</a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </c:when>
                <c:when test="${not dashboardError}">
                    <div class="expert-course-empty">
                        <i class="bi bi-search"></i>
                        <p class="mb-0">
                            <c:choose>
                                <c:when test="${not empty keyword or not empty selectedCategoryId}">
                                    Không tìm thấy khóa học phù hợp.
                                </c:when>
                                <c:otherwise>Bạn chưa có khóa học nào.</c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </c:when>
            </c:choose>
        </section>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/js/expert-dashboard.js"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
