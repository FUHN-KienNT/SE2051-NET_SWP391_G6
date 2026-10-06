<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Public Course List - LMS" />
    <jsp:param name="customCss" value="assets/css/student-home.css" />
</jsp:include>

<main class="container my-4 my-md-5 flex-grow-1">
    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-2 mb-4">
        <div>
            <h2 class="h4 fw-bold mb-1">Public Course List</h2>
            <p class="text-muted small mb-0">Danh sách khóa học công khai dành cho khách</p>
        </div>
    </div>

    <form class="row g-2 align-items-end mb-4" method="get"
        action="${pageContext.request.contextPath}/courses">
        <div class="col-12 col-md-6 col-lg-5">
            <label for="keyword" class="form-label small mb-1">Từ khóa</label>
            <input id="keyword" class="form-control" type="text" name="keyword"
                placeholder="Tìm theo tên hoặc danh mục..."
                value="<c:out value='${keyword}'/>">
        </div>
        <div class="col-12 col-md-4 col-lg-3">
            <label for="category" class="form-label small mb-1">Danh mục</label>
            <select id="category" class="form-select" name="category">
                <option value="all" ${empty category or category == 'all' ? 'selected' : ''}>All</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat}" ${category == cat ? 'selected' : ''}>
                        <c:out value="${cat}" />
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-12 col-md-2 col-lg-2">
            <button type="submit" class="btn btn-primary w-100">
                <i class="bi bi-search me-1"></i>Tìm kiếm
            </button>
        </div>
    </form>

    <div class="table-responsive bg-white border rounded shadow-sm">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th scope="col">#</th>
                    <th scope="col">Thumbnail</th>
                    <th scope="col">Title</th>
                    <th scope="col">Category</th>
                    <th scope="col">Lessons</th>
                    <th scope="col">Students</th>
                    <th scope="col">Status</th>
                    <th scope="col">Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty courses}">
                        <tr>
                            <td colspan="8" class="text-center text-muted py-4">
                                Không tìm thấy khóa học nào.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
<c:forEach var="course" items="${courses}" varStatus="st">
                            <tr>
                                <td>${st.count}</td>
                                <td>
                                    <img src="${pageContext.request.contextPath}/${course.thumbnail}"
                                        alt="<c:out value='${course.title}'/>"
                                        class="rounded"
                                        style="width: 72px; height: 48px; object-fit: cover;"
                                        onerror="this.onerror=null; this.src='https://placehold.co/144x96/1e293b/64748b?text=LMS';">
                                </td>
                                <td class="fw-semibold">
                                    <c:out value="${course.title}" />
                                </td>
                                <td>
                                    <c:out value="${course.categoryName}" />
                                </td>
                                <td>${course.lessonCount}</td>
                                <td>${course.studentCount}</td>
                                <td>
                                    <span class="badge text-bg-success">
                                        <c:out value="${course.status}" />
                                    </span>
                                </td>
                                <td>
                                    <%-- Hưng: link Public Course Detail --%>
                                    <a href="${pageContext.request.contextPath}/courses/detail?id=${course.courseId}"
                                       class="btn btn-sm btn-outline-primary">Chi tiết</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
