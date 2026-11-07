<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="${createMode ? 'Tạo bài học' : (editMode ? 'Chỉnh sửa bài học' : 'Chi tiết bài học')} - LMS" />
    <jsp:param name="customCss" value="assets/css/expert-lesson-detail.css" />
    <jsp:param name="activeNav" value="lesson-management" />
</jsp:include>

<main class="expert-lesson-detail flex-grow-1 py-4">
    <div class="container">

        <!-- Breadcrumb -->
        <nav class="eld-breadcrumb" aria-label="Breadcrumb">
            <ol>
                <li><a href="${pageContext.request.contextPath}/expert/dashboard">
                    <i class="bi bi-house-door"></i> Dashboard</a>
                </li>
                <li><a href="${pageContext.request.contextPath}/expert/lessons">Bài học</a></li>
                <li aria-current="page">
                    <c:choose>
                        <c:when test="${createMode}">Tạo bài học</c:when>
                        <c:otherwise>Chi tiết bài học</c:otherwise>
                    </c:choose>
                </li>
            </ol>
        </nav>

        <!-- Page Title -->
        <h1 class="eld-page-title">
            <c:choose>
                <c:when test="${createMode}">Tạo bài học mới</c:when>
                <c:when test="${editMode}">Chỉnh sửa bài học: </c:when>
                <c:otherwise>Chi tiết bài học: </c:otherwise>
            </c:choose>
            <c:if test="${not createMode}"><c:out value="${lesson.title}" /></c:if>
        </h1>

        <!-- Alert Messages -->
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i><c:out value="${successMessage}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${errorMessage}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${createMode}">
                <c:url var="lessonFormAction" value="/expert/lesson/create" />
            </c:when>
            <c:otherwise>
                <c:url var="lessonFormAction" value="/expert/lesson/detail">
                    <c:param name="id" value="${lesson.lessonId}" />
                </c:url>
            </c:otherwise>
        </c:choose>
        <form id="lessonDetailForm" method="post" action="${lessonFormAction}">

            <!-- ═══════════ Section 1: Thông tin cơ bản bài học ═══════════ -->
            <section class="eld-section">
                <div class="eld-section-header">
                    <div class="eld-section-icon blue">
                        <i class="bi bi-info-circle-fill"></i>
                    </div>
                    <h2 class="eld-section-title">1. Thông tin cơ bản bài học</h2>
                    <c:if test="${not createMode}">
                        <span class="eld-lesson-id">ID: LESSON-<c:out value="${lesson.lessonId}" /></span>
                    </c:if>
                </div>

                <div class="eld-section-body">
                    <!-- Tên bài học -->
                    <div class="eld-field">
                        <label class="eld-field-label" for="lessonTitle">
                            Tên bài học <span class="eld-required">*</span>
                        </label>
                        <c:choose>
                            <c:when test="${editMode}">
                                <input type="text" class="form-control eld-input" id="lessonTitle"
                                       name="title" value="<c:out value='${lesson.title}' />"
                                       required maxlength="200" placeholder="Nhập tên bài học...">
                            </c:when>
                            <c:otherwise>
                                <div class="eld-readonly-value"><c:out value="${lesson.title}" /></div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="row g-3">
                        <!-- Khóa học -->
                        <div class="col-12 col-md-6">
                            <div class="eld-field">
                                <label class="eld-field-label" for="lessonCourse">
                                    Khóa học trực thuộc <span class="eld-required">*</span>
                                </label>
                                <c:choose>
                                    <c:when test="${editMode}">
                                        <select class="form-select eld-input" id="lessonCourse"
                                                ${createMode ? 'name="courseId" required' : 'disabled'}>
                                            <c:if test="${createMode}">
                                                <option value="">-- Chọn khóa học --</option>
                                            </c:if>
                                            <c:forEach var="course" items="${courses}">
                                                <option value="${course.courseId}"
                                                    ${course.courseId == lesson.courseId ? 'selected' : ''}>
                                                    <c:out value="${course.title}" />
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="eld-readonly-value"><c:out value="${courseTitle}" /></div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- Module -->
                        <div class="col-12 col-md-6">
                            <div class="eld-field">
                                <label class="eld-field-label" for="lessonModule">
                                    Thuộc Module / Chương học <span class="eld-required">*</span>
                                </label>
                                <c:choose>
                                    <c:when test="${editMode}">
                                        <div id="existingModuleField"
                                             <c:if test="${createModule}">hidden</c:if>>
                                            <select class="form-select eld-input" id="lessonModule"
                                                    name="moduleId" required>
                                                <c:if test="${createMode}">
                                                    <option value="">-- Chọn Module --</option>
                                                </c:if>
                                                <c:forEach var="module" items="${modules}">
                                                    <option value="${module.moduleId}" data-course-id="${module.courseId}"
                                                            data-next-order="${module.nextLessonOrder}"
                                                        ${module.moduleId == lesson.moduleId ? 'selected' : ''}>
                                                        <c:out value="${module.title}" />
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <c:if test="${createMode}">
                                            <div class="form-check mt-2">
                                                <input class="form-check-input" type="checkbox" id="createNewModule"
                                                       name="createModule" value="true"
                                                       ${createModule ? 'checked' : ''}>
                                                <label class="form-check-label" for="createNewModule">
                                                    Tạo Module mới cho khóa học này
                                                </label>
                                            </div>
                                            <div id="newModuleField" class="mt-2"
                                                 <c:if test="${not createModule}">hidden</c:if>>
                                                <input type="text" class="form-control eld-input" id="newModuleTitle"
                                                       name="newModuleTitle" value="<c:out value='${newModuleTitle}' />"
                                                       maxlength="200" placeholder="Nhập tên Module mới...">
                                            </div>
                                        </c:if>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="eld-readonly-value"><c:out value="${moduleTitle}" /></div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>

                    <!-- Thứ tự bài học -->
                    <div class="eld-field" style="max-width: 280px;">
                        <label class="eld-field-label" for="lessonOrder">
                            Thứ tự bài học <span class="eld-required">*</span>
                        </label>
                        <c:choose>
                            <c:when test="${editMode}">
                                <input type="number" class="form-control eld-input" id="lessonOrder"
                                       name="orderIndex" value="${lesson.orderIndex}"
                                       required min="1" step="1">
                                <small class="eld-field-hint">Xác định vị trí hiển thị trong Module</small>
                            </c:when>
                            <c:otherwise>
                                <div class="eld-readonly-value">${lesson.orderIndex}</div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </section>

            <!-- ═══════════ Section 2: Nội dung bài học ═══════════ -->
            <section class="eld-section">
                <div class="eld-section-header">
                    <div class="eld-section-icon purple">
                        <i class="bi bi-file-earmark-text-fill"></i>
                    </div>
                    <h2 class="eld-section-title">2. Nội dung bài học</h2>
                    <c:if test="${editMode}">
                        <span class="eld-char-count" id="contentCharCount">0 từ</span>
                    </c:if>
                </div>

                <div class="eld-section-body">
                    <c:choose>
                        <c:when test="${editMode}">
                            <!-- Toolbar -->
                            <div class="eld-editor-toolbar" id="editorToolbar">
                                <button type="button" class="eld-toolbar-btn" data-action="bold" title="In đậm (Ctrl+B)">
                                    <b>B</b>
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="italic" title="In nghiêng (Ctrl+I)">
                                    <i>I</i>
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="h2" title="Tiêu đề H2">
                                    H2
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="h3" title="Tiêu đề H3">
                                    H3
                                </button>
                                <span class="eld-toolbar-sep"></span>
                                <button type="button" class="eld-toolbar-btn" data-action="ul" title="Danh sách">
                                    <i class="bi bi-list-ul"></i>
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="ol" title="Danh sách đánh số">
                                    <i class="bi bi-list-ol"></i>
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="quote" title="Trích dẫn">
                                    <i class="bi bi-blockquote-left"></i>
                                </button>
                                <button type="button" class="eld-toolbar-btn" data-action="code" title="Code block">
                                    <i class="bi bi-code-slash"></i>
                                </button>
                                <span class="eld-toolbar-sep"></span>
                                <button type="button" class="eld-toolbar-btn" data-action="link" title="Chèn liên kết">
                                    <i class="bi bi-link-45deg"></i>
                                </button>
                            </div>
                            <textarea class="form-control eld-content-editor" id="lessonContent"
                                      name="content" rows="16"
                                      placeholder="Nhập nội dung bài học tại đây... Hỗ trợ Markdown."><c:out value="${lesson.content}" /></textarea>
                        </c:when>
                        <c:otherwise>
                            <div class="eld-content-preview" id="contentPreview">
                                <c:choose>
                                    <c:when test="${not empty lesson.content}">
                                        <pre class="eld-content-raw"><c:out value="${lesson.content}" /></pre>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-muted fst-italic">Chưa có nội dung bài học.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

            <!-- ═══════════ Section 3: Tài nguyên đa phương tiện ═══════════ -->
            <section class="eld-section">
                <div class="eld-section-header">
                    <div class="eld-section-icon orange">
                        <i class="bi bi-collection-play-fill"></i>
                    </div>
                    <div>
                        <h2 class="eld-section-title mb-0">3. Tài nguyên đa phương tiện & Tài liệu tham khảo</h2>
                        <p class="eld-section-subtitle">Quản lý video trực tuyến và tệp bài giảng đính kèm</p>
                    </div>
                </div>

                <div class="eld-section-body">
                    <!-- Video URL -->
                    <div class="eld-field">
                        <label class="eld-field-label" for="lessonVideoUrl">
                            <i class="bi bi-camera-video-fill me-1 text-primary"></i>
                            Đường dẫn Video bài giảng (URL)
                        </label>
                        <c:choose>
                            <c:when test="${editMode}">
                                <div class="input-group">
                                    <span class="input-group-text"><i class="bi bi-link-45deg"></i></span>
                                    <input type="url" class="form-control eld-input" id="lessonVideoUrl"
                                           name="videoUrl" value="<c:out value='${lesson.videoUrl}' />"
                                           placeholder="https://...">
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="eld-readonly-value">
                                    <c:choose>
                                        <c:when test="${not empty lesson.videoUrl}">
                                            <i class="bi bi-link-45deg me-1"></i>
                                            <a href="<c:out value='${lesson.videoUrl}' />" target="_blank"
                                               rel="noopener noreferrer"><c:out value="${lesson.videoUrl}" /></a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted fst-italic">Chưa có video</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Video Preview -->
                    <c:if test="${createMode or not empty lesson.videoUrl}">
                        <div class="eld-video-section">
                            <label class="eld-field-label">
                                KHUNG XEM TRƯỚC VIDEO (PREVIEW PLAYER)
                            </label>
                            <div class="eld-video-wrapper" id="videoPreviewWrapper">
                                <div class="eld-video-placeholder" id="videoPlaceholder">
                                    <i class="bi bi-play-circle-fill"></i>
                                    <span>Nhấn để xem trước video</span>
                                </div>
                            </div>
                        </div>
                    </c:if>
                </div>
            </section>

            <!-- ═══════════ Bottom Status Bar & Actions ═══════════ -->
            <div class="eld-bottom-bar">
                <div class="eld-status-info">
                    <i class="bi bi-check-circle-fill text-success me-1"></i>
                    <c:choose>
                        <c:when test="${createMode}">
                            Hoàn thiện thông tin để tạo bài học mới
                        </c:when>
                        <c:when test="${editMode}">
                            Hệ thống sẵn sàng: Lưu trực tiếp không cần qua quy trình duyệt
                        </c:when>
                        <c:otherwise>
                            Chế độ xem — dữ liệu chỉ đọc
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="eld-actions">
                    <a href="${pageContext.request.contextPath}/expert/lessons" class="btn eld-btn-cancel">Hủy</a>
                    <c:choose>
                        <c:when test="${createMode}">
                            <button type="submit" class="btn eld-btn-save">
                                <i class="bi bi-plus-lg me-1"></i> Tạo bài học
                            </button>
                        </c:when>
                        <c:when test="${editMode}">
                            <button type="submit" class="btn eld-btn-save">
                                <i class="bi bi-check-lg me-1"></i> Lưu bài học
                            </button>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/expert/lesson/detail?id=${lesson.lessonId}&mode=edit"
                               class="btn eld-btn-save">
                                <i class="bi bi-pencil-square me-1"></i> Chuyển sang chỉnh sửa
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </form>

    </div>
</main>

<!-- Video URL for JS -->
<c:if test="${not empty lesson.videoUrl}">
    <input type="hidden" id="videoUrlData" value="<c:out value='${lesson.videoUrl}' />">
</c:if>

<script src="${pageContext.request.contextPath}/assets/js/expert-lesson-detail.js"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
