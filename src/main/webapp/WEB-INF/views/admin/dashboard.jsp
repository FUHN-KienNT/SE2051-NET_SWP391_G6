<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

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
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">
            <div class="page-heading">
                <h4>Admin Dashboard</h4>
                <p>Learning Management System overview.</p>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-md-6 col-xl-4">
                    <div class="admin-card p-3">
                        <div class="d-flex justify-content-between">
                            <div>
                                <p class="text-muted small mb-2">
                                    Total Users
                                </p>
                                <h3 class="fw-bold">${totalUsers}</h3>
                            </div>
                            <div class="admin-avatar bg-primary-subtle text-primary rounded-circle d-flex align-items-center justify-content-center"
                                 style="width: 48px; height: 48px; font-size: 1.5rem;">
                                <i class="bi bi-people-fill"></i>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-xl-4">
                    <div class="admin-card p-3">
                        <div class="d-flex justify-content-between">
                            <div>
                                <p class="text-muted small mb-2">
                                    Total Courses
                                </p>
                                <h3 class="fw-bold">${totalCourses}</h3>
                            </div>
                            <div class="admin-avatar bg-success-subtle text-success rounded-circle d-flex align-items-center justify-content-center"
                                 style="width: 48px; height: 48px; font-size: 1.5rem;">
                                <i class="bi bi-journal-bookmark-fill"></i>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">Quick Access</h6>
                </div>

                <div class="admin-card-body">
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/admin/users"
                           class="btn btn-outline-primary">
                            <i class="bi bi-people-fill me-1"></i>
                            Manage Users
                        </a>

                        <a href="${pageContext.request.contextPath}/admin/courses"
                           class="btn btn-outline-success">
                            <i class="bi bi-journal-text me-1"></i>
                            View Courses
                        </a>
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