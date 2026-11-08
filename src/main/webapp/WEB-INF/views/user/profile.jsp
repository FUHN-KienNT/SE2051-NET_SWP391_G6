<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hồ sơ cá nhân - LMS" />
    <jsp:param name="customCss" value="assets/css/profile.css" />
</jsp:include>

<c:choose>
    <c:when test="${formSubmitted}">
        <c:set var="displayFullName" value="${formFullName}" />
        <c:set var="displayPhone" value="${formPhone}" />
        <c:set var="displayNote" value="${formNote}" />
    </c:when>
    <c:otherwise>
        <c:set var="displayFullName" value="${profile.fullName}" />
        <c:set var="displayPhone" value="${profile.phone}" />
        <c:set var="displayNote" value="${profile.note}" />
    </c:otherwise>
</c:choose>

<main class="profile-page flex-grow-1 py-4 py-lg-5">
    <div class="container profile-container">
        <header class="mb-4">
            <p class="profile-eyebrow mb-2">TÀI KHOẢN HỌC VIÊN</p>
            <h1 class="h2 fw-bold mb-2">Hồ sơ cá nhân</h1>
            <p class="text-secondary mb-0">Quản lý thông tin cá nhân, giới thiệu và ảnh đại diện của bạn.</p>
        </header>

        <c:if test="${not empty successMessage}">
            <div class="alert alert-success rounded-3" role="status">
                <i class="bi bi-check-circle-fill me-2"></i><c:out value="${successMessage}" />
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger rounded-3" role="alert">
                <i class="bi bi-exclamation-circle-fill me-2"></i><c:out value="${errorMessage}" />
            </div>
        </c:if>

        <section class="card profile-card border-0 rounded-4 mb-4" aria-label="Tóm tắt tài khoản">
            <div class="card-body p-4 p-lg-5">
                <div class="d-flex flex-column flex-md-row align-items-center align-items-md-start gap-4">
                    <div class="profile-avatar-block text-center flex-shrink-0">
                        <div class="profile-avatar-frame mx-auto">
                            <c:choose>
                                <c:when test="${profile.hasAvatar}">
                                    <img id="avatarPreview"
                                         src="${pageContext.request.contextPath}/profile?action=avatar&amp;v=${avatarCacheKey}"
                                         alt="Ảnh đại diện" class="profile-avatar-image">
                                    <div id="avatarPlaceholder" class="profile-avatar-placeholder d-none">
                                        <c:out value="${profile.fullName.substring(0, 1)}" />
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <img id="avatarPreview" src="" alt="Ảnh đại diện đã chọn"
                                         class="profile-avatar-image d-none">
                                    <div id="avatarPlaceholder" class="profile-avatar-placeholder">
                                        <c:choose>
                                            <c:when test="${not empty profile.fullName}">
                                                <c:out value="${profile.fullName.substring(0, 1)}" />
                                            </c:when>
                                            <c:otherwise>U</c:otherwise>
                                        </c:choose>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <label for="avatarInput" class="profile-avatar-upload" title="Chọn ảnh đại diện">
                                <i class="bi bi-camera-fill"></i>
                                <span class="visually-hidden">Chọn ảnh đại diện</span>
                            </label>
                        </div>
                        <div class="small text-secondary mt-2">JPG, PNG, GIF hoặc WEBP<br>Tối đa 2MB</div>
                    </div>

                    <div class="flex-grow-1 min-w-0 text-center text-md-start pt-md-2">
                        <div class="d-flex flex-wrap align-items-center justify-content-center justify-content-md-start gap-2 mb-2">
                            <h2 class="h3 fw-bold mb-0"><c:out value="${profile.fullName}" /></h2>
                            <span class="badge rounded-pill bg-primary-subtle text-primary">
                                <i class="bi bi-mortarboard-fill me-1"></i><c:out value="${currentUser.roleName}" />
                            </span>
                            <span class="badge rounded-pill ${profile.status == 'ACTIVE' ? 'bg-success-subtle text-success' : 'text-bg-secondary'}">
                                <i class="bi bi-circle-fill profile-status-dot me-1"></i>
                                <c:choose>
                                    <c:when test="${profile.status == 'ACTIVE'}">Đang hoạt động</c:when>
                                    <c:otherwise><c:out value="${profile.status}" /></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="text-secondary text-break">
                            <i class="bi bi-envelope me-2"></i><c:out value="${profile.email}" />
                        </div>
                        <div class="text-secondary mt-1">
                            <i class="bi bi-calendar3 me-2"></i>Tham gia
                            <c:choose>
                                <c:when test="${not empty profile.createdAt}">
                                    <fmt:formatDate value="${profile.createdAt}" pattern="dd/MM/yyyy" />
                                </c:when>
                                <c:otherwise>Chưa có dữ liệu</c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="profile-course-stats flex-shrink-0">
                        <div class="profile-stat">
                            <span class="profile-stat-icon text-primary"><i class="bi bi-journal-bookmark-fill"></i></span>
                            <div>
                                <div class="small text-secondary">Khóa học đã đăng ký</div>
                                <div class="fw-bold fs-5"><c:out value="${profile.registeredCourseCount}" /></div>
                            </div>
                        </div>
                        <div class="profile-stat">
                            <span class="profile-stat-icon text-success"><i class="bi bi-patch-check-fill"></i></span>
                            <div>
                                <div class="small text-secondary">Khóa học hoàn thành</div>
                                <div class="fw-bold fs-5"><c:out value="${profile.completedCourseCount}" /></div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="card profile-card border-0 rounded-4" aria-labelledby="profile-form-title">
            <div class="card-body p-4 p-lg-5">
                <div class="d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-2 mb-4 pb-3 border-bottom">
                    <div>
                        <h2 id="profile-form-title" class="h4 fw-bold mb-1">
                            <i class="bi bi-person-vcard text-primary me-2"></i>Thông tin cá nhân &amp; liên hệ
                        </h2>
                        <p class="text-secondary small mb-0">Email được dùng để đăng nhập và không thể thay đổi tại đây.</p>
                    </div>
                    <span class="small text-secondary"><i class="bi bi-shield-check me-1"></i>Thông tin tài khoản</span>
                </div>

                <form method="post" enctype="multipart/form-data"
                      action="${pageContext.request.contextPath}/profile" id="profileForm">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>" />
                    <input type="file" id="avatarInput" name="avatar" class="visually-hidden"
                           accept="image/jpeg,image/png,image/gif,image/webp">

                    <div class="row g-4">
                        <div class="col-12">
                            <label for="fullName" class="form-label fw-semibold">Họ và tên <span class="text-danger">*</span></label>
                            <div class="input-group profile-input-group">
                                <span class="input-group-text"><i class="bi bi-person"></i></span>
                                <input type="text" class="form-control" id="fullName" name="fullName" maxlength="100" required
                                       value="<c:out value='${displayFullName}'/>">
                            </div>
                        </div>

                        <div class="col-12">
                            <label for="email" class="form-label fw-semibold">Địa chỉ Email</label>
                            <div class="input-group profile-input-group">
                                <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                                <input type="email" class="form-control" id="email" value="<c:out value='${profile.email}'/>" readonly>
                                <span class="input-group-text bg-white text-secondary small"><i class="bi bi-lock-fill me-1"></i>Định danh</span>
                            </div>
                        </div>

                        <div class="col-12 col-md-6">
                            <label for="phone" class="form-label fw-semibold">Số điện thoại</label>
                            <div class="input-group profile-input-group">
                                <span class="input-group-text"><i class="bi bi-telephone"></i></span>
                                <input type="tel" class="form-control" id="phone" name="phone" maxlength="20"
                                       placeholder="Ví dụ: 0912 345 678"
                                       value="<c:out value='${displayPhone}'/>">
                            </div>
                        </div>

                        <div class="col-12">
                            <label for="note" class="form-label fw-semibold">Giới thiệu</label>
                            <div class="input-group profile-input-group">
                                <span class="input-group-text align-items-start pt-3"><i class="bi bi-person-lines-fill"></i></span>
                                <textarea class="form-control" id="note" name="note" rows="4"
                                          placeholder="Viết vài dòng giới thiệu về bạn"><c:out value="${displayNote}" /></textarea>
                            </div>
                            <div class="form-text">Thông tin này được lưu trong hồ sơ của bạn.</div>
                        </div>

                        <div class="col-12 d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3 pt-3 border-top">
                            <a class="btn btn-outline-secondary rounded-3 px-4" href="${pageContext.request.contextPath}/profile">
                                <i class="bi bi-x-lg me-2"></i>Hủy bỏ
                            </a>
                            <div class="d-flex flex-column flex-sm-row gap-2">
                                <c:if test="${currentUser.role == 'STUDENT'}">
                                    <a class="btn btn-light rounded-3 px-4" href="${pageContext.request.contextPath}/my-courses">
                                        <i class="bi bi-journal-bookmark me-2"></i>Khóa học của tôi
                                    </a>
                                </c:if>
                                <a class="btn btn-light rounded-3 px-4" href="${pageContext.request.contextPath}/change-password">
                                    <i class="bi bi-key me-2"></i>Đổi mật khẩu
                                </a>
                                <button type="submit" class="btn btn-primary rounded-3 px-4 fw-semibold">
                                    <i class="bi bi-floppy me-2"></i>Lưu thay đổi
                                </button>
                            </div>
                        </div>
                    </div>
                </form>
            </div>
        </section>
    </div>
</main>

<script>
    (() => {
        const input = document.getElementById('avatarInput');
        const preview = document.getElementById('avatarPreview');
        const placeholder = document.getElementById('avatarPlaceholder');
        if (!input || !preview) return;

        input.addEventListener('change', () => {
            const file = input.files && input.files[0];
            if (!file) return;
            if (file.size > 2 * 1024 * 1024) {
                alert('Ảnh đại diện không được vượt quá 2MB.');
                input.value = '';
                return;
            }
            if (!['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)) {
                alert('Vui lòng chọn ảnh JPG, PNG, GIF hoặc WEBP.');
                input.value = '';
                return;
            }
            const reader = new FileReader();
            reader.onload = event => {
                preview.src = event.target.result;
                preview.classList.remove('d-none');
                if (placeholder) placeholder.classList.add('d-none');
                const headerAvatar = document.getElementById('headerAvatarImage');
                const headerAvatarFallback = document.getElementById('headerAvatarFallback');
                if (headerAvatar) {
                    headerAvatar.src = event.target.result;
                    headerAvatar.classList.remove('d-none');
                }
                if (headerAvatarFallback) headerAvatarFallback.classList.add('d-none');
            };
            reader.readAsDataURL(file);
        });
    })();
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
