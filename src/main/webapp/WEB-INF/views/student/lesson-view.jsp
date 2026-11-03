<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- Header (Navbar, HTML head, CSS) -->
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="${currentLesson.title} - LMS.edu" />
    <jsp:param name="activeNav" value="my-courses" />
    <jsp:param name="customCss" value="assets/css/lesson-view.css" />
</jsp:include>

<div class="lv-container">
    <div class="row g-4">

        <!-- ══════════════════════════════════════════════
             1. SIDEBAR (MODULES & LESSONS LIST)
             ══════════════════════════════════════════════ -->
        <div class="col-12 col-lg-4 col-xl-3">
            <aside class="lv-sidebar">

                <!-- Course Info & Overall Progress Card -->
                <div class="lv-course-card">
                    <div class="lv-course-tags">
                        <span class="lv-tag-learning">
                            <c:choose>
                                <c:when test="${expertPreview}">Xem bài học</c:when>
                                <c:otherwise>Khóa học đang học</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="lv-tag-category"><c:out value="${course.categoryName}" /></span>
                    </div>

                    <h2 class="lv-course-title">
                        <c:out value="${course.courseTitle}" />
                    </h2>

                    <div class="lv-progress-box">
                        <div class="lv-progress-header">
                            <span class="lv-progress-label">
                                <c:choose>
                                    <c:when test="${expertPreview}">Nội dung khóa học</c:when>
                                    <c:otherwise>Tiến độ khóa học</c:otherwise>
                                </c:choose>
                            </span>
                            <span class="lv-progress-badge">
                                <c:choose>
                                    <c:when test="${expertPreview}">
                                        <c:out value="${course.totalLessons}" /> bài
                                    </c:when>
                                    <c:otherwise><c:out value="${course.progressPercent}" />%</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <c:if test="${not expertPreview}">
                            <div class="lv-progress-bar-track">
                                <div class="lv-progress-bar-fill" style="width: ${course.progressPercent}%;"></div>
                            </div>
                        </c:if>
                        <div class="lv-progress-subtext">
                            <c:choose>
                                <c:when test="${expertPreview}">
                                    <span class="done-info">
                                        <i class="bi bi-journal-text"></i>
                                        <c:out value="${course.totalLessons}" /> bài học
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="done-info">
                                        <i class="bi bi-check-circle-fill"></i>
                                        <c:out value="${course.completedLessons}" />/<c:out value="${course.totalLessons}" /> bài học đã hoàn thành
                                    </span>
                                    <span class="remain-info">
                                        Còn <c:out value="${course.remainingLessons}" /> bài
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>

                <!-- Modules & Lessons Accordion List -->
                <div class="lv-modules-list" id="lvModulesAccordion">
                    <c:forEach var="moduleItem" items="${modules}">
                        <div class="lv-module-card">
                            <button class="lv-module-header" type="button" data-bs-toggle="collapse"
                                    data-bs-target="#moduleCollapse${moduleItem.moduleId}"
                                    aria-expanded="${moduleItem.expanded ? 'true' : 'false'}"
                                    aria-controls="moduleCollapse${moduleItem.moduleId}">
                                <div class="lv-module-info">
                                    <div class="lv-module-tag">MODULE <c:out value="${moduleItem.moduleNumber}" /></div>
                                    <div class="lv-module-title" title="${moduleItem.title}"><c:out value="${moduleItem.title}" /></div>
                                </div>
                                <div class="lv-module-meta">
                                    <c:choose>
                                        <c:when test="${expertPreview}">
                                            <span class="lv-module-badge uncompleted">
                                                <c:out value="${moduleItem.totalCount}" /> bài học
                                            </span>
                                        </c:when>
                                        <c:when test="${moduleItem.completedCount == moduleItem.totalCount && moduleItem.totalCount > 0}">
                                            <span class="lv-module-badge">
                                                <i class="bi bi-check"></i> <c:out value="${moduleItem.completedCount}" />/<c:out value="${moduleItem.totalCount}" /> hoàn thành
                                            </span>
                                        </c:when>
                                        <c:when test="${moduleItem.completedCount > 0}">
                                            <span class="lv-module-badge">
                                                <i class="bi bi-check"></i> <c:out value="${moduleItem.completedCount}" />/<c:out value="${moduleItem.totalCount}" /> hoàn thành
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="lv-module-badge uncompleted">
                                                <c:out value="${moduleItem.completedCount}" />/<c:out value="${moduleItem.totalCount}" /> hoàn thành
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                    <i class="bi bi-chevron-down lv-module-chevron"></i>
                                </div>
                            </button>

                            <div class="collapse ${moduleItem.expanded ? 'show' : ''}" id="moduleCollapse${moduleItem.moduleId}">
                                <div class="lv-lessons-body">
                                    <c:forEach var="les" items="${moduleItem.lessons}">
                                        <c:set var="isActive" value="${les.lessonId == currentLesson.lessonId}" />
                                        <a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}&lessonId=${les.lessonId}"
                                           class="lv-lesson-item ${isActive ? 'active' : ''}">
                                            <c:choose>
                                                <c:when test="${expertPreview}">
                                                    <span class="lv-lesson-status-icon in-progress">
                                                        <i class="bi bi-play-circle-fill"></i>
                                                    </span>
                                                </c:when>
                                                <c:when test="${les.completed}">
                                                    <span class="lv-lesson-status-icon completed">
                                                        <i class="bi bi-check-circle-fill"></i>
                                                    </span>
                                                </c:when>
                                                <c:when test="${isActive}">
                                                    <span class="lv-lesson-status-icon in-progress">
                                                        <i class="bi bi-play-circle-fill"></i>
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="lv-lesson-status-icon not-started">
                                                        <i class="bi bi-circle"></i>
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                            <div class="lv-lesson-content">
                                                <div class="lv-lesson-title"><c:out value="${les.title}" /></div>
                                                <div class="lv-lesson-subtitle ${not expertPreview and les.completed ? 'completed' : ''}">
                                                    <c:choose>
                                                        <c:when test="${expertPreview}">Xem nội dung bài học</c:when>
                                                        <c:when test="${les.completed}">✔ Đã hoàn thành</c:when>
                                                        <c:when test="${isActive}">Đang học</c:when>
                                                        <c:otherwise>Chưa bắt đầu</c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>
                                            <c:if test="${not expertPreview && isActive && les.completed}">
                                                <span class="lv-active-pill">Hoàn thành</span>
                                            </c:if>
                                        </a>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>

            </aside>
        </div>

        <!-- ══════════════════════════════════════════════
             2. MAIN LESSON CONTENT (RIGHT COLUMN)
             ══════════════════════════════════════════════ -->
        <div class="col-12 col-lg-8 col-xl-9">
            <main class="lv-main-content">

                <!-- Breadcrumb -->
                <nav class="lv-breadcrumb" aria-label="breadcrumb">
                    <a href="${pageContext.request.contextPath}${expertPreview ? '/expert/dashboard' : '/student/home'}">Trang chủ</a>
                    <span class="separator">/</span>
                    <a href="${pageContext.request.contextPath}${expertPreview ? '/expert/dashboard#courseListSection' : '/student/my-courses'}">
                        Khóa học của tôi
                    </a>
                    <span class="separator">/</span>
                    <span><c:out value="${course.courseTitle}" /></span>
                    <span class="separator">/</span>
                    <span class="current"><c:out value="${currentLesson.title}" /></span>
                </nav>

                <!-- Lesson Header Info -->
                <div class="lv-header-meta">
                    <span class="lv-meta-tag">
                        <i class="bi bi-folder2-open"></i>
                        <c:out value="${not empty currentLesson.categoryTag ? currentLesson.categoryTag : course.categoryTag}" />
                    </span>
                    <span class="lv-meta-expert">
                        <i class="bi bi-person-circle"></i>
                        <c:out value="${currentLesson.expertName}" />
                    </span>
                </div>

                <h1 class="lv-main-title">
                    <c:out value="${currentLesson.title}" />
                </h1>

                <c:choose>
                    <c:when test="${expertPreview}">
                        <div class="lv-complete-btn" aria-label="Chế độ xem trước">
                            <i class="bi bi-eye"></i> Chế độ xem trước
                        </div>
                    </c:when>
                    <c:when test="${currentLesson.completed}">
                        <button type="button" class="lv-complete-btn" id="lvCompleteBtn"
                                data-course-id="${course.courseId}" data-lesson-id="${currentLesson.lessonId}">
                            <i class="bi bi-check-circle-fill"></i> Đã hoàn thành
                        </button>
                    </c:when>
                    <c:otherwise>
                        <button type="button" class="lv-complete-btn uncompleted" id="lvCompleteBtn"
                                data-course-id="${course.courseId}" data-lesson-id="${currentLesson.lessonId}">
                            <i class="bi bi-circle"></i> Đánh dấu hoàn thành
                        </button>
                    </c:otherwise>
                </c:choose>

                <!-- ══════════════════════════════════════════
                     3. VIDEO PLAYER
                     ══════════════════════════════════════════ -->
                <c:if test="${not empty currentLesson.videoUrl}">
                    <div class="ratio ratio-16x9 mb-4 rounded overflow-hidden shadow-sm">
                        <iframe src="${currentLesson.videoUrl}" 
                                title="YouTube video player" 
                                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" 
                                allowfullscreen>
                        </iframe>
                    </div>
                </c:if>

                <!-- ══════════════════════════════════════════
                     4. LESSON RICH CONTENT
                     ══════════════════════════════════════════ -->
                <div class="lv-lesson-text-body">
                    <c:out value="${currentLesson.contentHtml}" escapeXml="false" />
                </div>

                <!-- ══════════════════════════════════════════
                     5. BOTTOM NAVIGATION BUTTONS
                     ══════════════════════════════════════════ -->
                <div class="lv-bottom-nav">
                    <div>
                        <c:choose>
                            <c:when test="${not empty prevLesson}">
                                <a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}&lessonId=${prevLesson.lessonId}"
                                   class="lv-nav-btn lv-nav-btn-prev">
                                    <i class="bi bi-chevron-left"></i>
                                    <span>Bài trước: <c:out value="${prevLesson.title}" /></span>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="lv-nav-btn lv-nav-btn-prev disabled">
                                    <i class="bi bi-chevron-left"></i>
                                    <span>Bài trước</span>
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div>
                        <c:choose>
                            <c:when test="${not empty nextLesson}">
                                <a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}&lessonId=${nextLesson.lessonId}"
                                   class="lv-nav-btn lv-nav-btn-next">
                                    <span>Bài tiếp theo: <c:out value="${nextLesson.title}" /></span>
                                    <i class="bi bi-chevron-right"></i>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="lv-nav-btn lv-nav-btn-next disabled">
                                    <span>Bài tiếp theo</span>
                                    <i class="bi bi-chevron-right"></i>
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

            </main>
        </div>

    </div>
</div>

<!-- Footer -->
<jsp:include page="/WEB-INF/views/common/footer-mycourses.jsp" />

<!-- JS Script -->
<script src="${pageContext.request.contextPath}/assets/js/lesson-view.js"></script>

</body>
</html>
