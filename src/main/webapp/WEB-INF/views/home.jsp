<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Trang chủ - LMS" />
            <jsp:param name="customCss" value="assets/css/public-home.css" />
            <jsp:param name="activeNav" value="public-home" />
        </jsp:include>

        <main class="container my-4 my-md-5 flex-grow-1 public-home-page">
            <section class="public-home-hero mb-5">
                <div class="public-home-hero__content">
                    <span class="public-home-eyebrow"><i class="bi bi-stars" aria-hidden="true"></i> NỀN TẢNG HỌC TẬP TRỰC TUYẾN</span>
                    <h1 class="public-home-title">LMS - Learning Management System</h1>
                    <p class="public-home-lead">
                        Xin chào Thầy Cô , đây là SWP391 nhóm em 
                    </p>
                    <div class="public-home-actions">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary public-home-login">
                            <i class="bi bi-box-arrow-in-right" aria-hidden="true"></i> Đăng nhập
                        </a>
                        <a href="${pageContext.request.contextPath}/register"
                            class="btn btn-outline-light public-home-register">Đăng ký tài khoản <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
                    </div>
                </div>
                <div class="public-home-hero__art" aria-hidden="true">
                    <div class="public-home-hero__orbit"></div>
                    <div class="public-home-hero__tile">
                        <i class="bi bi-mortarboard-fill"></i>
                        <span>LMS.edu</span>
                    </div>
                    <span class="public-home-hero__spark public-home-hero__spark--one">✦</span>
                    <span class="public-home-hero__spark public-home-hero__spark--two">✧</span>
                </div>
            </section>
            <!-- Section: Top 10 -->
            <section class="public-home-featured mb-5">
                <div class="public-home-section-head mb-4">
                    <div>
                        <span class="public-home-section-kicker">BẮT ĐẦU HỌC HÔM NAY</span>
                        <h2 class="public-home-section-title">Khóa học nổi bật</h2>
                        <p class="public-home-section-description">Những khóa học được quan tâm và đăng ký nhiều nhất</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/student/home#recommended-courses"
                        class="public-home-all-courses">
                        Xem tất cả khóa học <i class="bi bi-arrow-up-right" aria-hidden="true"></i>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${featuredCoursesError}">
                        <div class="public-home-notice public-home-notice--warning" role="status">
                            <i class="bi bi-cloud-slash" aria-hidden="true"></i>
                            Hiện chưa tải được danh sách khóa học nổi bật. Vui lòng thử lại sau.
                        </div>
                    </c:when>
                    <c:when test="${not empty featuredCourses}">
                        <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 row-cols-xl-5 g-4">
                            <c:forEach var="course" items="${featuredCourses}" varStatus="loop">
                                <div class="col">
                                    <div class="card h-100 course-card public-home-course-card">
                                        <div class="course-thumb-blank public-home-course-thumb${not empty course.urlImage ? ' public-home-course-thumb--image' : ''}">
                                            <span class="public-home-course-rank">
                                                #<c:out value="${loop.count}" />
                                            </span>
                                            <c:choose>
                                                <c:when test="${not empty course.urlImage}">
                                                    <c:set var="resolvedCourseImage" value="${course.urlImage.startsWith('http') ? course.urlImage : (course.urlImage.startsWith('/') ? pageContext.request.contextPath.concat(course.urlImage) : pageContext.request.contextPath.concat('/').concat(course.urlImage))}" />
                                                    <img class="public-home-course-image"
                                                         src="<c:out value='${resolvedCourseImage}'/>"
                                                         alt="Ảnh khóa học <c:out value='${course.title}'/>"
                                                         loading="lazy">
                                                </c:when>
                                                <c:otherwise>
                                                    <i class="bi bi-mortarboard-fill" aria-hidden="true"></i>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <div class="card-body p-3 d-flex flex-column">
                                            <span class="public-home-course-category mb-2">
                                                <c:out value="${course.categoryName}" />
                                            </span>
                                            <h6 class="course-title mb-2">
                                                <c:out value="${course.title}" />
                                            </h6>
                                            <p class="text-muted small mb-1">
                                                <i class="bi bi-person me-1" aria-hidden="true"></i>
                                                <c:out value="${course.instructorName}" />
                                            </p>
                                            <p class="public-home-course-meta mb-3">
                                                <i class="bi bi-people me-1" aria-hidden="true"></i>
                                                <c:out value="${course.studentCount}" /> đăng ký
                                                <span class="mx-1">·</span>
                                                <c:out value="${course.lessonCount}" /> bài học
                                            </p>
                                            <div class="mt-auto">
                                                <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                                   class="public-home-course-link">Xem chi tiết <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="public-home-notice" role="status">
                            <i class="bi bi-journal-bookmark" aria-hidden="true"></i>
                            Chưa có khóa học nào được xuất bản.
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp" />
