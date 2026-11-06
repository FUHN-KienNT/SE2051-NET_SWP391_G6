<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Setting Detail - LMS</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.1/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">
</head>
<body>

<div class="admin-wrapper d-flex">
    <%-- Sidebar --%>
    <jsp:include page="/WEB-INF/views/admin/common/admin_sidebar.jsp"/>

    <div class="admin-main">
        <%-- Topbar --%>
        <jsp:include page="/WEB-INF/views/admin/common/admin_topbar.jsp"/>

        <main class="admin-content">

            <%-- Page heading --%>
            <div class="page-heading d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
                <div>
                    <h4 class="fw-bold mb-1">Setting Detail</h4>
                    <p class="text-muted mb-0">Xem thông tin chi tiết cấu hình hệ thống.</p>
                </div>

                <div class="d-flex gap-2">
                    <form method="post" action="${pageContext.request.contextPath}/admin/settings">
                        <input type="hidden" name="action" value="updateForm">
                        <input type="hidden" name="id" value="${setting.settingId}">
                        <button type="submit" class="btn btn-warning">
                            <i class="fa-solid fa-pen me-1"></i>
                            Update
                        </button>
                    </form>

                    <a href="${pageContext.request.contextPath}/admin/settings" class="btn btn-outline-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i>
                        Back to Setting List
                    </a>
                </div>
            </div>

            <div class="admin-card">
                <div class="admin-card-header">
                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-sliders me-2 text-primary"></i>
                        Setting Information
                    </h6>
                </div>

                <div class="admin-card-body">
                    <div class="row g-3">

                        <%-- Setting ID --%>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Setting ID</label>
                            <input type="text" class="form-control bg-light fs-6"
                                   value="#${setting.settingId}" readonly disabled>
                        </div>

                        <%-- Setting Type --%>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Setting Type</label>
                            <div class="form-control bg-light fs-6 d-flex align-items-center">
                                <c:choose>
                                    <c:when test="${setting.settingType == 'ROLE'}">
                                        <span class="badge bg-primary-subtle text-primary fs-6 px-3 py-1">
                                            <i class="fa-solid fa-shield-halved me-1"></i>ROLE
                                        </span>
                                    </c:when>
                                    <c:when test="${setting.settingType == 'CATEGORY'}">
                                        <span class="badge bg-info-subtle text-info-emphasis fs-6 px-3 py-1">
                                            <i class="fa-solid fa-tags me-1"></i>CATEGORY
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge text-bg-light border fs-6 px-3 py-1">
                                            <c:out value="${setting.settingType}"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <%-- Setting Name --%>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Setting Name</label>
                            <input type="text" class="form-control bg-light fs-6 fw-semibold text-dark"
                                   value="<c:out value="${setting.settingName}"/>" readonly disabled>
                        </div>

                        <%-- Display Order --%>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Display Order</label>
                            <input type="text" class="form-control bg-light fs-6 text-center"
                                   value="${setting.displayOrder}" readonly disabled>
                        </div>

                        <%-- Status --%>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Status</label>
                            <div class="form-control bg-light fs-6 d-flex align-items-center">
                                <c:choose>
                                    <c:when test="${setting.status == 'ACTIVE'}">
                                        <span class="badge text-bg-success fs-6 px-3 py-1">
                                            <i class="fa-solid fa-circle-check me-1"></i>Active
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge text-bg-secondary fs-6 px-3 py-1">
                                            <i class="fa-solid fa-ban me-1"></i>Inactive
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <%-- Description --%>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Description</label>
                            <textarea class="form-control bg-light fs-6" rows="4" readonly disabled><c:out value="${empty setting.description ? 'Không có mô tả.' : setting.description}"/></textarea>
                        </div>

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
