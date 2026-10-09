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
    const sortSelect    = document.getElementById('mcSortSelect');
    const courseGrid     = document.getElementById('mcCourseGrid');
    const paginationInfo = document.getElementById('mcPaginationInfo');
    const viewGridBtn   = document.getElementById('mcViewGrid');
    const viewListBtn   = document.getElementById('mcViewList');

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

        /* Sắp xếp */
        const sortVal = sortSelect ? sortSelect.value : '';
        if (sortVal === 'name-asc') {
            visibleCards.sort(function (a, b) { return (a.dataset.title || '').localeCompare(b.dataset.title || '', 'vi'); });
        } else if (sortVal === 'name-desc') {
            visibleCards.sort(function (a, b) { return (b.dataset.title || '').localeCompare(a.dataset.title || '', 'vi'); });
        } else if (sortVal === 'progress-asc') {
            visibleCards.sort(function (a, b) { return parseInt(a.dataset.progress || 0) - parseInt(b.dataset.progress || 0); });
        } else if (sortVal === 'progress-desc') {
            visibleCards.sort(function (a, b) { return parseInt(b.dataset.progress || 0) - parseInt(a.dataset.progress || 0); });
        }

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
    if (sortSelect)     sortSelect.addEventListener('change', applyFilters);

    /* ── View toggle (grid ↔ list – toggle CSS only) ── */
    if (viewGridBtn && viewListBtn) {
        viewGridBtn.addEventListener('click', function () {
            viewGridBtn.classList.add('active');
            viewListBtn.classList.remove('active');
            allCards.forEach(function (col) {
                col.classList.remove('col-12');
                col.classList.add('col-md-6', 'col-lg-4');
            });
        });
        viewListBtn.addEventListener('click', function () {
            viewListBtn.classList.add('active');
            viewGridBtn.classList.remove('active');
            allCards.forEach(function (col) {
                col.classList.remove('col-md-6', 'col-lg-4');
                col.classList.add('col-12');
            });
        });
    }
});
