/**
 * student-home.js
 * Quản lý phân trang và tìm kiếm / lọc độc lập cho các khu vực trên Student Dashboard:
 * 1. Khóa học của tôi (learningCoursesList / learningPagination / learningSearchForm)
 * 2. Khóa học đề xuất (recommendedCoursesList / recommendedPagination / recommendedSearchForm)
 */

document.addEventListener('DOMContentLoaded', function () {
    const COURSES_PER_PAGE = 3;

    function initLearningCourses() {
        const listContainer = document.getElementById('learningCoursesList');
        const paginationContainer = document.getElementById('learningPagination');
        const noResultsEl = document.getElementById('learningNoResults');
        const keywordInput = document.getElementById('learningKeyword');
        const categorySelect = document.getElementById('learningCategory');
        const instructorSelect = document.getElementById('learningInstructor');
        const searchBtn = document.getElementById('learningSearchBtn');

        if (!listContainer || !paginationContainer) return;

        const allCards = Array.from(listContainer.querySelectorAll(':scope > .course-card-col'));

        function populateOptions(selectElement, attributeName) {
            if (!selectElement) return;

            const values = new Set();
            allCards.forEach(function (card) {
                const value = (card.getAttribute(attributeName) || '').trim();
                if (value) values.add(value);
            });

            values.forEach(function (value) {
                const option = document.createElement('option');
                option.value = value;
                option.textContent = value;
                selectElement.appendChild(option);
            });
        }

        populateOptions(categorySelect, 'data-category');
        populateOptions(instructorSelect, 'data-instructor');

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
                const matchesKeyword = !keyword || title.includes(keyword)
                    || category.toLowerCase().includes(keyword)
                    || instructor.toLowerCase().includes(keyword);
                const matchesCategory = selectedCategory === 'all' || category === selectedCategory;
                const matchesInstructor = selectedInstructor === 'all' || instructor === selectedInstructor;

                return matchesKeyword && matchesCategory && matchesInstructor;
            });

            allCards.forEach(function (card) {
                card.style.display = 'none';
            });

            if (filteredCards.length === 0) {
                if (noResultsEl) noResultsEl.style.display = '';
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
                return;
            }

            if (noResultsEl) noResultsEl.style.display = 'none';
            goToPage(1);
        }

        function goToPage(page) {
            const totalPages = Math.ceil(filteredCards.length / COURSES_PER_PAGE);
            currentPage = Math.min(Math.max(page, 1), totalPages);
            const startIndex = (currentPage - 1) * COURSES_PER_PAGE;
            const endIndex = startIndex + COURSES_PER_PAGE;

            filteredCards.forEach(function (card, index) {
                card.style.display = index >= startIndex && index < endIndex ? '' : 'none';
            });

            if (totalPages <= 1) {
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
                return;
            }

            paginationContainer.style.display = '';
            renderPaginationControls(totalPages);
        }

        function renderPaginationControls(totalPages) {
            let html = '<nav class="student-pagination-nav" aria-label="Phân trang khóa học của tôi">';
            html += '<ul class="pagination student-pagination justify-content-center mb-0">';

            const isPrevDisabled = currentPage === 1;
            html += '<li class="page-item ' + (isPrevDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage - 1) + '" aria-label="Trang trước" ' + (isPrevDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>&lsaquo;</a></li>';

            for (let pageNumber = 1; pageNumber <= totalPages; pageNumber++) {
                const isActive = pageNumber === currentPage;
                html += '<li class="page-item ' + (isActive ? 'active' : '') + '">';
                html += '<a class="page-link" href="#" data-page="' + pageNumber + '"' + (isActive ? ' aria-current="page"' : '') + '>' + pageNumber + '</a></li>';
            }

            const isNextDisabled = currentPage === totalPages;
            html += '<li class="page-item ' + (isNextDisabled ? 'disabled' : '') + '">';
            html += '<a class="page-link" href="#" data-page="' + (currentPage + 1) + '" aria-label="Trang sau" ' + (isNextDisabled ? 'tabindex="-1" aria-disabled="true"' : '') + '>&rsaquo;</a></li>';
            html += '</ul></nav>';
            paginationContainer.innerHTML = html;

            paginationContainer.querySelectorAll('a.page-link').forEach(function (link) {
                link.addEventListener('click', function (event) {
                    event.preventDefault();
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

        if (keywordInput) keywordInput.addEventListener('input', applyFilter);
        if (categorySelect) categorySelect.addEventListener('change', applyFilter);
        if (instructorSelect) instructorSelect.addEventListener('change', applyFilter);
        if (searchBtn) searchBtn.addEventListener('click', applyFilter);

        applyFilter();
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
    initLearningCourses();
    initRecommendedCourses();
});
