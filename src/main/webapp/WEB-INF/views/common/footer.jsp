<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!-- Footer -->
<footer class="bg-dark text-white pt-5 pb-4 mt-auto">
    <div class="container">
        <div class="row g-4">
            <!-- Brand and About -->
            <div class="col-lg-4 col-md-6">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <i class="bi bi-mortarboard-fill fs-2 text-primary"></i>
                    <span class="fs-4 fw-bold text-white">LMS<span class="text-primary">.edu</span></span>
                </div>
                <p class="text-secondary small mb-3">
                    Hệ thống Quản lý Học tập trực tuyến (LMS) - Nền tảng học tập, thi thử và quản lý khóa học hiện đại dành cho sinh viên và giảng viên.
                </p>
                <div class="d-flex gap-2">
                    <a href="#" class="btn btn-sm btn-outline-secondary rounded-circle d-flex align-items-center justify-content-center text-white" style="width: 34px; height: 34px;" aria-label="Facebook"><i class="bi bi-facebook"></i></a>
                    <a href="#" class="btn btn-sm btn-outline-secondary rounded-circle d-flex align-items-center justify-content-center text-white" style="width: 34px; height: 34px;" aria-label="YouTube"><i class="bi bi-youtube"></i></a>
                    <a href="#" class="btn btn-sm btn-outline-secondary rounded-circle d-flex align-items-center justify-content-center text-white" style="width: 34px; height: 34px;" aria-label="GitHub"><i class="bi bi-github"></i></a>
                </div>
            </div>

            <!-- Quick Links -->
            <div class="col-lg-2 col-md-6 col-6">
                <h6 class="text-uppercase fw-semibold mb-3 text-light">Khám phá</h6>
                <ul class="list-unstyled small mb-0 d-flex flex-column gap-2">
                    <li><a href="${pageContext.request.contextPath}/home" class="text-secondary text-decoration-none hover-white">Trang chủ</a></li>
                    <li><a href="${pageContext.request.contextPath}/courses" class="text-secondary text-decoration-none hover-white">Khóa học</a></li>
                    <li><a href="${pageContext.request.contextPath}/about" class="text-secondary text-decoration-none hover-white">Về chúng tôi</a></li>
                    <li><a href="${pageContext.request.contextPath}/contact" class="text-secondary text-decoration-none hover-white">Liên hệ hỗ trợ</a></li>
                </ul>
            </div>

            <!-- Support & Policy -->
            <div class="col-lg-2 col-md-6 col-6">
                <h6 class="text-uppercase fw-semibold mb-3 text-light">Hỗ trợ</h6>
                <ul class="list-unstyled small mb-0 d-flex flex-column gap-2">
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Trung tâm trợ giúp</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Điều khoản sử dụng</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Chính sách bảo mật</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Câu hỏi thường gặp</a></li>
                </ul>
            </div>

            <!-- Contact info -->
            <div class="col-lg-4 col-md-6">
                <h6 class="text-uppercase fw-semibold mb-3 text-light">Thông tin liên hệ</h6>
                <ul class="list-unstyled small text-secondary mb-0 d-flex flex-column gap-2">
                    <li class="d-flex align-items-start gap-2">
                        <i class="bi bi-geo-alt-fill text-primary mt-1"></i>
                        <span>Khu Công nghệ cao Hòa Lạc, Thạch Thất, Hà Nội</span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-telephone-fill text-primary"></i>
                        <span>(+84) 123 456 789</span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-envelope-fill text-primary"></i>
                        <span>support@lms.edu.vn</span>
                    </li>
                </ul>
            </div>
        </div>

        <hr class="border-secondary my-4 opacity-25">

        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 small text-secondary">
            <div>
                &copy; <%= java.time.Year.now().getValue() %> <strong>LMS Platform</strong>. All rights reserved.
            </div>
            <div>
                <span>Phát triển bởi <strong>SWP391 - SE2051 - Nhóm 6</strong></span>
            </div>
        </div>
    </div>
</footer>

<!-- Bootstrap 5.3.3 Bundle JS (with Popper) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>

<!-- Custom JS -->
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>

</body>
</html>
