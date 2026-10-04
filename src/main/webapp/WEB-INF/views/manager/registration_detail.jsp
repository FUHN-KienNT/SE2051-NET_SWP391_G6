<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Registration Detail - LMS" />
    <jsp:param name="customCss" value="assets/css/student-home.css" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">

    <div class="mb-3">
        <%-- TODO: đổi sang /manager/registrations khi có Registration List --%>
        <a href="${pageContext.request.contextPath}/manager/dashboard"
           class="text-decoration-none small text-muted">
            <i class="bi bi-arrow-left me-1"></i>Quay lại danh sách
        </a>
    </div>

    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-2 mb-4">
        <div>
            <h2 class="h4 fw-bold mb-1">Registration Detail</h2>
            <p class="text-muted small mb-0">Chi tiết đăng ký khóa học (Manager)</p>
        </div>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success d-flex align-items-center gap-2" role="alert">
            <i class="bi bi-check-circle"></i>
            <span><c:out value="${successMessage}" /></span>
        </div>
    </c:if>

    <c:if test="${not empty error or empty registration}">
        <div class="alert alert-warning d-flex align-items-center gap-2" role="alert">
            <i class="bi bi-exclamation-triangle"></i>
            <span>
                <c:choose>
                    <c:when test="${not empty error}">
                        <c:out value="${error}" />
                    </c:when>
                    <c:otherwise>
                        Không tìm thấy đăng ký
                    </c:otherwise>
                </c:choose>
            </span>
        </div>
        <%-- TODO: đổi sang /manager/registrations khi có Registration List --%>
        <a href="${pageContext.request.contextPath}/manager/dashboard" class="btn btn-outline-primary btn-sm">
            Quay lại danh sách
        </a>
    </c:if>

    <c:if test="${empty error and not empty registration}">
        <div class="row g-4">

            <div class="col-12 col-lg-7">
                <div class="bg-white border rounded shadow-sm p-4 mb-4">
                    <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Thông tin đăng ký</h3>
                    <div class="row g-3 small">
                        <div class="col-12 col-md-4">
                            <div class="text-muted">ID Đăng ký</div>
                            <div class="fw-semibold"><c:out value="${registration.registrationId}" /></div>
                        </div>
                        <div class="col-12 col-md-4">
                            <div class="text-muted">Ngày đăng ký</div>
                            <div class="fw-semibold"><c:out value="${registration.enrolledAt}" /></div>
                        </div>
                        <div class="col-12 col-md-4">
                            <div class="text-muted">Tổng phí</div>
                            <div class="fw-semibold">
                                <fmt:formatNumber value="${registration.totalFee}" type="number"
                                                  groupingUsed="true" maxFractionDigits="0" /> đ
                            </div>
                        </div>
                    </div>
                </div>

                <div class="bg-white border rounded shadow-sm p-4 mb-4">
                    <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Thông tin học viên</h3>
                    <div class="row g-3 small">
                        <div class="col-12 col-md-6">
                            <div class="text-muted">Họ tên</div>
                            <div class="fw-semibold"><c:out value="${registration.studentFullName}" /></div>
                        </div>
                        <div class="col-12 col-md-6">
                            <div class="text-muted">Username</div>
                            <div class="fw-semibold"><c:out value="${registration.studentUsername}" /></div>
                        </div>
                        <div class="col-12 col-md-6">
                            <div class="text-muted">Email</div>
                            <div class="fw-semibold"><c:out value="${registration.studentEmail}" /></div>
                        </div>
                        <div class="col-12 col-md-6">
                            <div class="text-muted">Số điện thoại</div>
                            <div class="fw-semibold"><c:out value="${registration.studentPhone}" /></div>
                        </div>
                    </div>
                </div>

                <div class="bg-white border rounded shadow-sm p-4 mb-4">
                    <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Thông tin khóa học</h3>
                    <div class="row g-3 small">
                        <div class="col-12">
                            <div class="text-muted">Tên khóa học</div>
                            <div class="fw-semibold"><c:out value="${registration.courseTitle}" /></div>
                        </div>
                        <div class="col-12 col-md-4">
                            <div class="text-muted">Danh mục</div>
                            <div class="fw-semibold"><c:out value="${registration.courseCategoryName}" /></div>
                        </div>
                        <div class="col-12 col-md-4">
                            <div class="text-muted">Giảng viên</div>
                            <div class="fw-semibold"><c:out value="${registration.instructorName}" /></div>
                        </div>
                        <div class="col-12 col-md-4">
                            <div class="text-muted">Giá gốc</div>
                            <div class="fw-semibold">
                                <fmt:formatNumber value="${registration.originalPrice}" type="number"
                                                  groupingUsed="true" maxFractionDigits="0" /> đ
                            </div>
                        </div>
                    </div>
                </div>

                <div class="bg-white border rounded shadow-sm p-4">
                    <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Lịch sử trạng thái</h3>
                    <p class="mb-0 small">
                        <c:out value="${registration.statusHistory}" />
                    </p>
                </div>
            </div>

            <div class="col-12 col-lg-5">
                <div class="bg-white border rounded shadow-sm p-4 h-100">
                    <h3 class="h6 fw-bold text-uppercase text-muted mb-3">Cập nhật đăng ký</h3>
                    <form method="post"
                          action="${pageContext.request.contextPath}/manager/registrations/detail">
                        <input type="hidden" name="id" value="${registration.registrationId}" />

                        <div class="mb-3">
                            <label for="status" class="form-label small">Trạng thái</label>
                            <select id="status" name="status" class="form-select">
                                <option value="SUBMITTED" ${registration.status == 'SUBMITTED' ? 'selected' : ''}>Đã gửi</option>
                                <option value="APPROVED" ${registration.status == 'APPROVED' ? 'selected' : ''}>Đã phê duyệt</option>
                                <option value="PAID" ${registration.status == 'PAID' ? 'selected' : ''}>Đã thanh toán</option>
                                <option value="CANCELLED" ${registration.status == 'CANCELLED' ? 'selected' : ''}>Đã hủy</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="note" class="form-label small">Ghi chú</label>
                            <textarea id="note" name="note" class="form-control" rows="5"><c:out value="${registration.note}" /></textarea>
                        </div>

                        <div class="d-flex flex-wrap gap-2">
                            <button type="submit" class="btn btn-primary">
                                <i class="bi bi-save me-1"></i>Lưu thay đổi
                            </button>
                            <%-- TODO: đổi sang /manager/registrations khi có Registration List --%>
                            <a href="${pageContext.request.contextPath}/manager/dashboard"
                               class="btn btn-outline-secondary">
                                Quay lại danh sách
                            </a>
                        </div>
                    </form>
                </div>
            </div>

        </div>
    </c:if>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
