<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Người dùng - LMS Admin" />
</jsp:include>

<main class="container my-5 flex-grow-1">
    <div class="row g-4">
        <!-- Sidebar -->
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/admin_sidebar.jsp">
                <jsp:param name="active" value="users" />
            </jsp:include>
        </div>

        <!-- Main Content -->
        <div class="col-lg-9">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h2 class="fw-bold text-primary mb-0">Danh sách Người dùng</h2>
                <a href="${pageContext.request.contextPath}/admin/users/create" class="btn btn-primary shadow-sm">
                    <i class="bi bi-plus-lg me-1"></i>Thêm người dùng
                </a>
            </div>

            <!-- Filters & Search -->
            <div class="card border-0 shadow-sm mb-4">
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/admin/users" method="get" class="row g-3">
                        <div class="col-md-5">
                            <input type="text" class="form-control" name="keyword" placeholder="Tìm kiếm tên, email..." value="${param.keyword}">
                        </div>
                        <div class="col-md-4">
                            <select class="form-select" name="role">
                                <option value="">Tất cả vai trò</option>
                                <option value="ADMIN">Admin</option>
                                <option value="INSTRUCTOR">Giảng viên</option>
                                <option value="STUDENT">Học viên</option>
                            </select>
                        </div>
                        <div class="col-md-3 d-grid">
                            <button type="submit" class="btn btn-outline-primary"><i class="bi bi-search me-1"></i>Lọc</button>
                        </div>
                    </form>
                </div>
            </div>

            <!-- User List Table -->
            <div class="card border-0 shadow-sm">
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col" class="ps-4 py-3">Mã ND</th>
                                    <th scope="col" class="py-3">Họ và tên</th>
                                    <th scope="col" class="py-3">Email</th>
                                    <th scope="col" class="py-3">Vai trò</th>
                                    <th scope="col" class="py-3">Trạng thái</th>
                                    <th scope="col" class="text-center pe-4 py-3">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <!-- Mock Data -->
                                <tr>
                                    <td class="ps-4 fw-semibold text-secondary">#U001</td>
                                    <td>
                                        <div class="fw-bold text-dark">Nguyễn Văn A</div>
                                    </td>
                                    <td>nguyenvana@gmail.com</td>
                                    <td><span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill px-3 py-2">Admin</span></td>
                                    <td><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-2">Active</span></td>
                                    <td class="text-center pe-4">
                                        <a href="${pageContext.request.contextPath}/admin/users/detail?id=1" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ps-4 fw-semibold text-secondary">#U002</td>
                                    <td>
                                        <div class="fw-bold text-dark">Lê Thị B</div>
                                    </td>
                                    <td>lethib@gmail.com</td>
                                    <td><span class="badge bg-info-subtle text-info border border-info-subtle rounded-pill px-3 py-2">Giảng viên</span></td>
                                    <td><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-2">Active</span></td>
                                    <td class="text-center pe-4">
                                        <a href="${pageContext.request.contextPath}/admin/users/detail?id=2" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ps-4 fw-semibold text-secondary">#U003</td>
                                    <td>
                                        <div class="fw-bold text-dark">Trần C</div>
                                    </td>
                                    <td>tranc@gmail.com</td>
                                    <td><span class="badge bg-secondary-subtle text-secondary border border-secondary-subtle rounded-pill px-3 py-2">Học viên</span></td>
                                    <td><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill px-3 py-2">Inactive</span></td>
                                    <td class="text-center pe-4">
                                        <a href="${pageContext.request.contextPath}/admin/users/detail?id=3" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
