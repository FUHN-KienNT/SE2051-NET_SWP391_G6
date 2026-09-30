<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="card border-0 shadow-sm mb-4">
    <div class="card-body p-0">
        <div class="p-3 bg-primary text-white rounded-top">
            <h5 class="mb-0 fw-bold"><i class="bi bi-shield-lock me-2"></i>Admin Panel</h5>
        </div>
        <div class="list-group list-group-flush rounded-bottom">
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="list-group-item list-group-item-action py-3 ${param.active == 'dashboard' ? 'active fw-semibold' : 'text-secondary'}">
                <i class="bi bi-house-door me-2"></i>Dashboard
            </a>
            <a href="${pageContext.request.contextPath}/admin/users" class="list-group-item list-group-item-action py-3 ${param.active == 'users' ? 'active fw-semibold' : 'text-secondary'}">
                <i class="bi bi-people me-2"></i>User List
            </a>
            <a href="${pageContext.request.contextPath}/admin/users/create" class="list-group-item list-group-item-action py-3 ${param.active == 'create_user' ? 'active fw-semibold' : 'text-secondary'}">
                <i class="bi bi-person-plus me-2"></i>Create User
            </a>
            <a href="${pageContext.request.contextPath}/admin/courses" class="list-group-item list-group-item-action py-3 ${param.active == 'courses' ? 'active fw-semibold' : 'text-secondary'}">
                <i class="bi bi-journal-bookmark me-2"></i>Course List
            </a>
            <a href="${pageContext.request.contextPath}/admin/settings" class="list-group-item list-group-item-action py-3 ${param.active == 'settings' ? 'active fw-semibold' : 'text-secondary'}">
                <i class="bi bi-gear me-2"></i>Setting List
            </a>
        </div>
    </div>
</div>
