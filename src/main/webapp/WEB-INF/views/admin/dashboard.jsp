<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <style>
        .metric-card {
            background-color: #fff;
            border: 1px solid #e9ecef;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 2px 8px rgba(0,0,0,.03);
            transition: transform .2s ease, box-shadow .2s ease;
            height: 100%;
        }
        .metric-card:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 14px rgba(0,0,0,.07);
        }
        .metric-icon {
            width: 50px;
            height: 50px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 22px;
            flex-shrink: 0;
        }
        .role-pill {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            font-size: 11px;
            padding: 2px 8px;
            border-radius: 12px;
            background-color: #f1f5f9;
            color: #475569;
            margin: 2px 2px 0 0;
        }
        .table-custom th {
            background-color: #f8fafc;
            font-weight: 600;
            font-size: 13px;
        }
        .table-custom td {
            font-size: 13px;
            vertical-align: middle;
        }
    </style>
</head>
<body>

<div class="admin-wrapper d-flex">
    <%-- Sidebar --%>
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">
        <%-- Topbar --%>
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <%-- Page Heading --%>
            <div class="page-heading d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h4 class="fw-bold mb-1">System Admin Dashboard</h4>
                    <p class="text-muted small mb-0">Overview of users, course enrollments, and total revenue.</p>
                </div>
            </div>

            <%-- Alert Messages --%>
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i>
                    <c:out value="${successMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="fa-solid fa-circle-exclamation me-2"></i>
                    <c:out value="${errorMessage}"/>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <!-- ========================================== -->
            <!-- 1. THANH CHỈ SỐ (METRICS CARDS)            -->
            <!-- ========================================== -->
            <div class="row g-3 mb-4">

                <!-- 1.1 Total Users (Phân loại Student, Expert, Manager, Admin) -->
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="metric-card d-flex flex-column justify-content-between">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <span class="text-muted small fw-semibold text-uppercase">Total Users</span>
                                <h3 class="fw-bold text-dark mt-1 mb-0">${userMetrics.totalUsers}</h3>
                            </div>
                            <div class="metric-icon bg-primary-subtle text-primary">
                                <i class="fa-solid fa-users"></i>
                            </div>
                        </div>
                        <div class="pt-2 border-top mt-2">
                            <span class="role-pill" title="Students"><i class="fa-solid fa-user-graduate text-success"></i> Student: <strong>${userMetrics.studentCount}</strong></span>
                            <span class="role-pill" title="Experts"><i class="fa-solid fa-chalkboard-user text-info"></i> Expert: <strong>${userMetrics.expertCount}</strong></span>
                            <span class="role-pill" title="Managers"><i class="fa-solid fa-user-tie text-warning"></i> Manager: <strong>${userMetrics.managerCount}</strong></span>
                            <span class="role-pill" title="Admins"><i class="fa-solid fa-user-shield text-danger"></i> Admin: <strong>${userMetrics.adminCount}</strong></span>
                        </div>
                    </div>
                </div>

                <!-- 1.2 Total Course -->
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="metric-card d-flex flex-column justify-content-between">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <span class="text-muted small fw-semibold text-uppercase">Total Courses</span>
                                <h3 class="fw-bold text-dark mt-1 mb-0">${courseMetrics.totalCourses}</h3>
                            </div>
                            <div class="metric-icon bg-info-subtle text-info">
                                <i class="fa-solid fa-book-open"></i>
                            </div>
                        </div>
                        <div class="pt-2 border-top mt-2 small text-muted d-flex justify-content-between">
                            <span><i class="fa-solid fa-layer-group me-1 text-primary"></i>All system courses</span>
                            <span class="badge bg-secondary-subtle text-secondary">${courseMetrics.draftCourses} drafts</span>
                        </div>
                    </div>
                </div>

                <!-- 1.3 Active Courses (PUBLISHED) -->
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="metric-card d-flex flex-column justify-content-between">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <span class="text-muted small fw-semibold text-uppercase">Active Courses</span>
                                <h3 class="fw-bold text-success mt-1 mb-0">${courseMetrics.activeCourses}</h3>
                            </div>
                            <div class="metric-icon bg-success-subtle text-success">
                                <i class="fa-solid fa-circle-check"></i>
                            </div>
                        </div>
                        <div class="pt-2 border-top mt-2 small text-muted d-flex justify-content-between align-items-center">
                            <span><i class="fa-solid fa-globe text-success me-1"></i>Status: PUBLISHED</span>
                            <span class="badge bg-success-subtle text-success">Published</span>
                        </div>
                    </div>
                </div>

                <!-- 1.4 Total Course Revenue (Tổng doanh thu từ khóa học) -->
                <div class="col-12 col-sm-6 col-xl-3" id="cardTotalRevenue">
                    <div class="metric-card d-flex flex-column justify-content-between">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <span class="text-muted small fw-semibold text-uppercase">Total Revenue</span>
                                <h3 class="fw-bold text-success mt-1 mb-0">${not empty formattedTotalRevenue ? formattedTotalRevenue : '0 ₫'}</h3>
                            </div>
                            <div class="metric-icon bg-warning-subtle text-warning">
                                <i class="fa-solid fa-sack-dollar"></i>
                            </div>
                        </div>
                        <div class="pt-2 border-top mt-2 small text-muted d-flex justify-content-between align-items-center">
                            <span><i class="fa-solid fa-coins text-warning me-1"></i>Từ học phí khóa học</span>
                            <span class="badge bg-success-subtle text-success">${totalRegistrations} registrations</span>
                        </div>
                    </div>
                </div>

            </div>

            <!-- ========================================== -->
            <!-- 2. BẢNG KHÓA HỌC NỔI BẬT (TOP 3 ĐĂNG KÝ NHIỀU NHẤT) -->
            <!-- ========================================== -->
            <div class="admin-card mb-4" id="tableMostEnrolled">
                <div class="admin-card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h6 class="fw-bold mb-0">
                            <i class="fa-solid fa-fire text-danger me-2"></i>Top 3 Most Enrolled Courses (Khóa học nổi bật được đăng ký nhiều nhất)
                        </h6>
                    </div>
                    <div>
                        <a href="${pageContext.request.contextPath}/admin/courses" class="btn btn-outline-primary btn-sm">
                            <i class="fa-solid fa-arrow-up-right-from-square me-1"></i>Quản lý tất cả khóa học
                        </a>
                    </div>
                </div>

                <div class="admin-card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-custom align-middle mb-0">
                            <thead>
                                <tr>
                                    <th style="width: 90px;" class="text-center">Xếp hạng</th>
                                    <th style="width: 70px;">ID</th>
                                    <th>Course Title</th>
                                    <th>Category</th>
                                    <th>Instructor</th>
                                    <th style="width: 140px;">Status</th>
                                    <th class="text-center" style="width: 180px;">Registrations</th>
                                    <th class="text-center" style="width: 100px;">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty mostEnrolledCourses}">
                                        <tr>
                                            <td colspan="8" class="text-center text-muted py-4">
                                                <i class="fa-solid fa-folder-open me-2"></i>Chưa có dữ liệu khóa học.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${mostEnrolledCourses}" var="c" varStatus="loop" begin="0" end="2">
                                            <tr>
                                                <td class="text-center">
                                                    <c:choose>
                                                        <c:when test="${loop.index == 0}">
                                                            <span class="badge bg-warning text-dark px-2 py-1 shadow-sm fw-bold">
                                                                <i class="fa-solid fa-crown me-1 text-danger"></i>#1 Top
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${loop.index == 1}">
                                                            <span class="badge bg-secondary-subtle text-secondary border px-2 py-1 fw-bold">
                                                                <i class="fa-solid fa-medal me-1 text-primary"></i>#2
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${loop.index == 2}">
                                                            <span class="badge bg-light text-dark border px-2 py-1 fw-bold">
                                                                <i class="fa-solid fa-award me-1 text-warning"></i>#3
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge bg-light text-muted border">#${loop.index + 1}</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>#${c.courseId}</td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/admin/courses?action=detail&id=${c.courseId}"
                                                       class="fw-semibold text-decoration-none text-dark hover-primary">
                                                        <c:out value="${c.title}"/>
                                                    </a>
                                                </td>
                                                <td>
                                                    <span class="badge text-bg-light border">
                                                        <c:out value="${c.categoryName}"/>
                                                    </span>
                                                </td>
                                                <td><c:out value="${c.instructorName}"/></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${c.status == 'PUBLISHED'}">
                                                            <span class="badge text-bg-success">Published</span>
                                                        </c:when>
                                                        <c:when test="${c.status == 'DRAFT'}">
                                                            <span class="badge text-bg-warning">Draft</span>
                                                        </c:when>
                                                        <c:when test="${c.status == 'ARCHIVED'}">
                                                            <span class="badge text-bg-secondary">Archived</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge text-bg-danger">Inactive</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="text-center">
                                                    <span class="badge bg-primary-subtle text-primary border px-3 py-1 fs-6 fw-bold">
                                                        <i class="fa-solid fa-user-check me-1"></i>${c.registrationCount}
                                                    </span>
                                                </td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/admin/courses?action=detail&id=${c.courseId}"
                                                       class="btn btn-sm btn-outline-primary" title="View Course Details">
                                                        <i class="fa-solid fa-eye"></i>
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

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
</script>
</body>
</html>