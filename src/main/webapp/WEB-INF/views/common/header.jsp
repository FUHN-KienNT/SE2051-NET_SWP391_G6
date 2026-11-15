<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>${not empty param.title ? param.title : 'LMS - Hệ Thống Quản Lý Học Tập'}</title>

        <!-- Google Fonts: Inter -->
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
              rel="stylesheet">

        <!-- Bootstrap 5.3.3 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
              integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
              crossorigin="anonymous">

        <!-- Bootstrap Icons -->
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <!-- Custom CSS -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        <c:if test="${not empty param.customCss}">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/${param.customCss}">
        </c:if>
    </head>

    <body class="d-flex flex-column min-vh-100">

        <!-- Header / Navigation Bar -->
        <header class="sticky-top bg-white border-bottom shadow-sm">
            <nav class="navbar navbar-expand-xl navbar-light py-2">
                <div class="container">
                    <!-- Brand / Logo -->
                    <c:choose>
                        <c:when
                            test="${sessionScope.user.role == 'EXPERT' or sessionScope.user.roleId == 3 or sessionScope.account.role == 'Expert' or sessionScope.account.role == 'EXPERT'}">
                            <a class="navbar-brand d-flex align-items-center gap-2 fw-bold text-primary"
                               href="${pageContext.request.contextPath}/expert/dashboard">
                            </c:when>
                            <c:when
                                test="${sessionScope.user.role == 'STUDENT' or sessionScope.user.roleId == 4 or sessionScope.account.role == 'Student' or sessionScope.account.role == 'STUDENT' or param.activeNav == 'home'}">
                                <a class="navbar-brand d-flex align-items-center gap-2 fw-bold text-primary"
                                   href="${pageContext.request.contextPath}/student/home">
                                </c:when>
                                <c:otherwise>
                                    <a class="navbar-brand d-flex align-items-center gap-2 fw-bold text-primary"
                                       href="${pageContext.request.contextPath}/home">
                                    </c:otherwise>
                                </c:choose>
                                <i class="bi bi-mortarboard-fill fs-3"></i>
                                <span class="fs-4">LMS<span class="text-dark">.edu</span></span>
                            </a>

                            <!-- Mobile Toggle Button -->
                            <button class="navbar-toggler border-0 shadow-none" type="button" data-bs-toggle="collapse"
                                    data-bs-target="#navbarMain" aria-controls="navbarMain" aria-expanded="false"
                                    aria-label="Toggle navigation">
                                <span class="navbar-toggler-icon"></span>
                            </button>

                            <!-- Nav Links & Actions -->
                            <div class="collapse navbar-collapse" id="navbarMain">
                                <c:set var="isCoursesNav" value="${param.activeNav == 'courses'}" />
                                <c:set var="isMyCoursesNav" value="${param.activeNav == 'my-courses'}" />
                                <c:set var="isExpert" value="${sessionScope.user.role == 'EXPERT' or sessionScope.user.roleId == 3 or sessionScope.account.role == 'Expert' or sessionScope.account.role == 'EXPERT'}" />
                                <c:set var="isManager" value="${sessionScope.user.role == 'MANAGER' or sessionScope.user.roleId == 2 or sessionScope.account.role == 'Manager' or sessionScope.account.role == 'MANAGER'}" />
                                <c:set var="isHomeActive" value="${param.activeNav == 'home' or param.activeNav == 'public-home' or param.activeNav == 'dashboard'}" />
                                <!-- Main Nav Links -->
                                <ul class="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3">
                                    <li class="nav-item">
                                        <c:choose>
                                            <c:when test="${isManager or param.activeNav == 'dashboard'}">
                                                <a class="nav-link px-3 ${param.activeNav == 'dashboard' ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/manager/dashboard">
                                                    <i class="bi bi-speedometer2 me-1"></i>Dashboard
                                                </a>
                                            </c:when>
                                            <c:when
                                                test="${sessionScope.user.role == 'EXPERT' or sessionScope.user.roleId == 3 or sessionScope.account.role == 'Expert' or sessionScope.account.role == 'EXPERT'}">
                                                <a class="nav-link px-3 ${isHomeActive ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/expert/dashboard">
                                                    <i class="bi bi-house-door-fill me-1"></i>Trang chủ
                                                </a>
                                            </c:when>
                                            <c:when
                                                test="${sessionScope.user.role == 'STUDENT' or sessionScope.user.roleId == 4 or sessionScope.account.role == 'Student' or sessionScope.account.role == 'STUDENT' or param.activeNav == 'home'}">
                                                <a class="nav-link px-3 ${isHomeActive ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/student/home">
                                                    <i class="bi bi-house-door-fill me-1"></i>Trang chủ
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <a class="nav-link px-3 ${isHomeActive ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/home">
                                                    <i class="bi bi-house-door-fill me-1"></i>Trang chủ
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </li>
                                    <c:choose>
                                        <c:when test="${isExpert}">
                                            <li class="nav-item">
                                                <a class="nav-link px-3 ${param.activeNav == 'lesson-management' ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/expert/lessons">
                                                    <i class="bi bi-collection-play me-1"></i>Quản lý bài học
                                                </a>
                                            </li>
                                        </c:when>
                                        <c:otherwise>
                                            <li class="nav-item">
                                                <a class="nav-link px-3 ${isCoursesNav ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/student/home#recommended-courses">
                                                    <i class="bi bi-compass me-1"></i>Khám phá khóa học
                                                </a>
                                            </li>
                                            <li class="nav-item">
                                                <a class="nav-link px-3 ${isMyCoursesNav ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                                   href="${pageContext.request.contextPath}/student/home#learning-courses">
                                                    <i class="bi bi-journal-bookmark me-1"></i>Khóa học của tôi
                                                </a>
                                            </li>
                                        </c:otherwise>
                                    </c:choose>
                                    <li class="nav-item">
                                        <a class="nav-link px-3 ${param.activeNav == 'registration-history' ? 'active fw-semibold text-primary' : 'fw-medium text-secondary'}"
                                           href="${pageContext.request.contextPath}/student/registration-history">
                                            <i class="bi bi-receipt me-1 "></i>Lịch sử đăng ký
                                        </a>
                                    </li>
                                </ul>

                                <!-- Search Form -->
                                <form class="d-flex me-lg-3 mb-2 mb-lg-0" role="search"
                                      action="${pageContext.request.contextPath}/courses" method="get">
                                    <div class="input-group">
                                        <input class="form-control form-control-sm bg-light border-end-0 rounded-start-pill ps-3" type="search"
                                               name="keyword" placeholder="Tìm kiếm khóa học của bạn..." aria-label="Search" style="font-size: 0.85rem; width: 210px;">
                                        <button class="btn btn-sm btn-light border border-start-0 text-muted rounded-end-pill pe-3" type="submit">
                                            <i class="bi bi-search"></i>
                                        </button>
                                    </div>
                                </form>

<!--                                 Notification Bell 
                                <div class="position-relative me-lg-2 mb-2 mb-lg-0">
                                    <a href="#" class="btn btn-sm btn-light border rounded-circle d-flex align-items-center justify-content-center"
                                       style="width: 36px; height: 36px;" title="Thông báo">
                                        <i class="bi bi-bell fs-6 text-secondary"></i>
                                    </a>
                                    <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger"
                                          style="font-size: 0.6rem; padding: 3px 5px;">
                                        3
                                    </span>
                                </div>-->

                                <!-- Auth / User Profile Actions -->
                                <div class="d-flex align-items-center gap-2">
                                    <c:choose>
                                        <%-- When user is logged in OR on student home with studentName --%>
                                        <c:when test="${not empty sessionScope.user or not empty sessionScope.account or not empty studentName}">
                                            <div class="dropdown">
                                                <button
                                                    class="btn btn-light d-flex align-items-center gap-2 dropdown-toggle rounded-pill px-3 py-1 border"
                                                    type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                                    <c:set var="hasHeaderAvatar"
                                                           value="${not empty sessionScope.user and sessionScope.user.hasAvatar}" />
                                                    <div class="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center fw-bold overflow-hidden"
                                                         style="width: 28px; height: 28px; font-size: 13px;">
                                                        <c:choose>
                                                            <c:when test="${hasHeaderAvatar}">
                                                                <img id="headerAvatarImage"
                                                                     src="${pageContext.request.contextPath}/profile?action=avatar&amp;v=${sessionScope.headerAvatarCacheKey}"
                                                                     alt="Ảnh đại diện" class="w-100 h-100 object-fit-cover">
                                                            </c:when>
                                                            <c:otherwise>
                                                                <img id="headerAvatarImage" alt="Ảnh đại diện"
                                                                     class="w-100 h-100 object-fit-cover d-none">
                                                            </c:otherwise>
                                                        </c:choose>
                                                        <span id="headerAvatarFallback" class="${hasHeaderAvatar ? 'd-none' : ''}">
                                                        <c:choose>
                                                            <c:when test="${not empty sessionScope.user.fullName}">
                                                                <c:out value="${sessionScope.user.fullName.substring(0, 1).toUpperCase()}" />
                                                            </c:when>
                                                            <c:when test="${not empty studentName}">
                                                                <c:out value="${studentName.substring(0, 1).toUpperCase()}" />
                                                            </c:when>
                                                            <c:otherwise>S</c:otherwise>
                                                        </c:choose>
                                                        </span>
                                                    </div>
                                                    <span class="small fw-semibold text-dark">
                                                        <c:choose>
                                                            <c:when test="${not empty sessionScope.user.fullName}">
                                                                <c:out value="${sessionScope.user.fullName}" />
                                                            </c:when>
                                                            <c:when test="${not empty studentName}">
                                                                <c:out value="${studentName}" />
                                                            </c:when>
                                                            <c:when test="${not empty sessionScope.account.email}">
                                                                <c:out value="${sessionScope.account.email}" />
                                                            </c:when>
                                                            <c:otherwise>Tris Student</c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </button>
                                                <ul class="dropdown-menu dropdown-menu-end shadow-sm">
                                                    <li>
                                                        <h6 class="dropdown-header">Xin chào,
                                                            <c:out
                                                                value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : (not empty studentName ? studentName : 'Tris Student')}" />
                                                            !
                                                        </h6>
                                                    </li>
                                                    <li>
                                                        <a class="dropdown-item d-flex align-items-center gap-2"
                                                           href="${pageContext.request.contextPath}/profile">
                                                            <i class="bi bi-person"></i>Trang cá nhân
                                                        </a>
                                                    </li>
                                                    <c:if test="${not empty sessionScope.user}">
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2"
                                                               href="${pageContext.request.contextPath}/change-password">
                                                                <i class="bi bi-key"></i>Đổi mật khẩu
                                                            </a>
                                                        </li>
                                                    </c:if>
                                                    <%-- Admin --%>
                                                    <c:if
                                                        test="${sessionScope.user.role == 'ADMIN' or sessionScope.user.roleId == 1 or sessionScope.account.role == 'Admin' or sessionScope.account.role == 'ADMIN'}">
                                                        <li>
                                                            <hr class="dropdown-divider">
                                                        </li>
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2 text-primary fw-medium"
                                                               href="${pageContext.request.contextPath}/admin/dashboard">
                                                                <i class="bi bi-speedometer2"></i>Trang Quản trị
                                                            </a>
                                                        </li>
                                                    </c:if>

                                                    <%-- Manager --%>
                                                    <c:if
                                                        test="${sessionScope.user.role == 'MANAGER' or sessionScope.user.roleId == 2 or sessionScope.account.role == 'Manager' or sessionScope.account.role == 'MANAGER'}">
                                                        <li>
                                                            <hr class="dropdown-divider">
                                                        </li>
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2 text-primary fw-medium"
                                                               href="${pageContext.request.contextPath}/manager/dashboard">
                                                                <i class="bi bi-briefcase"></i>Manager Dashboard
                                                            </a>
                                                        </li>
                                                    </c:if>

                                                    <%--Expert --%>
                                                    <c:if
                                                        test="${sessionScope.user.role == 'EXPERT' or sessionScope.user.roleId == 3 or sessionScope.account.role == 'Expert' or sessionScope.account.role == 'EXPERT'}">
                                                        <li>
                                                            <hr class="dropdown-divider">
                                                        </li>
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2 text-primary fw-medium"
                                                               href="${pageContext.request.contextPath}/expert/dashboard">
                                                                <i class="bi bi-house-door"></i>Trang chủ
                                                            </a>
                                                        </li>
                                                    </c:if>

                                                    <%-- Student --%>
                                                    <c:if
                                                        test="${sessionScope.user.role == 'STUDENT' or sessionScope.user.roleId == 4 or sessionScope.account.role == 'Student' or sessionScope.account.role == 'STUDENT'}">
                                                        <li>
                                                            <hr class="dropdown-divider">
                                                        </li>
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2"
                                                               href="${pageContext.request.contextPath}/my-courses">
                                                                <i
                                                                    class="bi bi-journal-bookmark"></i>Khóa
                                                                học của tôi
                                                            </a>
                                                        </li>
                                                        <li>
                                                            <a class="dropdown-item d-flex align-items-center gap-2"
                                                               href="${pageContext.request.contextPath}/student-course">
                                                                <i class="bi bi-mortarboard"></i>Course
                                                                Learning
                                                            </a>
                                                        </li>
                                                        <a class="dropdown-item d-flex align-items-center gap-2"
                                                           href="${pageContext.request.contextPath}/student/registration-history">
                                                            <i class="bi bi-receipt"></i>
                                                            Lịch sử đăng ký
                                                        </a>
                                                    </c:if>


                                                    <li>
                                                        <hr class="dropdown-divider">
                                                    </li>
                                                    <li>
                                                        <a class="dropdown-item d-flex align-items-center gap-2 text-danger"
                                                           href="${pageContext.request.contextPath}/logout">
                                                            <i class="bi bi-box-arrow-right"></i>Đăng
                                                            xuất
                                                        </a>
                                                    </li>
                                                </ul>
                                            </div>
                                        </c:when>

                                        <%-- When guest / not logged in --%>
                                        <c:otherwise>
                                            <a href="${pageContext.request.contextPath}/login"
                                               class="btn btn-outline-primary btn-sm px-3 fw-medium">
                                                <i class="bi bi-box-arrow-in-right me-1"></i>Đăng nhập
                                            </a>
                                            <a href="${pageContext.request.contextPath}/register"
                                               class="btn btn-success btn-sm px-3 fw-medium">
                                                <i class="bi bi-person-plus me-1 "></i>Đăng ký
                                            </a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                            </div>
                            </nav>
                            </header>

                            <c:if test="${not empty sessionScope.googlePasswordDeliveryNotice}">
                                <div class="container mt-3">
                                    <div class="alert alert-warning small mb-0" role="status">
                                        <c:out value="${sessionScope.googlePasswordDeliveryNotice}" />
                                    </div>
                                </div>
                                <c:remove var="googlePasswordDeliveryNotice" scope="session" />
                            </c:if>
