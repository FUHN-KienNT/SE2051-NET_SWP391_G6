<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="reqURI" value="${requestScope['jakarta.servlet.forward.request_uri'] != null ? requestScope['jakarta.servlet.forward.request_uri'] : (requestScope['javax.servlet.forward.request_uri'] != null ? requestScope['javax.servlet.forward.request_uri'] : pageContext.request.requestURI)}" />
<c:set var="servletPath" value="${requestScope['jakarta.servlet.forward.servlet_path'] != null ? requestScope['jakarta.servlet.forward.servlet_path'] : pageContext.request.servletPath}" />
<c:set var="fullPath" value="${reqURI} ${servletPath}" />

<aside class="admin-sidebar d-flex flex-column justify-content-between">
    <div class="sidebar-top">
        <div class="sidebar-brand mb-4 border-0 pb-0">
            <div class="brand-icon">
                <i class="fa-solid fa-graduation-cap"></i>
            </div>
            <div>
                <h5 class="mb-0 fs-5 text-dark fw-bold">LMS<span class="text-primary">.edu</span></h5>
                <small class="text-muted" style="font-size: 12px;">Administration</small>
            </div>
        </div>

        <div class="sidebar-menu d-flex flex-column">
            <a href="${pageContext.request.contextPath}/admin/dashboard" 
               class="sidebar-link ${fn:contains(fullPath, 'dashboard') ? 'active' : ''}">
                <i class="fa-solid fa-chart-line"></i>
                <span>Dashboard</span>
            </a>

            <a href="${pageContext.request.contextPath}/admin/settings" 
               class="sidebar-link ${fn:contains(fullPath, 'setting') ? 'active' : ''}">
                <i class="fa-solid fa-gear"></i>
                <span>System Settings</span>
            </a>

            <form method="post" action="${pageContext.request.contextPath}/admin/users" 
                  class="sidebar-form m-0">
                <input type="hidden" name="action" value="list">
                <button type="submit"
                        class="sidebar-link w-100 text-start border-0 ${fn:contains(fullPath, 'user') ? 'active' : ''}">
                    <i class="fa-solid fa-users"></i>
                    <span>User Management</span>
                </button>
            </form>

            <a href="${pageContext.request.contextPath}/admin/courses" class="sidebar-link ${fn:contains(fullPath, 'course') ? 'active' : ''}">
                <i class="fa-solid fa-book-open"></i>
                <span>Course Management</span>
            </a>

            <a href="${pageContext.request.contextPath}/admin/profile" class="sidebar-link ${fn:contains(fullPath, 'profile') ? 'active' : ''}">
                <i class="fa-solid fa-id-card"></i>
                <span>Account Info</span>
            </a>
        </div>
    </div>

    <div class="sidebar-bottom">
        <hr class="text-secondary opacity-25 my-3">
        <a href="${pageContext.request.contextPath}/logout" class="sidebar-link logout-active">
            <i class="fa-solid fa-right-from-bracket"></i>
            <span>Logout</span>
        </a>
    </div>
</aside>

<script>
    // Đảm bảo highlight active màu xanh cho System Settings khi truy cập theo URL
    (function() {
        const path = window.location.pathname.toLowerCase();
        if (path.includes('/admin/settings') || path.includes('setting')) {
            document.querySelectorAll('.admin-sidebar .sidebar-menu .sidebar-link').forEach(function(el) {
                if (el.getAttribute('href') && el.getAttribute('href').includes('/admin/settings')) {
                    el.classList.add('active');
                } else if (!el.classList.contains('logout-active')) {
                    el.classList.remove('active');
                }
            });
        }
    })();
</script>
