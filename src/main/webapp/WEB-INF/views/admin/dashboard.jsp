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
                    <p class="text-muted small mb-0">Overview of users, course enrollments, revenue, and system activity logs.</p>
                </div>
                <div class="d-flex gap-2">
                    <c:if test="${userMetrics.lockedCount > 0}">
                        <button type="button" class="btn btn-danger btn-sm shadow-sm" data-bs-toggle="modal" data-bs-target="#lockedUsersModal">
                            <i class="fa-solid fa-lock-open me-1"></i>
                            Unlock Accounts (${userMetrics.lockedCount})
                        </button>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary btn-sm" title="Refresh">
                        <i class="fa-solid fa-rotate-right me-1"></i>
                        Refresh
                    </a>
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

                <!-- 1.4 Locked Accounts (Cần hỗ trợ Unlock) -->
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="metric-card d-flex flex-column justify-content-between">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <span class="text-muted small fw-semibold text-uppercase">Locked Accounts</span>
                                <h3 class="fw-bold ${userMetrics.lockedCount > 0 ? 'text-danger' : 'text-secondary'} mt-1 mb-0">${userMetrics.lockedCount}</h3>
                            </div>
                            <div class="metric-icon ${userMetrics.lockedCount > 0 ? 'bg-danger-subtle text-danger' : 'bg-light text-secondary'}">
                                <i class="fa-solid fa-lock"></i>
                            </div>
                        </div>
                        <div class="pt-2 border-top mt-2 d-flex justify-content-between align-items-center">
                            <span class="small text-danger fw-semibold">
                                <i class="fa-solid fa-triangle-exclamation me-1"></i>Cần hỗ trợ Unlock
                            </span>
                            <c:if test="${userMetrics.lockedCount > 0}">
                                <button type="button" class="btn btn-outline-danger btn-sm py-0 px-2" style="font-size: 11px;" data-bs-toggle="modal" data-bs-target="#lockedUsersModal">
                                    Unlock now
                                </button>
                            </c:if>
                        </div>
                    </div>
                </div>

            </div>

            <!-- ========================================== -->
            <!-- 2. BẢNG KHÓA HỌC ĐƯỢC ĐĂNG KÝ NHIỀU NHẤT   -->
            <!-- ========================================== -->
            <div class="admin-card mb-4">
                <div class="admin-card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-arrow-trend-up text-primary me-2"></i>Most Enrolled Courses (Khóa học được đăng ký nhiều nhất)
                    </h6>

                    <!-- Bộ chọn sắp xếp Tăng dần / Giảm dần -->
                    <div class="btn-group btn-group-sm" role="group" aria-label="Sort Order">
                        <a href="${pageContext.request.contextPath}/admin/dashboard?sort=desc"
                           class="btn ${sortOrder == 'desc' ? 'btn-primary' : 'btn-outline-secondary'}">
                            <i class="fa-solid fa-arrow-down-wide-short me-1"></i>Giảm dần (Nhiều nhất)
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/dashboard?sort=asc"
                           class="btn ${sortOrder == 'asc' ? 'btn-primary' : 'btn-outline-secondary'}">
                            <i class="fa-solid fa-arrow-up-short-wide me-1"></i>Tăng dần (Ít nhất)
                        </a>
                    </div>
                </div>

                <div class="admin-card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-custom align-middle mb-0" id="tableMostEnrolled">
                            <thead>
                                <tr>
                                    <th style="width: 60px;">ID</th>
                                    <th>Course Title</th>
                                    <th>Category</th>
                                    <th>Instructor</th>
                                    <th style="width: 140px;">Status</th>
                                    <th class="text-center" style="width: 180px;">
                                        Registrations
                                        <c:choose>
                                            <c:when test="${sortOrder == 'asc'}"><i class="fa-solid fa-arrow-up text-primary ms-1 small"></i></c:when>
                                            <c:otherwise><i class="fa-solid fa-arrow-down text-primary ms-1 small"></i></c:otherwise>
                                        </c:choose>
                                    </th>
                                    <th class="text-center" style="width: 100px;">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty mostEnrolledCourses}">
                                        <tr>
                                            <td colspan="7" class="text-center text-muted py-4">
                                                <i class="fa-solid fa-folder-open me-2"></i>Chưa có dữ liệu khóa học.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${mostEnrolledCourses}" var="c">
                                            <tr>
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

                    <%-- Pagination container for Table 1 (5 rows/page) --%>
                    <div id="paginationMostEnrolled"></div>
                </div>
            </div>

            <!-- ========================================== -->
            <!-- 3. BẢNG TỔNG SỐ TIỀN TỪ ĐĂNG KÝ KHÓA HỌC   -->
            <!-- ========================================== -->
            <div class="admin-card mb-4">
                <div class="admin-card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-sack-dollar text-success me-2"></i>Course Registration Revenue (Tổng doanh thu từ đăng ký khóa học)
                    </h6>
                    <div class="text-end">
                        <span class="badge bg-success-subtle text-success border fs-6 px-3 py-1">
                            Tổng doanh thu: <strong>${formattedTotalRevenue}</strong>
                        </span>
                    </div>
                </div>

                <div class="admin-card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-custom align-middle mb-0" id="tableRevenue">
                            <thead>
                                <tr>
                                    <th style="width: 60px;">ID</th>
                                    <th>Khóa học</th>
                                    <th>Danh mục</th>
                                    <th class="text-end" style="width: 150px;">Đơn giá học phí</th>
                                    <th class="text-center" style="width: 130px;">Lượt đăng ký</th>
                                    <th class="text-end" style="width: 170px;">Tổng tiền thu được</th>
                                    <th style="width: 160px;">Tỷ lệ đóng góp</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty revenueItems}">
                                        <tr>
                                            <td colspan="7" class="text-center text-muted py-4">
                                                <i class="fa-solid fa-receipt me-2"></i>Chưa có giao dịch đăng ký khóa học.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${revenueItems}" var="r">
                                            <tr>
                                                <td>#${r.courseId}</td>
                                                <td>
                                                    <span class="fw-semibold text-dark"><c:out value="${r.title}"/></span>
                                                </td>
                                                <td>
                                                    <span class="badge text-bg-light border"><c:out value="${r.categoryName}"/></span>
                                                </td>
                                                <td class="text-end text-muted">
                                                    <fmt:formatNumber value="${r.unitPrice}" pattern="#,##0"/> ₫
                                                </td>
                                                <td class="text-center">
                                                    <span class="badge bg-light text-dark border px-2 py-1">${r.registrationCount}</span>
                                                </td>
                                                <td class="text-end fw-bold text-success">
                                                    <fmt:formatNumber value="${r.totalRevenue}" pattern="#,##0"/> ₫
                                                </td>
                                                <td>
                                                    <div class="d-flex align-items-center gap-2">
                                                        <div class="progress flex-grow-1" style="height: 6px;">
                                                             <div class="progress-bar bg-success" role="progressbar"
                                                                  style="width: ${r.revenueSharePercent}%;"
                                                                  aria-valuenow="${r.revenueSharePercent}" aria-valuemin="0" aria-valuemax="100">
                                                             </div>
                                                        </div>
                                                        <span class="small text-muted" style="min-width: 40px;">${r.revenueSharePercent}%</span>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                            <tfoot class="table-light border-top">
                                <tr>
                                    <th colspan="4" class="text-end">TỔNG CỘNG TOÀN HỆ THỐNG:</th>
                                    <th class="text-center text-primary fw-bold">${totalRegistrations} lượt</th>
                                    <th class="text-end text-success fw-bold fs-6">${formattedTotalRevenue}</th>
                                    <th>100.0%</th>
                                </tr>
                            </tfoot>
                        </table>
                    </div>

                    <%-- Pagination container for Table 2 (5 rows/page) --%>
                    <div id="paginationRevenue"></div>
                </div>
            </div>

            <!-- ========================================== -->
            <!-- 4. BẢNG NHẬT KÝ HOẠT ĐỘNG (AUDIT LOGS)    -->
            <!-- ========================================== -->
            <div class="admin-card">
                <div class="admin-card-header d-flex justify-content-between align-items-center">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-clock-rotate-left text-info me-2"></i>System Activity Logs (Nhật ký hoạt động quản trị)
                    </h6>
                    <span class="badge bg-secondary-subtle text-secondary border">Nhật ký hoạt động gần nhất</span>
                </div>

                <div class="admin-card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-custom align-middle mb-0" id="tableActivityLogs">
                            <thead>
                                <tr>
                                    <th style="width: 170px;">Thời gian</th>
                                    <th style="width: 160px;">Người thực hiện</th>
                                    <th style="width: 170px;">Hành động</th>
                                    <th>Chi tiết hoạt động</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty activityLogs}">
                                        <tr>
                                            <td colspan="4" class="text-center text-muted py-4">
                                                <i class="fa-solid fa-list-check me-2"></i>Chưa có nhật ký hoạt động nào.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${activityLogs}" var="log">
                                            <tr>
                                                <td class="text-muted small">
                                                    <i class="fa-regular fa-clock me-1"></i><c:out value="${log.formattedCreatedAt}"/>
                                                </td>
                                                <td>
                                                    <div class="d-flex align-items-center gap-2">
                                                        <div class="admin-avatar" style="width:28px; height:28px; font-size:12px;">
                                                            <i class="fa-solid fa-user-shield text-primary"></i>
                                                        </div>
                                                        <span class="fw-semibold"><c:out value="${log.adminName}"/></span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${log.actionType == 'DEACTIVATE_USER' or log.actionType == 'LOCK_USER'}">
                                                            <span class="badge text-bg-danger"><i class="fa-solid fa-user-slash me-1"></i>Deactivate User</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'ACTIVATE_USER' or log.actionType == 'UNLOCK_USER'}">
                                                            <span class="badge text-bg-success"><i class="fa-solid fa-lock-open me-1"></i>Unlock User</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'PUBLISH_COURSE'}">
                                                            <span class="badge text-bg-success"><i class="fa-solid fa-book-bookmark me-1"></i>Publish Course</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'DRAFT_COURSE'}">
                                                            <span class="badge text-bg-warning text-dark"><i class="fa-solid fa-file-pen me-1"></i>Draft Course</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'REJECT_COURSE'}">
                                                            <span class="badge text-bg-danger"><i class="fa-solid fa-ban me-1"></i>Reject Course</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'DEACTIVATE_COURSE'}">
                                                            <span class="badge text-bg-secondary"><i class="fa-solid fa-ban me-1"></i>Deactivate Course</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'UPDATE_SETTING'}">
                                                            <span class="badge text-bg-info"><i class="fa-solid fa-gear me-1"></i>Update Setting</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'CREATE_USER'}">
                                                            <span class="badge text-bg-primary"><i class="fa-solid fa-user-plus me-1"></i>Create User</span>
                                                        </c:when>
                                                        <c:when test="${log.actionType == 'UPDATE_PROFILE'}">
                                                            <span class="badge text-bg-primary"><i class="fa-solid fa-id-card me-1"></i>Update Profile</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge text-bg-secondary"><c:out value="${log.actionType}"/></span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <span class="text-dark"><c:out value="${log.description}"/></span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <%-- Pagination container for Table 3 (5 rows/page) --%>
                    <div id="paginationActivityLogs"></div>
                </div>
            </div>

        </main>
    </div>
</div>

<!-- ========================================== -->
<!-- MODAL: DANH SÁCH TÀI KHOẢN BỊ KHÓA (UNLOCK) -->
<!-- ========================================== -->
<div class="modal fade" id="lockedUsersModal" tabindex="-1" aria-labelledby="lockedUsersModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-danger text-white">
                <h5 class="modal-title fw-bold" id="lockedUsersModalLabel">
                    <i class="fa-solid fa-lock me-2"></i>Locked Accounts (Tài khoản cần hỗ trợ Unlock)
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body p-0">
                <c:choose>
                    <c:when test="${empty lockedUsers}">
                        <div class="text-center text-muted py-4">
                            <i class="fa-solid fa-circle-check text-success fa-2x mb-2 d-block"></i>
                            Hiện không có tài khoản nào bị khóa.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>Full Name</th>
                                        <th>Email</th>
                                        <th>Role</th>
                                        <th>Status</th>
                                        <th class="text-center">Hành động</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${lockedUsers}" var="lu">
                                        <tr>
                                            <td>#${lu.userId}</td>
                                            <td class="fw-semibold"><c:out value="${lu.fullName}"/></td>
                                            <td><c:out value="${lu.email}"/></td>
                                            <td><span class="badge text-bg-light border">${lu.roleName}</span></td>
                                            <td><span class="badge text-bg-danger">Locked</span></td>
                                            <td class="text-center">
                                                <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" class="m-0"
                                                      onsubmit="return confirm('Bạn có chắc chắn muốn mở khóa (Unlock) tài khoản ${lu.email}?');">
                                                    <input type="hidden" name="action" value="unlock">
                                                    <input type="hidden" name="userId" value="${lu.userId}">
                                                    <button type="submit" class="btn btn-sm btn-success">
                                                        <i class="fa-solid fa-lock-open me-1"></i>Unlock
                                                    </button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="modal-footer bg-light">
                <a href="${pageContext.request.contextPath}/admin/users?action=search&status=LOCKED" class="btn btn-outline-secondary btn-sm me-auto">
                    <i class="fa-solid fa-users-gear me-1"></i>Go to User Management
                </a>
                <button type="button" class="btn btn-secondary btn-sm" data-bs-dismiss="modal">Đóng</button>
            </div>
        </div>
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

    /**
     * Khởi tạo phân trang 5 dòng/trang cho bảng dữ liệu trên Admin Dashboard.
     * Căn giữa bằng Bootstrap Pagination (.justify-content-center).
     */
    function initDashboardPagination(tableId, paginationId, rowsPerPage) {
        const table = document.getElementById(tableId);
        const paginationContainer = document.getElementById(paginationId);
        if (!table || !paginationContainer) return;

        const tbody = table.querySelector("tbody");
        if (!tbody) return;

        // Lấy tất cả các dòng dữ liệu hợp lệ (bỏ qua dòng thông báo trống colspan)
        const rows = Array.from(tbody.querySelectorAll("tr")).filter(row => !row.querySelector("td[colspan]"));
        const totalRows = rows.length;
        const totalPages = Math.ceil(totalRows / rowsPerPage);

        // Nếu <= 1 trang thì không cần hiện phân trang
        if (totalPages <= 1) {
            paginationContainer.innerHTML = "";
            rows.forEach(r => r.style.display = "");
            return;
        }

        let currentPage = 1;

        function renderPage(page) {
            if (page < 1) page = 1;
            if (page > totalPages) page = totalPages;
            currentPage = page;

            const startIndex = (page - 1) * rowsPerPage;
            const endIndex = startIndex + rowsPerPage;

            rows.forEach((row, index) => {
                if (index >= startIndex && index < endIndex) {
                    row.style.display = "";
                } else {
                    row.style.display = "none";
                }
            });

            // Tạo HTML điều hướng phân trang căn giữa
            let html = '<nav aria-label="Page navigation" class="mt-3">';
            html += '<ul class="pagination justify-content-center mb-0">';

            // Nút Prev
            html += '<li class="page-item ' + (currentPage === 1 ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage - 1) + '">Prev</a>';
            html += '</li>';

            // Các nút số trang 1, 2, ...
            for (let i = 1; i <= totalPages; i++) {
                html += '<li class="page-item ' + (currentPage === i ? 'active' : '') + '">';
                html += '<a class="page-link" href="#" data-page="' + i + '">' + i + '</a>';
                html += '</li>';
            }

            // Nút Next
            html += '<li class="page-item ' + (currentPage === totalPages ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage + 1) + '">Next</a>';
            html += '</li>';

            html += '</ul></nav>';
            paginationContainer.innerHTML = html;

            // Gán sự kiện click cho các nút
            const links = paginationContainer.querySelectorAll("a.page-link");
            links.forEach(link => {
                link.addEventListener("click", function(e) {
                    e.preventDefault();
                    const targetPage = parseInt(this.getAttribute("data-page"));
                    if (!isNaN(targetPage) && targetPage >= 1 && targetPage <= totalPages && targetPage !== currentPage) {
                        renderPage(targetPage);
                    }
                });
            });
        }

        renderPage(1);
    }

    // Tự động phân trang 5 dòng/trang cho cả 3 bảng khi tải trang
    document.addEventListener("DOMContentLoaded", function() {
        initDashboardPagination("tableMostEnrolled", "paginationMostEnrolled", 5);
        initDashboardPagination("tableRevenue", "paginationRevenue", 5);
        initDashboardPagination("tableActivityLogs", "paginationActivityLogs", 5);
    });
</script>
</body>
</html>