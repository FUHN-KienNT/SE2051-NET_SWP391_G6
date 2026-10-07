<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Khám phá khóa học - LMS" />
    <jsp:param name="customCss" value="assets/css/public-course-list.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="public-course-page flex-grow-1">
    <div class="container py-4 py-md-5">
        <nav class="public-breadcrumb mb-3" aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item">
                    <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
                </li>
                <li class="breadcrumb-item active" aria-current="page">Khám phá khóa học</li>
            </ol>
        </nav>

        <section class="explore-hero mb-4">
            <div class="explore-badge">
                <i class="bi bi-mortarboard-fill"></i>
                Danh mục đào tạo QNTT chuẩn đại học
            </div>
            <h1 class="explore-title">Khám phá khóa học</h1>
            <p class="explore-desc mb-0">
                Tìm kiếm và tham gia các khóa học chất lượng cao được biên soạn và kiểm duyệt
                bởi các Chuyên gia hàng đầu. Khám phá lộ trình phát triển kỹ năng lập trình và
                công nghệ của bạn.
            </p>
        </section>

        <form class="explore-filter mb-4" method="get" action="${pageContext.request.contextPath}/courses">
            <div class="explore-filter-grid">
                <div class="explore-field">
                    <label class="explore-field-label" for="keyword">
                        <i class="bi bi-search"></i> Tìm khóa học
                    </label>
                    <input id="keyword" class="form-control" type="text" name="keyword"
                        placeholder="Tìm kiếm khóa học theo tên, công nghệ..."
                        value="<c:out value='${keyword}'/>">
                </div>
                <div class="explore-field">
                    <label class="explore-field-label" for="category">
                        <i class="bi bi-grid"></i> Danh mục
                    </label>
                    <select id="category" class="form-select" name="category">
                        <option value="all" ${empty category or category == 'all' ? 'selected' : ''}>Tất cả danh mục</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat}" ${category == cat ? 'selected' : ''}>
                                <c:out value="${cat}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="explore-field">
                    <label class="explore-field-label" for="instructor">
                        <i class="bi bi-person"></i> Giảng viên / Chuyên gia
                    </label>
                    <select id="instructor" class="form-select" name="instructor">
                        <option value="all" ${empty instructor or instructor == 'all' ? 'selected' : ''}>Tất cả giảng viên</option>
                        <c:forEach var="ins" items="${instructors}">
                            <option value="${ins}" ${instructor == ins ? 'selected' : ''}>
                                <c:out value="${ins}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="explore-search-btn" aria-label="Tìm kiếm">
                    <i class="bi bi-search"></i>
                </button>
            </div>
        </form>

        <div class="d-flex align-items-center justify-content-between mb-3">
            <h2 class="section-heading mb-0">Khám Phá Khóa Học</h2>
            <span class="approved-badge">
                <i class="bi bi-patch-check-fill"></i>
                Đã đăng ký kiểm duyệt
            </span>
        </div>

        <c:choose>
            <c:when test="${empty courses}">
                <div class="empty-state">
                    Không tìm thấy khóa học nào phù hợp với bộ lọc của bạn.
                </div>
            </c:when>
            <c:otherwise>
                <div class="row g-4">
                    <c:forEach var="course" items="${courses}">
                        <div class="col-12 col-md-6 col-lg-4">
                            <article class="public-course-card">
                                <div class="public-course-thumb">
                                    <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                        alt="<c:out value='${course.title}'/>"
                                        onerror="this.onerror=null; this.src='https://placehold.co/640x360/1e293b/64748b?text=LMS';">
                                </div>
                                <div class="public-course-body">
                                    <span class="public-course-category">
                                        <c:out value="${course.categoryName}" />
                                    </span>
                                    <h3 class="public-course-title">
                                        <c:out value="${course.title}" />
                                    </h3>
                                    <c:if test="${not empty course.instructorName}">
                                        <p class="public-course-instructor">
                                            <i class="bi bi-person-circle"></i>
                                            <c:out value="${course.instructorName}" />
                                        </p>
                                    </c:if>
                                    <p class="public-course-desc">
                                        <c:out value="${course.description}" />
                                    </p>
                                    <p class="public-course-meta">
                                        <i class="bi bi-journal-text"></i>
                                        ${course.lessonCount} bài học
                                        <c:if test="${course.durationHours > 0}">
                                            <span class="meta-dot">•</span> ${course.durationHours} giờ học
                                        </c:if>
                                    </p>
                                    <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                       class="btn-view-public-course">Xem khóa học</a>
                                </div>
                            </article>
                        </div>
                    </c:forEach>
                </div>

                <nav class="public-pagination mt-5" aria-label="Phân trang khóa học">
                    <ul class="pagination justify-content-center mb-2">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <c:url var="prevUrl" value="/courses">
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="category" value="${category}" />
                                <c:param name="instructor" value="${instructor}" />
                                <c:param name="page" value="${currentPage - 1}" />
                            </c:url>
                            <a class="page-link" href="${prevUrl}" aria-label="Trước">&lt;</a>
                        </li>
                        <c:forEach var="p" begin="1" end="${totalPages}">
                            <li class="page-item ${p == currentPage ? 'active' : ''}">
                                <c:url var="pageUrl" value="/courses">
                                    <c:param name="keyword" value="${keyword}" />
                                    <c:param name="category" value="${category}" />
                                    <c:param name="instructor" value="${instructor}" />
                                    <c:param name="page" value="${p}" />
                                </c:url>
                                <a class="page-link" href="${pageUrl}">${p}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <c:url var="nextUrl" value="/courses">
                                <c:param name="keyword" value="${keyword}" />
                                <c:param name="category" value="${category}" />
                                <c:param name="instructor" value="${instructor}" />
                                <c:param name="page" value="${currentPage + 1}" />
                            </c:url>
                            <a class="page-link" href="${nextUrl}" aria-label="Sau">Sau</a>
                        </li>
                    </ul>
                    <p class="pagination-summary text-center mb-0">
                        Hiển thị ${fromItem} - ${toItem} trong tổng số ${totalItems} khóa học
                    </p>
                </nav>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
