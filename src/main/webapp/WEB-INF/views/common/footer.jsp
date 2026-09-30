<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!-- Footer -->
<footer class="site-footer bg-dark text-white pt-4 pb-3 pt-md-5 pb-md-4 mt-auto">
    <div class="container">
        <div class="row g-3 g-md-4">
            <!-- Brand and About -->
            <div class="col-12 col-md-5 col-lg-4">
                <div class="d-flex align-items-center gap-2 mb-2 mb-md-3">
                    <i class="bi bi-mortarboard-fill fs-3 text-primary"></i>
                    <span class="fs-5 fw-bold text-white">LMS<span class="text-primary">.edu</span></span>
                </div>
                <p class="footer-desc text-secondary small mb-2 mb-md-3">
                    Nền tảng quản lý học tập &amp; thi trực tuyến hiện đại.
                </p>
                <div class="d-flex gap-2">
                    <a href="#" class="social-btn" aria-label="Facebook"><i class="bi bi-facebook"></i></a>
                    <a href="#" class="social-btn" aria-label="YouTube"><i class="bi bi-youtube"></i></a>
                    <a href="#" class="social-btn" aria-label="GitHub"><i class="bi bi-github"></i></a>
                </div>
            </div>

            <!-- Quick Links -->
            <div class="col-6 col-md-3 col-lg-2">
                <h6 class="footer-title">Khám phá</h6>
                <ul class="footer-links list-unstyled mb-0">
                    <li><a href="${pageContext.request.contextPath}/home" class="hover-white">Trang chủ</a></li>
                    <li><a href="${pageContext.request.contextPath}/courses" class="hover-white">Khóa học</a></li>
                    <li><a href="${pageContext.request.contextPath}/about" class="hover-white">Giới thiệu</a></li>
                </ul>
            </div>

            <!-- Support & Policy -->
            <div class="col-6 col-md-4 col-lg-2">
                <h6 class="footer-title">Hỗ trợ</h6>
                <ul class="footer-links list-unstyled mb-0">
                    <li><a href="#" class="hover-white">Trợ giúp</a></li>
                    <li><a href="#" class="hover-white">Điều khoản</a></li>
                    <li><a href="#" class="hover-white">Bảo mật</a></li>
                </ul>
            </div>

            <!-- Contact info -->
            <div class="col-12 col-md-12 col-lg-4">
                <h6 class="footer-title">Liên hệ</h6>
                <ul class="footer-links list-unstyled text-secondary mb-0">
                    <li class="footer-contact-item d-flex align-items-center gap-2">
                        <i class="bi bi-geo-alt-fill text-primary flex-shrink-0"></i>
                        <span>Khu CNC Hòa Lạc, Thạch Thất, Hà Nội</span>
                    </li>
                    <li class="footer-contact-item d-flex align-items-center gap-2">
                        <i class="bi bi-telephone-fill text-primary flex-shrink-0"></i>
                        <a href="tel:0123456789" class="hover-white">(+84) 123 456 789</a>
                    </li>
                    <li class="footer-contact-item d-flex align-items-center gap-2">
                        <i class="bi bi-envelope-fill text-primary flex-shrink-0"></i>
                        <a href="mailto:support@lms.edu.vn" class="hover-white">support@lms.edu.vn</a>
                    </li>
                </ul>
            </div>
        </div>

        <div class="footer-bottom mt-3 pt-3 mt-md-4 pt-md-3 d-flex flex-column flex-sm-row justify-content-between align-items-center gap-1 gap-sm-2 text-center text-sm-start">
            <div>
                &copy; <%= java.time.Year.now().getValue() %> <strong>LMS.edu</strong>. All rights reserved.
            </div>
            <div>
                <span>SWP391 - SE2051 - Nhóm 6</span>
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
