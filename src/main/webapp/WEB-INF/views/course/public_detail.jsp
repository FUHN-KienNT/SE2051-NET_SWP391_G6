<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Chi tiết khóa học - LMS" />
    <jsp:param name="customCss" value="assets/css/public-course-detail.css" />
    <jsp:param name="activeNav" value="courses" />
</jsp:include>

<main class="public-detail-page flex-grow-1">
    <div class="container py-4 py-md-5">
        <c:if test="${not empty error or empty course}">
            <div class="alert alert-warning d-flex align-items-center gap-2" role="alert">
                <i class="bi bi-exclamation-triangle"></i>
                <span>
                    <c:choose>
                        <c:when test="${not empty error}">
                            <c:out value="${error}" />
                        </c:when>
                        <c:otherwise>Không tìm thấy khóa học.</c:otherwise>
                    </c:choose>
                </span>
            </div>
            <a href="${pageContext.request.contextPath}/student/home#recommended-courses" class="btn btn-outline-primary btn-sm">
                Về danh sách khóa học
            </a>
        </c:if>

        <c:if test="${empty error and not empty course}">
            <nav class="public-breadcrumb mb-3" aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item">
                        <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
                    </li>
                    <li class="breadcrumb-item">
                        <a href="${pageContext.request.contextPath}/student/home#recommended-courses">Khóa học</a>
                    </li>
                    <li class="breadcrumb-item active" aria-current="page">
                        <c:out value="${course.title}" />
                    </li>
                </ol>
            </nav>

            <div class="row g-4">
                <div class="col-12 col-lg-8">
                    <section class="detail-card detail-hero mb-4">
                        <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
                            <span class="hero-chip">
                                <i class="bi bi-tag"></i>
                                <c:out value="${course.categoryName}" />
                            </span>
                            <span class="hero-chip success">
                                <i class="bi bi-check-circle-fill"></i>
                                Đã kiểm duyệt &amp; Published
                            </span>
                        </div>
                        <h1 class="detail-title">
                            <c:out value="${course.title}" />
                        </h1>
                        <p class="detail-lead">
                            <c:choose>
                                <c:when test="${not empty course.description}">
                                    <c:out value="${course.description}" />
                                </c:when>
                                <c:otherwise>Chưa có mô tả cho khóa học này.</c:otherwise>
                            </c:choose>
                        </p>
                        <div class="hero-meta">
                            <div class="hero-meta-item">
                                <span class="hero-avatar">
                                    <i class="bi bi-person"></i>
                                </span>
                                <div>
                                    <div class="hero-meta-label">Giảng viên phụ trách</div>
                                    <div class="hero-meta-value">
                                        <c:out value="${not empty course.instructorName ? course.instructorName : 'Chuyên gia LMS'}" />
                                    </div>
                                </div>
                            </div>
                            <div class="hero-meta-item">
                                <i class="bi bi-journal-text"></i>
                                <span>${course.lessonCount} bài học</span>
                            </div>
                            <div class="hero-meta-item">
                                <i class="bi bi-people"></i>
                                <span>${course.studentCount} học viên đã tham gia</span>
                            </div>
                        </div>
                    </section>

                    <section class="detail-card">
                        <h2 class="about-heading">
                            <i class="bi bi-journal-bookmark"></i>
                            Giới thiệu khóa học
                        </h2>

                        <div class="about-block">
                            <h3 class="about-subheading">
                                <i class="bi bi-info-circle"></i>
                                Mô tả khóa học
                            </h3>
                            <p class="about-text mb-0">
                                <c:choose>
                                    <c:when test="${not empty course.description}">
                                        <c:out value="${course.description}" />
                                    </c:when>
                                    <c:otherwise>Chưa có mô tả chi tiết cho khóa học này.</c:otherwise>
                                </c:choose>
                            </p>
                        </div>

                        <c:if test="${not empty course.learningObjectives}">
                            <div class="about-block">
                                <h3 class="about-subheading success">
                                    <i class="bi bi-check-circle-fill"></i>
                                    Mục tiêu học tập (Bạn sẽ học được gì?)
                                </h3>
                                <ul class="objective-grid">
                                    <c:forEach var="objective" items="${course.learningObjectives}">
                                        <li>
                                            <i class="bi bi-check-circle-fill"></i>
                                            <span><c:out value="${objective}" /></span>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </div>
                        </c:if>

                        <c:if test="${not empty course.targetAudience}">
                            <div class="about-block mb-0">
                                <h3 class="about-subheading">
                                    <i class="bi bi-people"></i>
                                    Đối tượng phù hợp (Ai nên tham gia khóa học này?)
                                </h3>
                                <ul class="audience-list">
                                    <c:forEach var="audience" items="${course.targetAudience}" varStatus="st">
                                        <li>
                                            <c:choose>
                                                <c:when test="${st.index == 0}"><i class="bi bi-mortarboard"></i></c:when>
                                                <c:when test="${st.index == 1}"><i class="bi bi-code-slash"></i></c:when>
                                                <c:otherwise><i class="bi bi-flower2"></i></c:otherwise>
                                            </c:choose>
                                            <span><c:out value="${audience}" /></span>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </div>
                        </c:if>
                    </section>
                </div>

                <aside class="col-12 col-lg-4">
                    <div class="detail-sidebar">
                        <div class="sidebar-thumb">
                            <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                 alt="<c:out value='${course.title}'/>"
                                 onerror="this.onerror=null; this.src='https://placehold.co/640x360/1e293b/64748b?text=LMS';">
                        </div>

                        <%-- Trạng thái: Đã đăng ký → Tiếp tục học (chuyển sang Lesson View); Chưa đăng ký → Đăng ký --%>
                        <c:choose>
                            <c:when test="${isExpertOwner}">
                                <a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}"
                                   class="btn-enroll-course">
                                    <i class="bi bi-play-circle-fill"></i>
                                    Xem bài học
                                </a>
                            </c:when>
                            <c:when test="${isAlreadyRegistered}">
                                <a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}"
                                   class="btn-enroll-course btn-continue-learning">
                                    <i class="bi bi-play-circle-fill"></i>
                                    Tiếp tục học
                                </a>
                            </c:when>
                            <c:when test="${course.price > 0}">
                                <a href="${pageContext.request.contextPath}/courses/checkout?id=${course.courseId}"
                                   class="btn-enroll-course">
                                    <i class="bi bi-box-arrow-in-right"></i>
                                    Đăng ký khóa học
                                </a>
                            </c:when>
                            <c:otherwise>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/courses/enroll-free"
                                      class="m-0">
                                    <input type="hidden" name="courseId" value="${course.courseId}" />
                                    <button type="submit" class="btn-enroll-course w-100 border-0">
                                        <i class="bi bi-box-arrow-in-right"></i>
                                        Đăng ký miễn phí
                                    </button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                        <div class="sidebar-info">
                            <h3>Thông tin khóa học:</h3>
                            <div class="info-row">
                                <span><i class="bi bi-tag"></i> Danh mục</span>
                                <strong><c:out value="${course.categoryName}" /></strong>
                            </div>
                            <div class="info-row">
                                <span><i class="bi bi-journal-text"></i> Số bài học</span>
                                <strong>${course.lessonCount} bài học đầy đủ</strong>
                            </div>
                            <div class="info-row">
                                <span><i class="bi bi-person"></i> Giảng viên</span>
                                <strong>
                                    <c:out value="${not empty course.instructorName ? course.instructorName : 'Chuyên gia LMS'}" />
                                </strong>
                            </div>
                            <div class="info-row">
                                <span><i class="bi bi-display"></i> Hình thức</span>
                                <strong>Trực tuyến</strong>
                            </div>
                        </div>
                    </div>
                </aside>
            </div>
        </c:if>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
