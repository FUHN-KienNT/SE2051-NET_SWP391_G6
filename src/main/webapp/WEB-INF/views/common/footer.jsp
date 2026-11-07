<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!-- Footer -->
<footer class="site-footer bg-dark text-white py-4 py-md-5 mt-auto">
    <div class="container">
        <div class="row g-4 mb-4">
            <!-- Brand and About -->
            <div class="col-12 col-lg-4">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <i class="bi bi-mortarboard-fill fs-3 text-primary"></i>
                    <span class="fs-4 fw-bold text-white">LMS<span class="text-primary">.edu</span></span>
                </div>
                <p class="text-secondary small mb-4 pe-lg-4" style="line-height: 1.6;">
                    Nền tảng quản lý học tập và kiểm tra trực tuyến. Hệ thống MVC sẵn sàng tích hợp cơ sở dữ liệu PostgreSQL dành cho Đại học và Tổ chức giáo dục.
                </p>
                <div class="d-flex gap-2">
                    <a href="#" class="social-btn" aria-label="Facebook"><i class="bi bi-facebook"></i></a>
                    <a href="#" class="social-btn" aria-label="YouTube"><i class="bi bi-youtube"></i></a>
                    <a href="#" class="social-btn" aria-label="GitHub"><i class="bi bi-github"></i></a>
                    <a href="#" class="social-btn" aria-label="LinkedIn"><i class="bi bi-linkedin"></i></a>
                </div>
            </div>

            <!-- Quick Links -->
            <div class="col-6 col-md-4 col-lg-2 offset-lg-1">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase" style="font-size: 0.85rem; letter-spacing: 0.5px;">Khám phá</h6>
                <ul class="footer-links list-unstyled small text-secondary d-flex flex-column gap-2 mb-0">
                    <li><a href="${pageContext.request.contextPath}/student/home#recommended-courses" class="text-secondary text-decoration-none hover-white">Khóa học</a></li>
                    <li><a href="${pageContext.request.contextPath}/learning-paths" class="text-secondary text-decoration-none hover-white">Lộ trình học</a></li>
                    <li><a href="${pageContext.request.contextPath}/instructors" class="text-secondary text-decoration-none hover-white">Giảng viên</a></li>
                    <li><a href="${pageContext.request.contextPath}/library" class="text-secondary text-decoration-none hover-white">Thư viện tài liệu</a></li>
                </ul>
            </div>

            <!-- Support & Policy -->
            <div class="col-6 col-md-4 col-lg-2">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase" style="font-size: 0.85rem; letter-spacing: 0.5px;">Hỗ trợ</h6>
                <ul class="footer-links list-unstyled small text-secondary d-flex flex-column gap-2 mb-0">
                    <li><a href="${pageContext.request.contextPath}/help" class="text-secondary text-decoration-none hover-white">Trung tâm trợ giúp</a></li>
                    <li><a href="${pageContext.request.contextPath}/guide" class="text-secondary text-decoration-none hover-white">Hướng dẫn sử dụng</a></li>
                    <li><a href="${pageContext.request.contextPath}/terms" class="text-secondary text-decoration-none hover-white">Điều khoản dịch vụ</a></li>
                    <li><a href="${pageContext.request.contextPath}/privacy" class="text-secondary text-decoration-none hover-white">Chính sách bảo mật</a></li>
                </ul>
            </div>

            <!-- Contact info -->
            <div class="col-12 col-md-4 col-lg-3">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase" style="font-size: 0.85rem; letter-spacing: 0.5px;">Liên hệ</h6>
                <ul class="footer-links list-unstyled text-secondary small d-flex flex-column gap-2 mb-0">
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-envelope text-primary flex-shrink-0"></i>
                        <span>contact@lms.edu</span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-telephone text-primary flex-shrink-0"></i>
                        <span>Hotline: 1900 xxxx</span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-geo-alt text-primary flex-shrink-0"></i>
                        <span>Khu Công Nghệ Cao, TP. Thủ Đức, TP. HCM</span>
                    </li>
                </ul>
            </div>
        </div>

        <div class="border-top border-secondary border-opacity-25 pt-4 text-center">
            <p class="small text-secondary mb-0">
                &copy; 2026 LMS.edu - Hệ thống quản lý học tập và kiểm tra trực tuyến. All rights reserved.
            </p>
        </div>
    </div>
</footer>

<!-- Bootstrap 5.3.3 Bundle JS (with Popper) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>

<!-- Custom JS -->
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>

</body>
</html>
