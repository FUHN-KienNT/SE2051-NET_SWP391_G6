
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>User Detail - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <!-- Page heading -->
            <div class="page-heading d-flex justify-content-between
                        align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4>User Detail</h4>
                    <p>View user account information.</p>
                </div>

                <div class="d-flex gap-2">
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/users">
                        <input type="hidden" name="action" value="updateForm">
                        <input type="hidden" name="id" value="${user.userId}">
                        <button type="submit" id="btnGoUpdate" class="btn btn-warning">
                            <i class="fa-solid fa-pen me-1"></i>
                            Update
                        </button>
                    </form>

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/users">
                        <input type="hidden" name="action" value="list">
                        <button type="submit" class="btn btn-outline-secondary">
                            <i class="fa-solid fa-arrow-left me-1"></i>
                            Back to User List
                        </button>
                    </form>
                </div>
            </div>

            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-id-card me-2"></i>
                        Account Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <div class="row g-4 align-items-start">

                        <!-- Avatar -->
                        <div class="col-md-3 text-center">
                            <c:choose>
                                <c:when test="${userDetail.hasAvatar}">
                                    <img src="${pageContext.request.contextPath}/admin/users?action=avatar&id=${user.userId}"
                                         alt="Avatar" class="rounded-circle border shadow-sm"
                                         style="width:160px;height:160px;object-fit:cover;">
                                </c:when>
                                <c:otherwise>
                                    <div class="rounded-circle border bg-light d-inline-flex
                                                align-items-center justify-content-center"
                                         style="width:160px;height:160px;">
                                        <i class="fa-solid fa-user fa-4x text-secondary"></i>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <div class="mt-3">
                                <c:choose>
                                    <c:when test="${userDetail.status == 'ACTIVE'}">
                                        <span class="badge text-bg-success">Active</span>
                                    </c:when>
                                    <c:when test="${userDetail.status == 'LOCKED'}">
                                        <span class="badge text-bg-danger">Deactivated</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge text-bg-secondary">Inactive</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- Info: Chia thành các ô hiển thị thông tin với phông chữ to ngang user update -->
                        <div class="col-md-9">
                            <div class="row g-3">

                                <!-- User ID -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">User ID</label>
                                    <input type="text" class="form-control bg-light fs-6"
                                           value="#${userDetail.userId}" readonly disabled>
                                </div>

                                <!-- Full Name -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Full Name</label>
                                    <input type="text" class="form-control bg-light fs-6 fw-semibold text-dark"
                                           value="<c:out value="${userDetail.fullName}"/>" readonly disabled>
                                </div>

                                <!-- Email -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Email</label>
                                    <input type="email" class="form-control bg-light fs-6"
                                           value="<c:out value="${userDetail.email}"/>" readonly disabled>
                                </div>

                                <!-- Phone Number -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Phone Number</label>
                                    <input type="text" class="form-control bg-light fs-6"
                                           value="<c:out value="${empty userDetail.phone ? '-' : userDetail.phone}"/>" readonly disabled>
                                </div>

                                <!-- Address -->
                                <div class="col-12">
                                    <label class="form-label fw-semibold">Address</label>
                                    <input type="text" class="form-control bg-light fs-6"
                                           value="<c:out value="${empty userDetail.address ? '-' : userDetail.address}"/>" readonly disabled>
                                </div>

                                <!-- Role -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Role</label>
                                    <div class="form-control bg-light fs-6 d-flex align-items-center">
                                        <span class="badge text-bg-primary fs-6 px-3 py-1">
                                            <i class="fa-solid fa-shield-halved me-1"></i><c:out value="${userDetail.roleName}"/>
                                        </span>
                                    </div>
                                </div>

                                <!-- Status -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Status</label>
                                    <div class="form-control bg-light fs-6 d-flex align-items-center">
                                        <c:choose>
                                            <c:when test="${userDetail.status == 'ACTIVE'}">
                                                <span class="badge text-bg-success fs-6 px-3 py-1">
                                                    <i class="fa-solid fa-circle-check me-1"></i>Active
                                                </span>
                                            </c:when>
                                            <c:when test="${userDetail.status == 'LOCKED'}">
                                                <span class="badge text-bg-danger fs-6 px-3 py-1">
                                                    <i class="fa-solid fa-ban me-1"></i>Deactivated (Locked)
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge text-bg-secondary fs-6 px-3 py-1">
                                                    <c:out value="${userDetail.status}"/>
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <!-- Note for User -->
                                <div class="col-12">
                                    <label class="form-label fw-semibold">Note for User</label>
                                    <textarea class="form-control bg-light fs-6" rows="3" readonly disabled><c:out value="${empty userDetail.note ? '-' : userDetail.note}"/></textarea>
                                </div>

                            </div>
                        </div>
                    </div>
                </div>
            </div>

        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
