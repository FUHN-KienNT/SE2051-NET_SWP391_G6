<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html><html lang="vi"><head><meta charset="UTF-8"><title>Đăng nhập</title></head>
<body><main><h1>Đăng nhập</h1><form method="post" action="${pageContext.request.contextPath}/auth/login">
    <label>Email <input type="email" name="email" required></label><br>
    <label>Mật khẩu <input type="password" name="password" required></label><br>
    <button type="submit">Đăng nhập</button>
</form><a href="${pageContext.request.contextPath}/auth/register">Đăng ký</a> |
<a href="${pageContext.request.contextPath}/auth/forgot-password">Quên mật khẩu</a></main></body></html>
