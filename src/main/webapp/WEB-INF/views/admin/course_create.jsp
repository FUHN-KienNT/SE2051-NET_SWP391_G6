<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Create New Course - LMS Admin</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">

    <%-- Sidebar --%>
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">

        <%-- Topbar --%>
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <%-- Page heading --%>
            <div class="page-heading d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h4 class="fw-bold mb-1">Create New Course</h4>
                    <p class="text-muted small mb-0">Tạo khóa học mới (trạng thái Draft) và gửi cho Giảng viên (Expert) để bổ sung nội dung bài học.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/courses"
                   class="btn btn-outline-secondary">
                    <i class="fa-solid fa-arrow-left me-1"></i>
                    Back to Course List
                </a>
            </div>

            <%-- Alert message --%>
            <div id="fileErrorAlert" class="alert alert-danger alert-dismissible fade show d-none" role="alert">
                <i class="fa-solid fa-circle-exclamation me-2"></i>
                <span id="fileErrorMessage"></span>
                <button type="button" class="btn-close" onclick="this.parentElement.classList.add('d-none')"></button>
            </div>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/admin/courses" id="createCourseForm" enctype="multipart/form-data">
                <input type="hidden" name="action" value="create">

                <%-- Card 1: Thông tin cơ bản --%>
                <div class="admin-card mb-4">
                    <div class="admin-card-header">
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-book me-2 text-primary"></i>Course Information (Thông tin khóa học)
                        </h6>
                    </div>

                    <div class="admin-card-body">
                        <div class="row g-3">

                            <%-- Course Title --%>
                            <div class="col-md-12">
                                <label for="courseTitle" class="form-label fw-semibold">
                                    Course Title (Tên khóa học) <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control" id="courseTitle" name="title"
                                       required maxlength="200"
                                       placeholder="VD: Lập trình Java Web toàn diện từ cơ bản đến nâng cao"
                                       value="<c:out value='${title}'/>">
                            </div>

                            <%-- Category --%>
                            <div class="col-md-6">
                                <label for="categoryId" class="form-label fw-semibold">
                                    Category (Danh mục) <span class="text-danger">*</span>
                                </label>
                                <select class="form-select" id="categoryId" name="categoryId" required>
                                    <option value="">-- Chọn danh mục khóa học --</option>
                                    <c:forEach items="${categories}" var="cat">
                                        <option value="${cat.settingId}" ${categoryId == cat.settingId ? 'selected' : ''}>
                                            <c:out value="${cat.settingName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <%-- Assigned Expert --%>
                            <div class="col-md-6">
                                <label for="expertId" class="form-label fw-semibold">
                                    Assigned Expert (Giảng viên phụ trách) <span class="text-danger">*</span>
                                </label>
                                <select class="form-select" id="expertId" name="expertId" required>
                                    <option value="">-- Chọn Expert để gửi khóa học --</option>
                                    <c:forEach items="${experts}" var="exp">
                                        <option value="${exp.userId}" ${expertId == exp.userId ? 'selected' : ''}>
                                            <c:out value="${exp.fullName}"/> (<c:out value="${exp.email}"/>)
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="form-text">Khóa học sẽ xuất hiện trong màn hình của Giảng viên này để tiếp tục sửa.</div>
                            </div>

                            <%-- Price --%>
                            <div class="col-md-6">
                                <label for="coursePrice" class="form-label fw-semibold">
                                    Price (Học phí) <span class="text-danger">*</span>
                                </label>
                                <div class="input-group">
                                    <input type="number" step="any" min="0" class="form-control" id="coursePrice" name="price"
                                           required placeholder="0"
                                           value="<c:out value='${not empty price ? price : 0}'/>">
                                    <span class="input-group-text">₫ (VND)</span>
                                </div>
                                <div class="form-text">Học phí phải là số thực &ge; 0 (Nhập 0 nếu là khóa học miễn phí).</div>
                            </div>

                            <%-- Thumbnail (Chọn ảnh từ máy như avatar) --%>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">
                                    Thumbnail (Ảnh đại diện khóa học)
                                </label>
                                <div class="d-flex align-items-center gap-3">
                                    <div class="position-relative border rounded bg-light d-flex align-items-center justify-content-center overflow-hidden"
                                         style="width: 140px; height: 95px; flex-shrink: 0;" id="thumbBox">
                                        <img id="thumbnailPreview" src="" alt="Thumbnail Preview" class="d-none w-100 h-100" style="object-fit: cover;">
                                        <div id="thumbnailPlaceholder" class="text-center text-muted p-2">
                                            <i class="fa-solid fa-image fa-2x text-secondary mb-1"></i>
                                            <div style="font-size: 11px;">Chưa chọn ảnh</div>
                                        </div>
                                    </div>
                                    <div>
                                        <label for="courseThumbnailInput" class="btn btn-sm btn-outline-primary mb-1">
                                            <i class="fa-solid fa-camera me-1"></i> Chọn ảnh từ máy
                                        </label>
                                        <input type="file" id="courseThumbnailInput" name="thumbnail" class="d-none"
                                               accept="image/png,image/jpeg,image/gif,image/webp">
                                        <div class="form-text" style="font-size: 11px;">
                                            JPG, PNG, GIF, WEBP (Tối đa 5MB)
                                        </div>
                                        <div id="thumbnailFileName" class="small text-muted text-truncate" style="max-width: 200px;"></div>
                                    </div>
                                </div>
                            </div>

                            <%-- Course Description --%>
                            <div class="col-md-12">
                                <label for="courseDescription" class="form-label fw-semibold">
                                    Course Description (Mô tả khóa học)
                                </label>
                                <textarea class="form-control" id="courseDescription" name="description" rows="4"
                                          placeholder="Nhập mô tả tổng quan về kiến thức, kỹ năng và lộ trình học..."><c:out value="${description}"/></textarea>
                            </div>

                        </div>
                    </div>
                </div>

                <%-- Card 2: Module & Lesson (Tùy chọn không bắt buộc) --%>
                <div class="admin-card mb-4">
                    <div class="admin-card-header d-flex justify-content-between align-items-center">
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-layer-group me-2 text-info"></i>Initial Curriculum (Khung chương trình ban đầu - Không bắt buộc)
                        </h6>
                        <span class="badge bg-secondary-subtle text-secondary border">Optional</span>
                    </div>

                    <div class="admin-card-body">
                        <p class="text-muted small mb-3">
                            <i class="fa-solid fa-circle-info text-primary me-1"></i>
                            Bạn có thể tạo trước Module và Lesson đầu tiên hoặc để trống để Expert tự bổ sung sau.
                        </p>

                        <div class="row g-3">
                            <div class="col-md-6">
                                <label for="moduleTitle" class="form-label fw-semibold">
                                    Initial Module Title (Tên chương đầu tiên)
                                </label>
                                <input type="text" class="form-control" id="moduleTitle" name="moduleTitle"
                                       placeholder="VD: Chương 1: Giới thiệu và thiết lập môi trường"
                                       value="<c:out value='${moduleTitle}'/>">
                            </div>

                            <div class="col-md-6">
                                <label for="lessonTitle" class="form-label fw-semibold">
                                    Initial Lesson Title (Tên bài học đầu tiên)
                                </label>
                                <input type="text" class="form-control" id="lessonTitle" name="lessonTitle"
                                       placeholder="VD: Bài 1: Cài đặt JDK và IDE"
                                       value="<c:out value='${lessonTitle}'/>">
                                <div class="form-text">Chỉ tạo bài học nếu đã nhập tên chương bên cạnh.</div>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Form Action Buttons --%>
                <div class="d-flex align-items-center gap-2 mb-4">
                    <button type="submit" class="btn btn-primary px-4 py-2 fw-semibold">
                        <i class="fa-solid fa-paper-plane me-2"></i>Tạo khóa học &amp; Gửi cho Expert
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/courses" class="btn btn-outline-secondary px-4 py-2">
                        Hủy bỏ
                    </a>
                </div>

            </form>

        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js"></script>
<script>
    const toggle = document.getElementById("sidebarToggle");
    const sidebar = document.querySelector(".admin-sidebar");
    if (toggle && sidebar) {
        toggle.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }

    // Preview thumbnail khi chọn file từ máy
    const thumbInput = document.getElementById('courseThumbnailInput');
    const thumbPreview = document.getElementById('thumbnailPreview');
    const thumbPlaceholder = document.getElementById('thumbnailPlaceholder');
    const thumbFileName = document.getElementById('thumbnailFileName');

    if (thumbInput) {
        thumbInput.addEventListener('change', function () {
            const file = this.files && this.files[0];
            if (!file) return;

            if (file.size > 5 * 1024 * 1024) {
                const errAlert = document.getElementById('fileErrorAlert');
                const errMsg = document.getElementById('fileErrorMessage');
                if (errAlert && errMsg) {
                    errMsg.textContent = 'Dung lượng ảnh đại diện không được vượt quá 5MB!';
                    errAlert.classList.remove('d-none');
                }
                this.value = '';
                return;
            } else {
                const errAlert = document.getElementById('fileErrorAlert');
                if (errAlert) errAlert.classList.add('d-none');
            }

            if (thumbFileName) {
                thumbFileName.textContent = file.name;
            }

            const reader = new FileReader();
            reader.onload = function (e) {
                thumbPreview.src = e.target.result;
                thumbPreview.classList.remove('d-none');
                if (thumbPlaceholder) {
                    thumbPlaceholder.classList.add('d-none');
                }
            };
            reader.readAsDataURL(file);
        });
    }
</script>
</body>
</html>
