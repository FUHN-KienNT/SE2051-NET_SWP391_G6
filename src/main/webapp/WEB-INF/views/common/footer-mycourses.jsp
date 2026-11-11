<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!-- Footer – My Courses (khớp ảnh mẫu) -->
<footer class="site-footer bg-dark text-white py-4 py-md-5 mt-auto">
    <div class="container">
        <div class="row g-4 mb-4">
            <!-- Cột 1: LMS.edu -->
            <div class="col-12 col-lg-4">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <i class="bi bi-mortarboard-fill fs-3 text-primary"></i>
                    <span class="fs-4 fw-bold text-white">LMS<span class="text-primary">.edu</span></span>
                </div>
                <p class="text-secondary small mb-0 pe-lg-4" style="line-height: 1.6;">
                    Hệ thống quản lý học tập trực tuyến chuẩn quốc tế, giúp người học phát triển kỹ năng
                    và theo đúng lộ trình giáo dục toàn diện.
                </p>
            </div>

            <!-- Cột 2: Khám phá -->
            <div class="col-6 col-md-4 col-lg-2 offset-lg-1">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase"
                    style="font-size: 0.85rem; letter-spacing: 0.5px;">Khám phá</h6>
                <ul class="footer-links list-unstyled small text-secondary d-flex flex-column gap-2 mb-0">
                    <li><a href="${pageContext.request.contextPath}/student/home#recommended-courses"
                           class="text-secondary text-decoration-none hover-white">Tất cả khóa học</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Lập trình & CNTT</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Kinh doanh số</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Chứng chỉ nghề nghiệp</a></li>
                </ul>
            </div>

            <!-- Cột 3: Hỗ trợ -->
            <div class="col-6 col-md-4 col-lg-2">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase"
                    style="font-size: 0.85rem; letter-spacing: 0.5px;">Hỗ trợ</h6>
                <ul class="footer-links list-unstyled small text-secondary d-flex flex-column gap-2 mb-0">
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Trung tâm trợ giúp</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Hướng dẫn nộp bài tập</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Quy chế đào tạo</a></li>
                    <li><a href="#" class="text-secondary text-decoration-none hover-white">Phản hồi & Báo lỗi</a></li>
                </ul>
            </div>

            <!-- Cột 4: Liên hệ -->
            <div class="col-12 col-md-4 col-lg-3">
                <h6 class="footer-title text-white fw-bold mb-3 text-uppercase"
                    style="font-size: 0.85rem; letter-spacing: 0.5px;">Liên hệ</h6>
                <ul class="footer-links list-unstyled text-secondary small d-flex flex-column gap-2 mb-0">
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-envelope text-primary flex-shrink-0"></i>
                        <span>Email: <a href="mailto:contact@lms.edu.vn" class="text-secondary text-decoration-none hover-white">contact@lms.edu.vn</a></span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-telephone text-primary flex-shrink-0"></i>
                        <span>Hotline: 1900 6868 (8:00 – 18:00)</span>
                    </li>
                    <li class="d-flex align-items-center gap-2">
                        <i class="bi bi-geo-alt text-primary flex-shrink-0"></i>
                        <span>Hà Nội & TP. Hồ Chí Minh</span>
                    </li>
                </ul>
            </div>
        </div>

        <div class="border-top border-secondary border-opacity-25 pt-3 d-flex flex-column flex-md-row align-items-center justify-content-between gap-2">
            <p class="small text-secondary mb-0">
                &copy; 2026 LMS.edu. All rights reserved.
            </p>
            <div class="d-flex gap-3">
                <a href="#" class="small text-secondary text-decoration-none hover-white">Điều khoản sử dụng</a>
                <a href="#" class="small text-secondary text-decoration-none hover-white">Chính sách bảo mật</a>
            </div>
        </div>
    </div>
</footer>

<!-- Bootstrap 5.3.3 Bundle JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
        crossorigin="anonymous"></script>

<!-- Custom JS -->
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>

</body>
</html>
