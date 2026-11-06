<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header class="admin-topbar">
    <!-- Left: Mobile toggle & Title -->
    <div class="d-flex align-items-center gap-2">
        <button class="btn btn-light border d-lg-none"
                type="button"
                id="sidebarToggle">
            <i class="fa-solid fa-bars"></i>
        </button>

        <span class="text-muted d-none d-md-inline fw-semibold" style="font-size: 13px;">
            <i class="fa-solid fa-graduation-cap text-primary me-1"></i>LMS Admin
        </span>
    </div>

    <!-- Center: Feature Search Bar -->
    <div class="admin-topbar-search mx-2 mx-md-4">
        <i class="fa-solid fa-magnifying-glass search-icon"></i>
        <input type="text"
               id="adminFeatureSearch"
               class="form-control"
               placeholder="Tìm kiếm chức năng admin... (VD: Dashboard, User, Course, Setting)"
               autocomplete="off"
               aria-label="Search admin features">
        <span class="search-kbd d-none d-sm-inline">
            <kbd class="bg-white text-secondary border px-1 py-0 shadow-sm" style="font-size: 10px;">Ctrl+K</kbd>
        </span>

        <!-- Dropdown kết quả tìm kiếm chức năng -->
        <div id="adminFeatureResults" class="feature-dropdown-menu">
            <div class="p-2 border-bottom bg-light text-muted small fw-semibold d-flex justify-content-between align-items-center">
                <span><i class="fa-solid fa-compass me-1"></i>Điều hướng chức năng</span>
                <span class="badge bg-secondary-subtle text-secondary" id="featureMatchCount">0 kết quả</span>
            </div>
            <div id="adminFeatureList">
                <!-- Render từ JavaScript -->
            </div>
        </div>
    </div>

    <!-- Right: Admin Avatar & Account Information Trigger -->
    <div class="d-flex align-items-center gap-2">
        <div class="dropdown">
            <a href="${pageContext.request.contextPath}/admin/profile"
               class="d-flex align-items-center gap-2 text-decoration-none text-dark hover-profile"
               id="adminProfileMenu"
               data-bs-toggle="dropdown"
               aria-expanded="false"
               title="Nhấn để xem Account Information của bạn">

                <!-- Avatar: hiển thị ảnh đại diện hoặc icon shield -->
                <c:choose>
                    <c:when test="${sessionScope.user.hasAvatar}">
                        <img src="${pageContext.request.contextPath}/admin/profile?action=avatar&amp;t=${sessionScope.user.userId}"
                             alt="Admin Avatar"
                             class="rounded-circle border shadow-sm"
                             style="width: 38px; height: 38px; object-fit: cover;">
                    </c:when>
                    <c:otherwise>
                        <div class="admin-avatar shadow-sm">
                            <i class="fa-solid fa-user-shield text-primary"></i>
                        </div>
                    </c:otherwise>
                </c:choose>

                <div class="d-none d-sm-block text-start">
                    <div class="fw-semibold text-truncate" style="max-width: 140px; font-size: 13px; line-height: 1.2;">
                        <c:choose>
                            <c:when test="${not empty sessionScope.user.fullName}">
                                <c:out value="${sessionScope.user.fullName}" />
                            </c:when>
                            <c:when test="${not empty sessionScope.account.email}">
                                <c:out value="${sessionScope.account.email}" />
                            </c:when>
                            <c:otherwise>Administrator</c:otherwise>
                        </c:choose>
                    </div>
                    <small class="text-muted text-capitalize d-block" style="font-size: 11px;">
                        <c:out value="${not empty sessionScope.user.role ? sessionScope.user.role.toLowerCase() : 'Admin'}" />
                    </small>
                </div>

                <i class="fa-solid fa-chevron-down text-muted small ms-1 d-none d-sm-inline" style="font-size: 10px;"></i>
            </a>

            <!-- Dropdown Menu -->
            <ul class="dropdown-menu dropdown-menu-end shadow-lg border rounded-3 p-2 mt-2" style="min-width: 250px; z-index: 1070;">
                <li class="px-3 py-2 border-bottom mb-2 bg-light rounded-2">
                    <div class="fw-bold text-dark text-truncate">
                        <c:choose>
                            <c:when test="${not empty sessionScope.user.fullName}">
                                <c:out value="${sessionScope.user.fullName}" />
                            </c:when>
                            <c:otherwise>Administrator</c:otherwise>
                        </c:choose>
                    </div>
                    <div class="small text-muted text-truncate">
                        <c:out value="${sessionScope.user.email}" />
                    </div>
                    <span class="badge bg-primary-subtle text-primary border mt-1" style="font-size: 10px;">
                        <i class="fa-solid fa-shield-halved me-1"></i>System Administrator
                    </span>
                </li>

                <li>
                    <a class="dropdown-item py-2 rounded-2 d-flex align-items-center gap-2 fw-semibold text-primary"
                       href="${pageContext.request.contextPath}/admin/profile">
                        <i class="fa-solid fa-id-card fa-fw"></i>
                        <span>Account Information</span>
                    </a>
                </li>
                <li>
                    <a class="dropdown-item py-2 rounded-2 d-flex align-items-center gap-2 text-dark"
                       href="${pageContext.request.contextPath}/admin/dashboard">
                        <i class="fa-solid fa-chart-line fa-fw text-muted"></i>
                        <span>Admin Dashboard</span>
                    </a>
                </li>
                <li>
                    <a class="dropdown-item py-2 rounded-2 d-flex align-items-center gap-2 text-dark"
                       href="${pageContext.request.contextPath}/admin/settings">
                        <i class="fa-solid fa-gear fa-fw text-muted"></i>
                        <span>System Settings</span>
                    </a>
                </li>
                <li><hr class="dropdown-divider my-2"></li>
                <li>
                    <a class="dropdown-item py-2 rounded-2 d-flex align-items-center gap-2 text-danger fw-semibold"
                       href="${pageContext.request.contextPath}/logout">
                        <i class="fa-solid fa-right-from-bracket fa-fw"></i>
                        <span>Logout</span>
                    </a>
                </li>
            </ul>
        </div>
    </div>
</header>

<script>
    (function () {
        // Danh sách chức năng trong phần Admin
        const adminFeatures = [
            {
                title: "Admin Dashboard",
                category: "Tổng quan",
                description: "Chỉ số hệ thống, KPI tổng quan, thống kê",
                icon: "fa-solid fa-chart-line text-primary",
                url: "${pageContext.request.contextPath}/admin/dashboard",
                keywords: "dashboard tong quan thong ke kpi chi so bieu do"
            },
            {
                title: "User Management (Quản lý người dùng)",
                category: "Người dùng",
                description: "Danh sách tài khoản, phân quyền, trạng thái",
                icon: "fa-solid fa-users text-info",
                url: "${pageContext.request.contextPath}/admin/users?action=list",
                keywords: "user nguoi dung tai khoan account thanh vien student expert manager admin"
            },
            {
                title: "Add New User (Tạo người dùng mới)",
                category: "Người dùng",
                description: "Tạo tài khoản mới và cấp quyền trong hệ thống",
                icon: "fa-solid fa-user-plus text-success",
                url: "${pageContext.request.contextPath}/admin/users?action=createForm",
                keywords: "create user add user tao moi them nguoi dung tai khoan moi"
            },
            {
                title: "Course Management (Quản lý khóa học)",
                category: "Khóa học",
                description: "Danh sách khóa học, duyệt Publish, Draft",
                icon: "fa-solid fa-book-open text-warning",
                url: "${pageContext.request.contextPath}/admin/courses",
                keywords: "course khoa hoc bai giang publish draft duyet khoa hoc"
            },
            {
                title: "Create New Course (Tạo khóa học mới)",
                category: "Khóa học",
                description: "Tạo khóa học mới và gửi cho Giảng viên (Expert) chỉnh sửa",
                icon: "fa-solid fa-square-plus text-success",
                url: "${pageContext.request.contextPath}/admin/courses?action=createForm",
                keywords: "create course add course new course tao khoa hoc moi them khoa hoc"
            },
            {
                title: "System Settings (Cài đặt hệ thống)",
                category: "Hệ thống",
                description: "Cấu hình vai trò (Role), danh mục (Category), trạng thái",
                icon: "fa-solid fa-gear text-secondary",
                url: "${pageContext.request.contextPath}/admin/settings",
                keywords: "setting cai dat he thong cau hinh role category danh muc"
            },
            {
                title: "Top 3 Most Enrolled Courses (Khóa học nổi bật)",
                category: "Báo cáo / Thống kê",
                description: "Top 3 khóa học nhiều học viên đăng ký nhất",
                icon: "fa-solid fa-fire text-danger",
                url: "${pageContext.request.contextPath}/admin/dashboard#tableMostEnrolled",
                keywords: "most enrolled dang ky nhieu nhat hot courses top 3 noi bat"
            },
            {
                title: "Total Revenue (Tổng doanh thu khóa học)",
                category: "Báo cáo / Thống kê",
                description: "Thẻ chỉ số tổng doanh thu từ các lượt đăng ký khóa học",
                icon: "fa-solid fa-sack-dollar text-warning",
                url: "${pageContext.request.contextPath}/admin/dashboard#cardTotalRevenue",
                keywords: "revenue doanh thu hoc phi tien dong gop registration total metrics"
            },
            {
                title: "Account Information (Hồ sơ Admin)",
                category: "Cá nhân",
                description: "Xem và cập nhật ảnh, số điện thoại, địa chỉ, họ tên",
                icon: "fa-solid fa-id-card text-primary",
                url: "${pageContext.request.contextPath}/admin/profile",
                keywords: "account information ho so ca nhan admin profile avatar thong tin ca nhan"
            },
            {
                title: "Logout (Đăng xuất)",
                category: "Hệ thống",
                description: "Đăng xuất tài khoản quản trị khỏi hệ thống",
                icon: "fa-solid fa-right-from-bracket text-danger",
                url: "${pageContext.request.contextPath}/logout",
                keywords: "logout dang xuat thoat exit"
            }
        ];

        const searchInput = document.getElementById("adminFeatureSearch");
        const resultsBox = document.getElementById("adminFeatureResults");
        const resultsList = document.getElementById("adminFeatureList");
        const matchCount = document.getElementById("featureMatchCount");

        if (!searchInput || !resultsBox || !resultsList) return;

        let selectedIndex = -1;

        // Chuẩn hóa loại bỏ dấu tiếng Việt để tìm kiếm không dấu
        function normalizeStr(str) {
            return (str || "")
                .toLowerCase()
                .normalize("NFD")
                .replace(/[\u0300-\u036f]/g, "")
                .replace(/đ/g, "d")
                .trim();
        }

        function renderResults(filtered) {
            resultsList.innerHTML = "";
            selectedIndex = -1;

            if (filtered.length === 0) {
                matchCount.textContent = "0 kết quả";
                resultsList.innerHTML = `
                    <div class="p-3 text-center text-muted small">
                        <i class="fa-solid fa-circle-question me-1"></i>Không tìm thấy chức năng phù hợp.
                    </div>
                `;
                resultsBox.style.display = "block";
                return;
            }

            matchCount.textContent = filtered.length + " kết quả";

            filtered.forEach((f, idx) => {
                const a = document.createElement("a");
                a.href = f.url;
                a.className = "feature-item-link";
                a.dataset.index = idx;
                a.innerHTML = `
                    <div class="feature-item-icon">
                        <i class="${f.icon}"></i>
                    </div>
                    <div class="flex-grow-1 text-truncate">
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="fw-semibold small">${f.title}</span>
                            <span class="badge bg-light text-secondary border" style="font-size: 10px;">${f.category}</span>
                        </div>
                        <div class="text-muted text-truncate" style="font-size: 11px;">${f.description}</div>
                    </div>
                `;
                resultsList.appendChild(a);
            });

            resultsBox.style.display = "block";
        }

        searchInput.addEventListener("input", function () {
            const raw = this.value;
            const query = normalizeStr(raw);

            if (!query) {
                resultsBox.style.display = "none";
                return;
            }

            const filtered = adminFeatures.filter(f => {
                const t = normalizeStr(f.title);
                const d = normalizeStr(f.description);
                const c = normalizeStr(f.category);
                const k = normalizeStr(f.keywords);
                return t.includes(query) || d.includes(query) || c.includes(query) || k.includes(query);
            });

            renderResults(filtered);
        });

        // Bắt phím điều hướng Up, Down, Enter, Escape
        searchInput.addEventListener("keydown", function (e) {
            const items = resultsList.querySelectorAll(".feature-item-link");
            if (!items || items.length === 0 || resultsBox.style.display === "none") return;

            if (e.key === "ArrowDown") {
                e.preventDefault();
                selectedIndex = (selectedIndex + 1) % items.length;
                updateSelection(items);
            } else if (e.key === "ArrowUp") {
                e.preventDefault();
                selectedIndex = (selectedIndex - 1 + items.length) % items.length;
                updateSelection(items);
            } else if (e.key === "Enter") {
                e.preventDefault();
                if (selectedIndex >= 0 && selectedIndex < items.length) {
                    window.location.href = items[selectedIndex].href;
                } else if (items.length > 0) {
                    window.location.href = items[0].href;
                }
            } else if (e.key === "Escape") {
                resultsBox.style.display = "none";
            }
        });

        function updateSelection(items) {
            items.forEach((item, idx) => {
                if (idx === selectedIndex) {
                    item.classList.add("selected");
                    item.scrollIntoView({ block: "nearest" });
                } else {
                    item.classList.remove("selected");
                }
            });
        }

        // Đóng dropdown khi click bên ngoài
        document.addEventListener("click", function (e) {
            if (!searchInput.contains(e.target) && !resultsBox.contains(e.target)) {
                resultsBox.style.display = "none";
            }
        });

        // Phím tắt toàn cục Ctrl + K để focus nhanh thanh tìm kiếm
        document.addEventListener("keydown", function (e) {
            if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
                e.preventDefault();
                searchInput.focus();
                searchInput.select();
            }
        });
    })();
</script>