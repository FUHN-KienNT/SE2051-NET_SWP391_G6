/**
 * student-home.js
 * Quản lý phân trang và tìm kiếm / lọc độc lập cho các khu vực trên Student Dashboard:
 * 1. Tiếp tục học (learningCoursesList / learningPagination)
 * 2. Khóa học đề xuất (recommendedCoursesList / recommendedPagination / recommendedSearchForm)
 */

document.addEventListener('DOMContentLoaded', function () {
    const COURSES_PER_PAGE = 3;

    /**
     * Khởi tạo phân trang đơn giản cho danh sách thẻ khóa học (Tiếp tục học).
     * @param {string} listContainerId - ID của container chứa các thẻ col khóa học
     * @param {string} paginationContainerId - ID của container hiển thị thanh phân trang
     * @param {number} pageSize - Số khóa học hiển thị tối đa trên một trang
     */
    function initLearningPagination(listContainerId, paginationContainerId, pageSize) {
        const listContainer = document.getElementById(listContainerId);
        const paginationContainer = document.getElementById(paginationContainerId);

        if (!listContainer || !paginationContainer) return;

        const courseCards = Array.from(listContainer.querySelectorAll(':scope > .course-card-col'));
        const totalCourses = courseCards.length;

        if (totalCourses <= pageSize) {
            paginationContainer.innerHTML = '';
            paginationContainer.style.display = 'none';
            courseCards.forEach(function (card) {
                card.style.display = '';
            });
            return;
        }

        paginationContainer.style.display = '';
        const totalPages = Math.ceil(totalCourses / pageSize);
        let currentPage = 1;

        function goToPage(page) {
            if (page < 1) page = 1;
            if (page > totalPages) page = totalPages;
            currentPage = page;

            const startIndex = (currentPage - 1) * pageSize;
            const endIndex = startIndex + pageSize;

            courseCards.forEach(function (card, index) {
                if (index >= startIndex && index < endIndex) {
                    card.style.display = '';
                } else {
                    card.style.display = 'none';
                }
            });

            renderPaginationControls();
        }

        function renderPaginationControls() {
            let html = '<nav class="student-pagination-nav" aria-label="Phân trang khóa học">';
            html += '<ul class="pagination student-pagination justify-content-center mb-0">';

            const isPrevDisabled = currentPage === 1;
            html += '<li class="page-item ' + (isPrevDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage - 1) + '" aria-label="Trang trước" ' + (isPrevDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>';
            html += '&lsaquo;';
            html += '</a></li>';

            for (let i = 1; i <= totalPages; i++) {
                const isActive = (i === currentPage);
                html += '<li class="page-item ' + (isActive ? 'active' : '') + '">';
                html += '<a class="page-link" href="#" data-page="' + i + '"' + (isActive ? ' aria-current="page"' : '') + '>' + i + '</a>';
                html += '</li>';
            }

            const isNextDisabled = currentPage === totalPages;
            html += '<li class="page-item ' + (isNextDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage + 1) + '" aria-label="Trang sau" ' + (isNextDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>';
            html += '&rsaquo;';
            html += '</a></li>';

            html += '</ul></nav>';
            paginationContainer.innerHTML = html;

            const links = paginationContainer.querySelectorAll('a.page-link');
            links.forEach(function (link) {
                link.addEventListener('click', function (e) {
                    e.preventDefault();
                    if (this.parentElement.classList.contains('disabled') || this.parentElement.classList.contains('active')) {
                        return;
                    }
                    const targetPage = parseInt(this.getAttribute('data-page'), 10);
                    if (!isNaN(targetPage) && targetPage >= 1 && targetPage <= totalPages && targetPage !== currentPage) {
                        goToPage(targetPage);
                    }
                });
            });
        }

        goToPage(1);
    }

    /**
     * Khởi tạo tính năng tìm kiếm, bộ lọc và phân trang cho Khóa học đề xuất.
     */
    function initRecommendedCourses() {
        const listContainer = document.getElementById('recommendedCoursesList');
        const paginationContainer = document.getElementById('recommendedPagination');
        const noResultsEl = document.getElementById('recommendedNoResults');

        if (!listContainer || !paginationContainer) return;

        const allCards = Array.from(listContainer.querySelectorAll(':scope > .course-card-col'));

        // Điền các lựa chọn cho dropdown Danh mục & Giảng viên từ dữ liệu có sẵn
        const categorySelect = document.getElementById('recommendedCategory');
        const instructorSelect = document.getElementById('recommendedInstructor');
        const keywordInput = document.getElementById('recommendedKeyword');
        const searchBtn = document.getElementById('recommendedSearchBtn');

        if (categorySelect && instructorSelect) {
            const categories = new Set();
            const instructors = new Set();

            allCards.forEach(function (card) {
                const cat = (card.getAttribute('data-category') || '').trim();
                const ins = (card.getAttribute('data-instructor') || '').trim();
                if (cat) categories.add(cat);
                if (ins) instructors.add(ins);
            });

            categories.forEach(function (cat) {
                const opt = document.createElement('option');
                opt.value = cat;
                opt.textContent = cat;
                categorySelect.appendChild(opt);
            });

            instructors.forEach(function (ins) {
                const opt = document.createElement('option');
                opt.value = ins;
                opt.textContent = ins;
                instructorSelect.appendChild(opt);
            });
        }

        let filteredCards = [...allCards];
        let currentPage = 1;

        function applyFilter() {
            const keyword = (keywordInput ? keywordInput.value : '').toLowerCase().trim();
            const selectedCategory = categorySelect ? categorySelect.value : 'all';
            const selectedInstructor = instructorSelect ? instructorSelect.value : 'all';

            filteredCards = allCards.filter(function (card) {
                const title = (card.getAttribute('data-title') || '').toLowerCase();
                const category = (card.getAttribute('data-category') || '').trim();
                const instructor = (card.getAttribute('data-instructor') || '').trim();

                const matchesKeyword = !keyword || title.includes(keyword) || category.toLowerCase().includes(keyword) || instructor.toLowerCase().includes(keyword);
                const matchesCategory = (selectedCategory === 'all') || (category === selectedCategory);
                const matchesInstructor = (selectedInstructor === 'all') || (instructor === selectedInstructor);

                return matchesKeyword && matchesCategory && matchesInstructor;
            });

            // Ẩn tất cả trước khi render trang
            allCards.forEach(function (card) {
                card.style.display = 'none';
            });

            if (filteredCards.length === 0) {
                if (noResultsEl) noResultsEl.style.display = '';
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
            } else {
                if (noResultsEl) noResultsEl.style.display = 'none';
                goToRecommendedPage(1);
            }
        }

        function goToRecommendedPage(page) {
            const totalPages = Math.ceil(filteredCards.length / COURSES_PER_PAGE);
            if (page < 1) page = 1;
            if (page > totalPages) page = totalPages;
            currentPage = page;

            const startIndex = (currentPage - 1) * COURSES_PER_PAGE;
            const endIndex = startIndex + COURSES_PER_PAGE;

            allCards.forEach(function (card) {
                card.style.display = 'none';
            });

            filteredCards.forEach(function (card, index) {
                if (index >= startIndex && index < endIndex) {
                    card.style.display = '';
                } else {
                    card.style.display = 'none';
                }
            });

            if (totalPages <= 1) {
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
            } else {
                paginationContainer.style.display = '';
                renderRecommendedPagination(totalPages);
            }
        }

        function renderRecommendedPagination(totalPages) {
            let html = '<nav class="student-pagination-nav" aria-label="Phân trang khóa học">';
            html += '<ul class="pagination student-pagination justify-content-center mb-0">';

            const isPrevDisabled = currentPage === 1;
            html += '<li class="page-item ' + (isPrevDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage - 1) + '" aria-label="Trang trước" ' + (isPrevDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>';
            html += '&lsaquo;';
            html += '</a></li>';

            for (let i = 1; i <= totalPages; i++) {
                const isActive = (i === currentPage);
                html += '<li class="page-item ' + (isActive ? 'active' : '') + '">';
                html += '<a class="page-link" href="#" data-page="' + i + '"' + (isActive ? ' aria-current="page"' : '') + '>' + i + '</a>';
                html += '</li>';
            }

            const isNextDisabled = currentPage === totalPages;
            html += '<li class="page-item ' + (isNextDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage + 1) + '" aria-label="Trang sau" ' + (isNextDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>';
            html += '&rsaquo;';
            html += '</a></li>';

            html += '</ul></nav>';
            paginationContainer.innerHTML = html;

            const links = paginationContainer.querySelectorAll('a.page-link');
            links.forEach(function (link) {
                link.addEventListener('click', function (e) {
                    e.preventDefault();
                    if (this.parentElement.classList.contains('disabled') || this.parentElement.classList.contains('active')) {
                        return;
                    }
                    const targetPage = parseInt(this.getAttribute('data-page'), 10);
                    if (!isNaN(targetPage) && targetPage >= 1 && targetPage <= totalPages && targetPage !== currentPage) {
                        goToRecommendedPage(targetPage);
                    }
                });
            });
        }

        // Lắng nghe sự kiện tìm kiếm & lọc
        if (keywordInput) {
            keywordInput.addEventListener('input', applyFilter);
        }
        if (categorySelect) {
            categorySelect.addEventListener('change', applyFilter);
        }
        if (instructorSelect) {
            instructorSelect.addEventListener('change', applyFilter);
        }
        if (searchBtn) {
            searchBtn.addEventListener('click', applyFilter);
        }

        // Ban đầu áp dụng lọc hiển thị danh sách
        applyFilter();
    }

    // Khởi tạo cả 2 khu vực
    initLearningPagination('learningCoursesList', 'learningPagination', COURSES_PER_PAGE);
    initRecommendedCourses();
});
