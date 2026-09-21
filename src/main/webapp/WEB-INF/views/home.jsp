<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="vi">
<head><meta charset="UTF-8"><title>LMS</title></head>
<body>
<main>
    <h1>LMS - Learning Management System</h1>
    <p>Codebase MVC nền tảng đang sẵn sàng để tích hợp database.</p>
    <nav>
        <a href="${pageContext.request.contextPath}/auth/login">Đăng nhập</a> |
        <a href="${pageContext.request.contextPath}/auth/register">Đăng ký</a>
    </nav>
    <h2>Vai trò hệ thống</h2>
    <ul>
        <li>Admin: setting/master data, accounts, courses</li>
        <li>Manager: registration progresses</li>
        <li>Expert: course lessons, questions, quizzes</li>
        <li>Student: registrations, lesson-based learning, quiz taking</li>
        <li>Guest: view public courses, account registration</li>
    </ul>
</main>
</body>
</html>
