<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Manager Dashboard - LMS" />
    <jsp:param name="activeNav" value="dashboard" />
    <jsp:param name="customCss" value="assets/css/student-home.css" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">

    <%-- Page Header --%>
    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-2 mb-4">
        <div>
            <h2 class="h4 fw-bold mb-1">Manager Dashboard</h2>
            <p class="text-muted small mb-0">Tổng quan tình hình khóa học và lượng học sinh đăng ký trên hệ thống</p>
        </div>
    </div>

    <%-- Metrics Cards --%>
    <div class="row g-3 mb-4">
        <%-- Card 1: Tổng khóa học --%>
        <div class="col-12 col-md-4">
            <div class="bg-white border rounded shadow-sm p-3 p-md-4 h-100 d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-semibold text-uppercase">Tổng khóa học</div>
                    <div class="fs-2 fw-bold text-dark mt-1"><c:out value="${metrics.totalCourses}" /></div>
                    <div class="small text-muted mt-1">Toàn bộ khóa học trên hệ thống</div>
                </div>
                <div class="rounded-circle bg-primary bg-opacity-10 p-3 text-primary d-flex align-items-center justify-content-center" style="width: 56px; height: 56px;">
                    <i class="bi bi-book-half fs-3"></i>
                </div>
            </div>
        </div>

        <%-- Card 2: Số khóa học chờ duyệt --%>
        <div class="col-12 col-md-4">
            <div class="bg-white border rounded shadow-sm p-3 p-md-4 h-100 d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-semibold text-uppercase">Số khóa học chờ duyệt</div>
                    <div class="fs-2 fw-bold text-warning mt-1"><c:out value="${metrics.pendingCourses}" /></div>
                    <div class="small text-muted mt-1">Khóa học trạng thái Draft / chờ duyệt</div>
                </div>
                <div class="rounded-circle bg-warning bg-opacity-10 p-3 text-warning d-flex align-items-center justify-content-center" style="width: 56px; height: 56px;">
                    <i class="bi bi-hourglass-split fs-3"></i>
                </div>
            </div>
        </div>

        <%-- Card 3: Tổng số lượng học sinh đăng ký khóa --%>
        <div class="col-12 col-md-4">
            <div class="bg-white border rounded shadow-sm p-3 p-md-4 h-100 d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-semibold text-uppercase">Tổng học sinh đăng ký khóa</div>
                    <div class="fs-2 fw-bold text-success mt-1"><c:out value="${metrics.totalStudents}" /></div>
                    <div class="small text-muted mt-1">Học sinh tham gia các khóa học</div>
                </div>
                <div class="rounded-circle bg-success bg-opacity-10 p-3 text-success d-flex align-items-center justify-content-center" style="width: 56px; height: 56px;">
                    <i class="bi bi-people-fill fs-3"></i>
                </div>
            </div>
        </div>
    </div>

    <%-- Bảng Top 5 Course nhiều người đăng ký nhất --%>
    <div class="bg-white border rounded shadow-sm p-3 p-md-4">
        <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
            <div>
                <h3 class="h5 fw-bold mb-1">Top 5 khóa học nhiều người đăng ký nhất</h3>
                <p class="text-muted small mb-0">Danh sách các khóa học dẫn đầu về số lượt đăng ký của học sinh</p>
            </div>
            <span class="badge text-bg-primary px-3 py-2 fs-6">
                <i class="bi bi-trophy-fill me-1"></i>Top 5 Courses
            </span>
        </div>

        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th style="width: 50px;">#</th>
                        <th>Tên course</th>
                        <th>Expert phụ trách</th>
                        <th class="text-center">Số lượt đăng ký</th>
                        <th class="text-center">State</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty topCourses}">
                            <tr>
                                <td colspan="5" class="text-center text-muted py-4">
                                    Chưa có dữ liệu khóa học nào.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="c" items="${topCourses}" varStatus="loop">
                                <tr>
                                    <td class="text-muted fw-bold">
                                        <c:choose>
                                            <c:when test="${loop.index == 0}">
                                                <span class="badge bg-warning text-dark rounded-circle" style="width: 24px; height: 24px; display: inline-flex; align-items: center; justify-content: center;">1</span>
                                            </c:when>
                                            <c:when test="${loop.index == 1}">
                                                <span class="badge bg-secondary text-white rounded-circle" style="width: 24px; height: 24px; display: inline-flex; align-items: center; justify-content: center;">2</span>
                                            </c:when>
                                            <c:when test="${loop.index == 2}">
                                                <span class="badge bg-danger text-white rounded-circle" style="width: 24px; height: 24px; display: inline-flex; align-items: center; justify-content: center;">3</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted ms-2">${loop.index + 1}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="fw-semibold text-dark">
                                            <c:out value="${c.title}" />
                                        </div>
                                        <div class="small text-muted">ID: #${c.courseId}</div>
                                    </td>
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <i class="bi bi-person-badge text-primary"></i>
                                            <span><c:out value="${c.instructorName}" /></span>
                                        </div>
                                    </td>
                                    <td class="text-center">
                                        <span class="badge text-bg-light border px-3 py-2 fs-6 fw-semibold text-primary">
                                            <i class="bi bi-person-check-fill me-1"></i><c:out value="${c.registrationCount}" />
                                        </span>
                                    </td>
                                    <td class="text-center">
                                        <c:choose>
                                            <c:when test="${c.status == 'PUBLISHED'}">
                                                <span class="badge text-bg-success px-3 py-2">
                                                    <i class="bi bi-check-circle me-1"></i>Published
                                                </span>
                                            </c:when>
                                            <c:when test="${c.status == 'DRAFT'}">
                                                <span class="badge text-bg-warning text-dark px-3 py-2">
                                                    <i class="bi bi-pencil-square me-1"></i>Draft
                                                </span>
                                            </c:when>
                                            <c:when test="${c.status == 'INACTIVE'}">
                                                <span class="badge text-bg-danger px-3 py-2">
                                                    <i class="bi bi-x-circle me-1"></i>Inactive
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge text-bg-secondary px-3 py-2">
                                                    <c:out value="${c.status}" />
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
