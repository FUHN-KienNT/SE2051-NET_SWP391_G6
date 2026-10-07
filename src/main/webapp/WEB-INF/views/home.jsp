<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <jsp:include page="/WEB-INF/views/common/header.jsp">
            <jsp:param name="title" value="Trang chủ - LMS" />
        </jsp:include>

        <main class="container my-4 my-md-5 flex-grow-1">
            <div class="p-3 p-md-4 mb-4 bg-light rounded-3 border shadow-sm">
                <div class="container-fluid py-1">
                    <h2 class="h4 fw-bold text-primary mb-2">LMS - Learning Management System</h2>
                    <p class="col-md-9 text-muted mb-3 small">
                        Xin chào Thầy Cô , đây là SWP391 nhóm em 
                    </p>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-sm btn-primary px-3">Đăng
                            nhập</a>
                        <a href="${pageContext.request.contextPath}/register"
                            class="btn btn-sm btn-outline-success px-3">Đăng ký tài khoản</a>
                    </div>
                </div>
            </div>
            <!-- Section: Top 10 -->
            <section class="mb-5">
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <div>
                        <h4 class="fw-bold mb-1 d-flex align-items-center gap-2">
                            Khóa học nổi bật
                        </h4>
                        <p class="text-muted small mb-0">Những khóa học được quan tâm và đăng ký nhiều nhất</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/courses"
                        class="btn btn-sm btn-outline-primary d-none d-sm-inline-flex align-items-center gap-1">
                        Xem tất cả <i class="bi bi-chevron-right small"></i>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${featuredCoursesError}">
                        <div class="alert alert-warning" role="status">
                            Hiện chưa tải được danh sách khóa học nổi bật. Vui lòng thử lại sau.
                        </div>
                    </c:when>
                    <c:when test="${not empty featuredCourses}">
                        <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
                            <c:forEach var="course" items="${featuredCourses}" varStatus="loop">
                                <div class="col">
                                    <div class="card h-100 course-card shadow-sm">
                                        <div class="course-thumb-blank">
                                            <span class="badge text-bg-primary position-absolute top-0 start-0 m-2">
                                                #<c:out value="${loop.count}" />
                                            </span>
                                            <i class="bi bi-mortarboard-fill fs-2" aria-hidden="true"></i>
                                        </div>
                                        <div class="card-body p-3 d-flex flex-column">
                                            <span class="badge text-bg-light border align-self-start mb-2">
                                                <c:out value="${course.categoryName}" />
                                            </span>
                                            <h6 class="course-title mb-2">
                                                <c:out value="${course.title}" />
                                            </h6>
                                            <p class="text-muted small mb-1">
                                                <i class="bi bi-person me-1" aria-hidden="true"></i>
                                                <c:out value="${course.instructorName}" />
                                            </p>
                                            <p class="text-muted small mb-3">
                                                <i class="bi bi-people me-1" aria-hidden="true"></i>
                                                <c:out value="${course.studentCount}" /> đăng ký
                                                <span class="mx-1">·</span>
                                                <c:out value="${course.lessonCount}" /> bài học
                                            </p>
                                            <div class="mt-auto">
                                                <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                                   class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-light border text-muted mb-0" role="status">
                            Chưa có khóa học nào được xuất bản.
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp" />
