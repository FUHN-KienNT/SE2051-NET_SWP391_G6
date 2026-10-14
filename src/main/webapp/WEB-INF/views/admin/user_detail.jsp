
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

                        <!-- Info -->
                        <div class="col-md-9">
                            <table class="table table-borderless mb-0">
                                <tbody>
                                <tr>
                                    <th class="text-muted" style="width:180px;">Full Name</th>
                                    <td class="fw-semibold"><c:out value="${userDetail.fullName}"/></td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Email</th>
                                    <td><c:out value="${userDetail.email}"/></td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Phone Number</th>
                                    <td><c:out value="${empty userDetail.phone ? '-' : userDetail.phone}"/></td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Address</th>
                                    <td><c:out value="${empty userDetail.address ? '-' : userDetail.address}"/></td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Role</th>
                                    <td>
                                        <span class="badge text-bg-light border">
                                            <c:out value="${userDetail.roleName}"/>
                                        </span>
                                    </td>
                                </tr>
                                <tr>
                                    <th class="text-muted">Note for User</th>
                                    <td style="white-space:pre-line;"><c:out value="${empty userDetail.note ? '-' : userDetail.note}"/></td>
                                </tr>
                                </tbody>
                            </table>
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
