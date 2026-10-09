/**
 * my-courses.js – Tìm kiếm, lọc, sắp xếp và phân trang
 * cho màn hình "Khóa học của tôi" (Student).
 *
 * Hoạt động hoàn toàn trên client-side với dữ liệu đã render sẵn.
 */
document.addEventListener('DOMContentLoaded', function () {

    const searchInput   = document.getElementById('mcSearchInput');
    const statusFilter  = document.getElementById('mcStatusFilter');
    const categoryFilter = document.getElementById('mcCategoryFilter');
    const courseGrid     = document.getElementById('mcCourseGrid');
    const paginationInfo = document.getElementById('mcPaginationInfo');

    if (!courseGrid) return;

    const allCards = Array.from(courseGrid.querySelectorAll('.mc-course-col'));

    /* ── Core filter/sort function ── */
    function applyFilters() {
        const keyword  = (searchInput ? searchInput.value : '').toLowerCase().trim();
        const status   = statusFilter  ? statusFilter.value  : '';
        const category = categoryFilter ? categoryFilter.value : '';

        let visibleCards = allCards.filter(function (col) {
            const title     = (col.dataset.title     || '').toLowerCase();
            const cardStatus = col.dataset.status     || '';
            const cardCat   = col.dataset.category   || '';

            if (keyword && title.indexOf(keyword) === -1) return false;
            if (status  && cardStatus !== status)         return false;
            if (category && cardCat !== category)         return false;
            return true;
        });

        /* Sắp xếp đã bị loại bỏ theo yêu cầu */

        /* Show / Hide */
        allCards.forEach(function (col) { col.style.display = 'none'; col.classList.remove('order-0'); });
        visibleCards.forEach(function (col, idx) {
            col.style.display = '';
            col.style.order = idx;
        });

        /* Pagination info */
        if (paginationInfo) {
            var total = visibleCards.length;
            if (total > 0) {
                paginationInfo.textContent = 'Hiển thị 1 - ' + total + ' trong tổng số ' + total + ' khóa học';
            } else {
                paginationInfo.textContent = 'Không tìm thấy khóa học nào';
            }
        }
    }

    /* ── Event listeners ── */
    if (searchInput)    searchInput.addEventListener('input', applyFilters);
    if (statusFilter)   statusFilter.addEventListener('change', applyFilters);
    if (categoryFilter) categoryFilter.addEventListener('change', applyFilters);

    /* View toggle đã bị loại bỏ theo yêu cầu */
});
