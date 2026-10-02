/**
 * Expert Dashboard – Client-side JavaScript
 * Xử lý filter khóa học theo trạng thái (không gọi server).
 */
document.addEventListener('DOMContentLoaded', function () {

    // ── Course Filter ──
    const filterTabs = document.querySelectorAll('.filter-tab');
    const courseCards = document.querySelectorAll('.course-card-wrapper');

    filterTabs.forEach(function (tab) {
        tab.addEventListener('click', function () {
            // Bỏ active tất cả tab
            filterTabs.forEach(function (t) {
                t.classList.remove('active');
            });
            // Active tab hiện tại
            tab.classList.add('active');

            const filterStatus = tab.getAttribute('data-status');

            courseCards.forEach(function (card) {
                const cardStatus = card.getAttribute('data-course-status');

                if (filterStatus === 'ALL' || cardStatus === filterStatus) {
                    card.style.display = '';
                    // Thêm animation fade-in
                    card.style.opacity = '0';
                    card.style.transform = 'translateY(10px)';
                    setTimeout(function () {
                        card.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
                        card.style.opacity = '1';
                        card.style.transform = 'translateY(0)';
                    }, 50);
                } else {
                    card.style.display = 'none';
                }
            });
        });
    });

    // ── Tooltip init (nếu cần) ──
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.forEach(function (tooltipTriggerEl) {
        new bootstrap.Tooltip(tooltipTriggerEl);
    });
});
