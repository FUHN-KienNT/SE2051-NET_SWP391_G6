<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Khóa học - LMS Admin" />
</jsp:include>

<main class="container my-5 flex-grow-1">
    <div class="row g-4">
        <!-- Sidebar -->
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/admin_sidebar.jsp">
                <jsp:param name="active" value="courses" />
            </jsp:include>
        </div>

        <!-- Main Content -->
        <div class="col-lg-9">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h2 class="fw-bold text-primary mb-0">Danh sách Khóa học</h2>
                <a href="${pageContext.request.contextPath}/admin/courses/create" class="btn btn-primary shadow-sm">
                    <i class="bi bi-plus-lg me-1"></i>Thêm khóa học
                </a>
            </div>

            <!-- Filters & Search -->
            <div class="card border-0 shadow-sm mb-4">
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/admin/courses" method="get" class="row g-3">
                        <div class="col-md-4">
                            <input type="text" class="form-control" name="keyword" placeholder="Tìm kiếm tên khóa học..." value="${param.keyword}">
                        </div>
                        <div class="col-md-3">
                            <select class="form-select" name="categoryId">
                                <option value="">Tất cả danh mục</option>
                                <option value="1" ${param.categoryId == '1' ? 'selected' : ''}>Công nghệ thông tin</option>
                                <option value="2" ${param.categoryId == '2' ? 'selected' : ''}>Kinh doanh</option>
                                <option value="3" ${param.categoryId == '3' ? 'selected' : ''}>Ngoại ngữ</option>
                            </select>
                        </div>
                        <div class="col-md-3">
                            <select class="form-select" name="status">
                                <option value="">Tất cả trạng thái</option>
                                <option value="ACTIVE" ${param.status == 'ACTIVE' ? 'selected' : ''}>Đang hoạt động</option>
                                <option value="PENDING" ${param.status == 'PENDING' ? 'selected' : ''}>Chờ duyệt</option>
                                <option value="INACTIVE" ${param.status == 'INACTIVE' ? 'selected' : ''}>Đã đóng</option>
                            </select>
                        </div>
                        <div class="col-md-2 d-grid">
                            <button type="submit" class="btn btn-outline-primary"><i class="bi bi-search me-1"></i>Lọc</button>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Course List Table -->
            <div class="card border-0 shadow-sm">
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col" class="ps-4 py-3">Mã KH</th>
                                    <th scope="col" class="py-3" style="min-width: 250px;">Tên Khóa học</th>
                                    <th scope="col" class="py-3">Danh mục</th>
                                    <th scope="col" class="py-3">Giảng viên</th>
                                    <th scope="col" class="py-3">Trạng thái</th>
                                    <th scope="col" class="text-center pe-4 py-3">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty courseList}">
                                        <!-- Mockup Data -->
                                        <tr>
                                            <td class="ps-4 fw-semibold text-secondary">#C101</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-3">
                                                    <div class="bg-primary bg-opacity-10 rounded d-flex align-items-center justify-content-center text-primary" style="width: 48px; height: 48px;">
                                                        <i class="bi bi-code-slash fs-4"></i>
                                                    </div>
                                                    <div>
                                                        <div class="fw-bold text-dark">Java Spring Boot Thực Chiến</div>
                                                        <div class="text-muted small">40 bài học &bull; 12 giờ</div>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>Công nghệ thông tin</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="rounded-circle bg-secondary text-white d-flex justify-content-center align-items-center" style="width: 24px; height: 24px; font-size: 10px;">L</div>
                                                    <span class="small fw-medium">Lê Văn C</span>
                                                </div>
                                            </td>
                                            <td><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-2">Active</span></td>
                                            <td class="text-center pe-4">
                                                <a href="${pageContext.request.contextPath}/admin/courses/detail?id=101" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ps-4 fw-semibold text-secondary">#C102</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-3">
                                                    <div class="bg-warning bg-opacity-10 rounded d-flex align-items-center justify-content-center text-warning" style="width: 48px; height: 48px;">
                                                        <i class="bi bi-graph-up-arrow fs-4"></i>
                                                    </div>
                                                    <div>
                                                        <div class="fw-bold text-dark">Digital Marketing 101</div>
                                                        <div class="text-muted small">25 bài học &bull; 8 giờ</div>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>Kinh doanh</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="rounded-circle bg-secondary text-white d-flex justify-content-center align-items-center" style="width: 24px; height: 24px; font-size: 10px;">T</div>
                                                    <span class="small fw-medium">Trần Thị B</span>
                                                </div>
                                            </td>
                                            <td><span class="badge bg-warning text-dark rounded-pill px-3 py-2">Pending</span></td>
                                            <td class="text-center pe-4">
                                                <a href="${pageContext.request.contextPath}/admin/courses/detail?id=102" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ps-4 fw-semibold text-secondary">#C103</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-3">
                                                    <div class="bg-info bg-opacity-10 rounded d-flex align-items-center justify-content-center text-info" style="width: 48px; height: 48px;">
                                                        <i class="bi bi-translate fs-4"></i>
                                                    </div>
                                                    <div>
                                                        <div class="fw-bold text-dark">IELTS 7.0 Masterclass</div>
                                                        <div class="text-muted small">60 bài học &bull; 24 giờ</div>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>Ngoại ngữ</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="rounded-circle bg-secondary text-white d-flex justify-content-center align-items-center" style="width: 24px; height: 24px; font-size: 10px;">P</div>
                                                    <span class="small fw-medium">Phạm Văn D</span>
                                                </div>
                                            </td>
                                            <td><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill px-3 py-2">Inactive</span></td>
                                            <td class="text-center pe-4">
                                                <a href="${pageContext.request.contextPath}/admin/courses/detail?id=103" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="course" items="${courseList}">
                                            <tr>
                                                <td class="ps-4 fw-semibold text-secondary">#C${course.id}</td>
                                                <td>
                                                    <div class="d-flex align-items-center gap-3">
                                                        <div class="bg-primary bg-opacity-10 rounded d-flex align-items-center justify-content-center text-primary" style="width: 48px; height: 48px;">
                                                            <i class="bi bi-journal-bookmark fs-4"></i>
                                                        </div>
                                                        <div>
                                                            <div class="fw-bold text-dark">${course.title}</div>
                                                            <div class="text-muted small">${course.lessonCount} bài học &bull; ${course.durationHours} giờ</div>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td>${course.categoryName}</td>
                                                <td>
                                                    <div class="d-flex align-items-center gap-2">
                                                        <div class="rounded-circle bg-secondary text-white d-flex justify-content-center align-items-center" style="width: 24px; height: 24px; font-size: 10px;">
                                                            ${not empty course.instructorName ? course.instructorName.substring(0, 1).toUpperCase() : 'U'}
                                                        </div>
                                                        <span class="small fw-medium">${course.instructorName}</span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${course.status == 'ACTIVE'}"><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-2">Active</span></c:when>
                                                        <c:when test="${course.status == 'PENDING'}"><span class="badge bg-warning text-dark rounded-pill px-3 py-2">Pending</span></c:when>
                                                        <c:otherwise><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill px-3 py-2">Inactive</span></c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="text-center pe-4">
                                                    <a href="${pageContext.request.contextPath}/admin/courses/detail?id=${course.id}" class="btn btn-sm btn-outline-info" title="Xem chi tiết">
                                                        <i class="bi bi-eye"></i>
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                    
                    <!-- Pagination -->
                    <div class="d-flex justify-content-between align-items-center p-3 border-top bg-light rounded-bottom">
                        <div class="text-muted small">Hiển thị 1 đến 3 của 15 khóa học</div>
                        <nav aria-label="Page navigation">
                            <ul class="pagination mb-0">
                                <li class="page-item disabled">
                                    <a class="page-link" href="#" tabindex="-1" aria-disabled="true">Trước</a>
                                </li>
                                <li class="page-item active"><a class="page-link" href="#">1</a></li>
                                <li class="page-item"><a class="page-link" href="#">2</a></li>
                                <li class="page-item">
                                    <a class="page-link" href="#">Sau</a>
                                </li>
                            </ul>
                        </nav>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
