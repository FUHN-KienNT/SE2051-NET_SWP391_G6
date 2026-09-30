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
                        Nền tảng quản lý học tập và kiểm trSSa trực tuyến. Hệ thống MVC sẵn sàng tích hợp cơ sở dữ liệu
                        PostgreSQL.
                    </p>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-sm btn-primary px-3">Đăng
                            nhập</a>
                        <a href="${pageContext.request.contextPath}/register"
                            class="btn btn-sm btn-outline-primary px-3">Đăng ký tài khoản</a>
                    </div>
                </div>
            </div>
            <div class="row g-4 mt-2">
                <h4 class="fw-bold"><i class="bi bi-people-fill text-primary me-2"></i>Các vai trò trong hệ thống</h4>
                <div class="col-md-4">
                    <div class="card h-100 border-0 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title fw-bold text-danger"><i class="bi bi-shield-lock me-1"></i>Admin</h5>
                            <p class="card-text text-muted small">Cài đặt hệ thống, quản lý master data, phân quyền tài
                                khoản và danh mục khóa học.</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card h-100 border-0 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title fw-bold text-warning"><i class="bi bi-briefcase me-1"></i>Manager</h5>
                            <p class="card-text text-muted small">Quản lý tiến trình đăng ký học, duyệt yêu cầu và phân
                                bổ khóa học cho học viên.</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card h-100 border-0 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title fw-bold text-info"><i class="bi bi-patch-check me-1"></i>Expert</h5>
                            <p class="card-text text-muted small">Xây dựng bài giảng, soạn câu hỏi ngân hàng đề thi và
                                cấu hình bài thi quiz.</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card h-100 border-0 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title fw-bold text-success"><i class="bi bi-mortarboard me-1"></i>Student
                            </h5>
                            <p class="card-text text-muted small">Đăng ký môn học, tham gia bài giảng trực tuyến, làm
                                bài kiểm tra và theo dõi điểm số.</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card h-100 border-0 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title fw-bold text-secondary"><i class="bi bi-person me-1"></i>Guest</h5>
                            <p class="card-text text-muted small">Xem danh sách các khóa học công khai, thông tin giới
                                thiệu và đăng ký tài khoản mới.</p>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp" />