<%@ page contentType="text/html; charset=UTF-8" %>

<aside class="admin-sidebar">
    <div class="sidebar-brand">
        <div class="brand-icon">
            <i class="fa-solid fa-graduation-cap"></i>
        </div>
        <div>
            <h5>LMS</h5>
            <small>Administration</small>
        </div>
    </div>

    <div class="sidebar-section">MAIN MENU</div>

    <a href="${pageContext.request.contextPath}/admin/dashboard"
       class="sidebar-link">
        <i class="fa-solid fa-chart-line"></i>
        <span>Dashboard</span>
    </a>

    <div class="sidebar-section">MANAGEMENT</div>

    <a href="${pageContext.request.contextPath}/admin/settings"
       class="sidebar-link">
        <i class="fa-solid fa-gear"></i>
        <span>System Settings</span>
    </a>

<!--    <a href="${pageContext.request.contextPath}/admin/users"
       class="sidebar-link">
        <i class="fa-solid fa-users"></i>
        <span>User Management</span>
    </a>-->
    <form method="post"
          action="${pageContext.request.contextPath}/admin/users"
          class="sidebar-form">
        <input type="hidden" name="action" value="list">

        <button type="submit" class="sidebar-link">
            <i class="fa-solid fa-users"></i>
            User Management
        </button>
    </form>

    <a href="${pageContext.request.contextPath}/admin/courses"
       class="sidebar-link">
        <i class="fa-solid fa-book-open"></i>
        <span>Course Management</span>
    </a>

    <div class="sidebar-section">ACCOUNT</div>

    <a href="${pageContext.request.contextPath}/logout"
       class="sidebar-link">
        <i class="fa-solid fa-right-from-bracket"></i>
        <span>Logout</span>
    </a>
</aside>