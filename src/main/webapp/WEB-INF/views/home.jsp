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
                        <p class="text-muted small mb-0">Các được quan tâm và đăng ký nhiều nhất</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/courses"
                        class="btn btn-sm btn-outline-primary d-none d-sm-inline-flex align-items-center gap-1">
                        Xem tất cả <i class="bi bi-chevron-right small"></i>
                    </a>
                </div>

                <!-- Grid: 5 1 inline-->
                <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
                    <!-- Course 1 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">1</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 2 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">2</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 3 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">3</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 4 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">4</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 5 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">5</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 6 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">6</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 7 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">7</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 8 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">8</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 9 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">9</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Course 10 -->
                    <div class="col">
                        <div class="card h-100 course-card shadow-sm">
                            <div class="course-thumb-blank">

                            </div>
                            <div class="card-body p-3 d-flex flex-column">
                                <h6 class="course-title mb-3">10</h6>
                                <div class="mt-auto">
                                    <a href="${pageContext.request.contextPath}/courses"
                                        class="btn btn-sm btn-outline-primary w-100">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </section>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp" />
