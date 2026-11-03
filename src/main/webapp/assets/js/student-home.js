/**
 * student-home.js
 * Quản lý phân trang và tìm kiếm / lọc độc lập cho các khu vực trên Student Dashboard:
 * 1. Khóa học của tôi (learningCoursesList / learningPagination / learningSearchForm)
 * 2. Khóa học đề xuất (recommendedCoursesList / recommendedPagination / recommendedSearchForm)
 */

document.addEventListener('DOMContentLoaded', function () {
    const COURSES_PER_PAGE = 3;
    const courseLists = [
        {
            listId: 'learningCoursesList',
            paginationId: 'learningPagination',
            noResultsId: 'learningNoResults',
            keywordId: 'learningKeyword',
            categoryId: 'learningCategory',
            instructorId: 'learningInstructor',
            searchButtonId: 'learningSearchBtn',
            paginationLabel: 'Phân trang khóa học của tôi'
        },
        {
            listId: 'recommendedCoursesList',
            paginationId: 'recommendedPagination',
            noResultsId: 'recommendedNoResults',
            keywordId: 'recommendedKeyword',
            categoryId: 'recommendedCategory',
            instructorId: 'recommendedInstructor',
            searchButtonId: 'recommendedSearchBtn',
            paginationLabel: 'Phân trang khóa học đề xuất'
        }
    ];

    courseLists.forEach(initCourseList);

    function initCourseList(config) {
        const listContainer = document.getElementById(config.listId);
        const paginationContainer = document.getElementById(config.paginationId);
        const noResultsElement = document.getElementById(config.noResultsId);
        const keywordInput = document.getElementById(config.keywordId);
        const categorySelect = document.getElementById(config.categoryId);
        const instructorSelect = document.getElementById(config.instructorId);
        const searchButton = document.getElementById(config.searchButtonId);

        if (!listContainer || !paginationContainer) return;

        const cards = Array.from(listContainer.querySelectorAll(':scope > .course-card-col'));
        populateOptions(categorySelect, cards, 'data-category');
        populateOptions(instructorSelect, cards, 'data-instructor');

        let filteredCards = cards;
        let currentPage = 1;

        function applyFilter() {
            const keyword = (keywordInput ? keywordInput.value : '').trim().toLowerCase();
            const selectedCategory = categorySelect ? categorySelect.value : 'all';
            const selectedInstructor = instructorSelect ? instructorSelect.value : 'all';

            filteredCards = cards.filter(function (card) {
                const title = getCardValue(card, 'data-title').toLowerCase();
                const category = getCardValue(card, 'data-category');
                const instructor = getCardValue(card, 'data-instructor');
                const matchesKeyword = !keyword || title.includes(keyword)
                    || category.toLowerCase().includes(keyword)
                    || instructor.toLowerCase().includes(keyword);
                const matchesCategory = selectedCategory === 'all' || category === selectedCategory;
                const matchesInstructor = selectedInstructor === 'all' || instructor === selectedInstructor;

                return matchesKeyword && matchesCategory && matchesInstructor;
            });

            if (noResultsElement) {
                noResultsElement.style.display = filteredCards.length === 0 ? '' : 'none';
            }

            if (filteredCards.length === 0) {
                cards.forEach(function (card) {
                    card.style.display = 'none';
                });
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
                return;
            }

            renderPage(1);
        }

        function renderPage(page) {
            const totalPages = Math.ceil(filteredCards.length / COURSES_PER_PAGE);
            currentPage = Math.min(Math.max(page, 1), totalPages);
            const startIndex = (currentPage - 1) * COURSES_PER_PAGE;
            const endIndex = startIndex + COURSES_PER_PAGE;

            cards.forEach(function (card) {
                card.style.display = 'none';
            });
            filteredCards.slice(startIndex, endIndex).forEach(function (card) {
                card.style.display = '';
            });

            if (totalPages <= 1) {
                paginationContainer.innerHTML = '';
                paginationContainer.style.display = 'none';
                return;
            }

            paginationContainer.style.display = '';
            renderPagination(totalPages);
        }

        function renderPagination(totalPages) {
            let html = '<nav class="student-pagination-nav" aria-label="' + config.paginationLabel + '">';
            html += '<ul class="pagination student-pagination justify-content-center mb-0">';
            html += createPageLink(currentPage - 1, 'Trang trước', currentPage === 1, false, '&lsaquo;');

            for (let page = 1; page <= totalPages; page++) {
                html += createPageLink(page, 'Trang ' + page, false, page === currentPage, page);
            }

            html += createPageLink(currentPage + 1, 'Trang sau', currentPage === totalPages, false, '&rsaquo;');
            paginationContainer.innerHTML = html + '</ul></nav>';
        }

        function createPageLink(page, label, disabled, active, content) {
            const classes = ['page-item'];
            if (disabled) classes.push('disabled');
            if (active) classes.push('active');
            const disabledAttributes = disabled ? ' tabindex="-1" aria-disabled="true"' : '';
            const currentAttribute = active ? ' aria-current="page"' : '';
            return '<li class="' + classes.join(' ') + '">'
                + '<a class="page-link" href="#" data-page="' + page + '" aria-label="' + label + '"'
                + disabledAttributes + currentAttribute + '>' + content + '</a></li>';
        }

        paginationContainer.addEventListener('click', function (event) {
            const link = event.target.closest('a.page-link');
            if (!link || !paginationContainer.contains(link)) return;

            event.preventDefault();
            if (link.parentElement.classList.contains('disabled')
                    || link.parentElement.classList.contains('active')) {
                return;
            }

            const targetPage = Number.parseInt(link.getAttribute('data-page'), 10);
            if (Number.isInteger(targetPage)) renderPage(targetPage);
        });

        if (keywordInput) keywordInput.addEventListener('input', applyFilter);
        if (categorySelect) categorySelect.addEventListener('change', applyFilter);
        if (instructorSelect) instructorSelect.addEventListener('change', applyFilter);
        if (searchButton) searchButton.addEventListener('click', applyFilter);

        applyFilter();
    }

    function populateOptions(select, cards, attributeName) {
        if (!select) return;

        const values = new Set(cards.map(function (card) {
            return getCardValue(card, attributeName);
        }).filter(Boolean));

        values.forEach(function (value) {
            const option = document.createElement('option');
            option.value = value;
            option.textContent = value;
            select.appendChild(option);
        });
    }

    function getCardValue(card, attributeName) {
        return (card.getAttribute(attributeName) || '').trim();
    }
});
