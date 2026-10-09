/**
 * lesson-view.js – Tương tác màn hình học bài (Lesson View - Student)
 */
document.addEventListener('DOMContentLoaded', function () {

    /* ── 1. Đánh dấu hoàn thành bài học (AJAX) ── */
    const completeBtn = document.getElementById('lvCompleteBtn');
    if (completeBtn) {
        completeBtn.addEventListener('click', function () {
            const courseId = completeBtn.dataset.courseId;
            const lessonId = completeBtn.dataset.lessonId;
            if (!lessonId) return;

            completeBtn.disabled = true;

            const formData = new URLSearchParams();
            formData.append('action', 'toggleComplete');
            formData.append('courseId', courseId);
            formData.append('lessonId', lessonId);

            fetch(window.location.pathname, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                body: formData.toString()
            })
            .then(res => res.json())
            .then(data => {
                completeBtn.disabled = false;
                if (data.success) {
                    // Cập nhật trạng thái nút
                    if (data.completed) {
                        completeBtn.className = 'lv-complete-btn';
                        completeBtn.innerHTML = '<i class="bi bi-check-circle-fill"></i> Đã hoàn thành';
                    } else {
                        completeBtn.className = 'lv-complete-btn uncompleted';
                        completeBtn.innerHTML = '<i class="bi bi-circle"></i> Đánh dấu hoàn thành';
                    }

                    // Cập nhật progress bar trong sidebar
                    const progressBarFill = document.querySelector('.lv-progress-bar-fill');
                    const progressBadge = document.querySelector('.lv-progress-badge');
                    const doneInfo = document.querySelector('.lv-progress-subtext .done-info');
                    const remainInfo = document.querySelector('.lv-progress-subtext .remain-info');

                    if (progressBarFill) progressBarFill.style.width = data.progressPercent + '%';
                    if (progressBadge) progressBadge.textContent = data.progressPercent + '%';
                    if (doneInfo) {
                        doneInfo.innerHTML = '<i class="bi bi-check-circle-fill"></i> ' + data.completedLessons + '/' + data.totalLessons + ' bài học đã hoàn thành';
                    }
                    if (remainInfo) {
                        remainInfo.textContent = 'Còn ' + data.remainingLessons + ' bài';
                    }

                    // Cập nhật icon trạng thái của bài học hiện tại trong sidebar
                    const currentSidebarItem = document.querySelector('.lv-lesson-item.active');
                    if (currentSidebarItem) {
                        const statusIcon = currentSidebarItem.querySelector('.lv-lesson-status-icon');
                        const subtitle = currentSidebarItem.querySelector('.lv-lesson-subtitle');
                        if (statusIcon) {
                            if (data.completed) {
                                statusIcon.className = 'lv-lesson-status-icon completed';
                                statusIcon.innerHTML = '<i class="bi bi-check-circle-fill"></i>';
                            } else {
                                statusIcon.className = 'lv-lesson-status-icon in-progress';
                                statusIcon.innerHTML = '<i class="bi bi-play-circle-fill"></i>';
                            }
                        }
                        if (subtitle) {
                            subtitle.className = data.completed ? 'lv-lesson-subtitle completed' : 'lv-lesson-subtitle';
                            subtitle.textContent = data.completed ? '✔ Đã hoàn thành' : 'Đang học';
                        }
                    }
                }
            })
            .catch(err => {
                console.error('Lỗi khi đánh dấu hoàn thành:', err);
                completeBtn.disabled = false;
                // Fallback submit form
                const form = document.getElementById('lvCompleteForm');
                if (form) form.submit();
            });
        });
    }

    /* ── 2. Xử lý Video Player (Play/Pause & Iframe) ── */
    const videoStage = document.getElementById('lvVideoStage');
    const playBtn = document.querySelector('.lv-video-play-btn');
    const videoWrapper = document.querySelector('.lv-video-wrapper');

    if (videoStage) {
        videoStage.addEventListener('click', function () {
            const videoUrl = videoStage.dataset.videoUrl;
            if (videoUrl && videoUrl.includes('youtube.com/embed')) {
                // Nhúng iframe YouTube chạy tự động
                const iframe = document.createElement('iframe');
                iframe.src = videoUrl + '?autoplay=1';
                iframe.width = '100%';
                iframe.height = '100%';
                iframe.allow = 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture';
                iframe.allowFullscreen = true;
                iframe.style.border = 'none';
                iframe.style.position = 'absolute';
                iframe.style.top = '0';
                iframe.style.left = '0';
                iframe.style.width = '100%';
                iframe.style.height = '100%';
                iframe.style.zIndex = '10';

                // Thay thế content
                videoWrapper.innerHTML = '';
                videoWrapper.appendChild(iframe);
            } else {
                // Hiệu ứng bấm nút Play nếu là mock player
                if (playBtn) {
                    const icon = playBtn.querySelector('i');
                    if (icon) {
                        if (icon.classList.contains('bi-play-fill')) {
                            icon.classList.replace('bi-play-fill', 'bi-pause-fill');
                        } else {
                            icon.classList.replace('bi-pause-fill', 'bi-play-fill');
                        }
                    }
                }
            }
        });
    }
});

/**
 * Sao chép mã nguồn vào Clipboard
 */
function copyCode(button) {
    const codeCard = button.closest('.lesson-code-card');
    if (!codeCard) return;

    const codeEl = codeCard.querySelector('pre code');
    if (!codeEl) return;

    const textToCopy = codeEl.innerText || codeEl.textContent;

    navigator.clipboard.writeText(textToCopy).then(() => {
        const originalHtml = button.innerHTML;
        button.innerHTML = '<i class="bi bi-check2"></i> Đã sao chép';
        button.classList.add('btn-success', 'text-white');
        button.classList.remove('btn-outline-secondary');

        setTimeout(() => {
            button.innerHTML = originalHtml;
            button.classList.remove('btn-success', 'text-white');
            button.classList.add('btn-outline-secondary');
        }, 2000);
    }).catch(err => {
        console.error('Không thể sao chép:', err);
    });
}
