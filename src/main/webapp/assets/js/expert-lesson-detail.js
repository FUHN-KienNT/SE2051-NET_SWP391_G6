/**
 * expert-lesson-detail.js
 * Handles toolbar actions, word count, and video preview for Expert Lesson Detail page.
 */
document.addEventListener('DOMContentLoaded', function () {

    var courseSelect = document.getElementById('lessonCourse');
    var moduleSelect = document.getElementById('lessonModule');
    if (courseSelect && moduleSelect && courseSelect.name === 'courseId') {
        var orderInput = document.getElementById('lessonOrder');
        var createNewModuleToggle = document.getElementById('createNewModule');
        var existingModuleField = document.getElementById('existingModuleField');
        var newModuleField = document.getElementById('newModuleField');
        var newModuleTitle = document.getElementById('newModuleTitle');

        function filterModules(clearSelection) {
            var courseId = courseSelect.value;
            Array.from(moduleSelect.options).forEach(function (option) {
                if (!option.dataset.courseId) return;
                option.disabled = !courseId || option.dataset.courseId !== courseId;
            });

            var selectedOption = moduleSelect.options[moduleSelect.selectedIndex];
            if (clearSelection || (selectedOption && selectedOption.disabled)) {
                moduleSelect.value = '';
            }
        }

        function setNextOrder() {
            var selectedOption = moduleSelect.options[moduleSelect.selectedIndex];
            if (orderInput && selectedOption && selectedOption.dataset.nextOrder) {
                orderInput.value = selectedOption.dataset.nextOrder;
            }
        }

        function updateModuleMode() {
            var creatingModule = createNewModuleToggle && createNewModuleToggle.checked;
            if (existingModuleField) existingModuleField.hidden = creatingModule;
            if (newModuleField) newModuleField.hidden = !creatingModule;
            moduleSelect.disabled = creatingModule;
            moduleSelect.required = !creatingModule;
            if (newModuleTitle) newModuleTitle.required = creatingModule;
            if (creatingModule) {
                if (orderInput) orderInput.value = '1';
            } else {
                setNextOrder();
            }
        }

        courseSelect.addEventListener('change', function () {
            filterModules(true);
            if (!createNewModuleToggle || !createNewModuleToggle.checked) {
                var firstModule = Array.from(moduleSelect.options).find(function (option) {
                    return option.dataset.courseId && !option.disabled;
                });
                if (firstModule) {
                    moduleSelect.value = firstModule.value;
                }
            }
            updateModuleMode();
        });
        moduleSelect.addEventListener('change', setNextOrder);
        if (createNewModuleToggle) {
            createNewModuleToggle.addEventListener('change', updateModuleMode);
        }
        filterModules(false);
        if (!moduleSelect.value && courseSelect.value) {
            var firstModule = Array.from(moduleSelect.options).find(function (option) {
                return option.dataset.courseId && !option.disabled;
            });
            if (firstModule) {
                moduleSelect.value = firstModule.value;
                setNextOrder();
            }
        }
        updateModuleMode();
    }

    // ── Word count ──
    var contentEditor = document.getElementById('lessonContent');
    var charCountEl   = document.getElementById('contentCharCount');

    function updateWordCount() {
        if (!contentEditor || !charCountEl) return;
        var text = contentEditor.value.trim();
        var count = text.length === 0 ? 0 : text.split(/\s+/).length;
        charCountEl.textContent = count + ' từ';
    }

    if (contentEditor) {
        contentEditor.addEventListener('input', updateWordCount);
        updateWordCount();
    }

    // ── Toolbar actions (Markdown insertion) ──
    var toolbar = document.getElementById('editorToolbar');
    if (toolbar && contentEditor) {
        toolbar.addEventListener('click', function (e) {
            var btn = e.target.closest('.eld-toolbar-btn');
            if (!btn) return;
            e.preventDefault();

            var action = btn.getAttribute('data-action');
            if (!action) return;

            var start = contentEditor.selectionStart;
            var end   = contentEditor.selectionEnd;
            var text  = contentEditor.value;
            var selected = text.substring(start, end);
            var replacement = '';
            var cursorOffset = 0;

            switch (action) {
                case 'bold':
                    replacement = '**' + (selected || 'văn bản đậm') + '**';
                    cursorOffset = selected ? replacement.length : 2;
                    break;
                case 'italic':
                    replacement = '*' + (selected || 'văn bản nghiêng') + '*';
                    cursorOffset = selected ? replacement.length : 1;
                    break;
                case 'h2':
                    replacement = '\n## ' + (selected || 'Tiêu đề H2') + '\n';
                    cursorOffset = replacement.length;
                    break;
                case 'h3':
                    replacement = '\n### ' + (selected || 'Tiêu đề H3') + '\n';
                    cursorOffset = replacement.length;
                    break;
                case 'ul':
                    if (selected) {
                        replacement = selected.split('\n').map(function (line) {
                            return '- ' + line;
                        }).join('\n');
                    } else {
                        replacement = '\n- Mục 1\n- Mục 2\n- Mục 3\n';
                    }
                    cursorOffset = replacement.length;
                    break;
                case 'ol':
                    if (selected) {
                        replacement = selected.split('\n').map(function (line, i) {
                            return (i + 1) + '. ' + line;
                        }).join('\n');
                    } else {
                        replacement = '\n1. Mục 1\n2. Mục 2\n3. Mục 3\n';
                    }
                    cursorOffset = replacement.length;
                    break;
                case 'quote':
                    if (selected) {
                        replacement = selected.split('\n').map(function (line) {
                            return '> ' + line;
                        }).join('\n');
                    } else {
                        replacement = '\n> Trích dẫn\n';
                    }
                    cursorOffset = replacement.length;
                    break;
                case 'code':
                    if (selected) {
                        replacement = '\n```\n' + selected + '\n```\n';
                    } else {
                        replacement = '\n```\n// Code ở đây\n```\n';
                    }
                    cursorOffset = replacement.length;
                    break;
                case 'link':
                    if (selected) {
                        replacement = '[' + selected + '](https://)';
                    } else {
                        replacement = '[Tên liên kết](https://)';
                    }
                    cursorOffset = replacement.length;
                    break;
                default:
                    return;
            }

            contentEditor.value = text.substring(0, start) + replacement + text.substring(end);
            contentEditor.selectionStart = start + cursorOffset;
            contentEditor.selectionEnd   = start + cursorOffset;
            contentEditor.focus();
            updateWordCount();
        });
    }

    // ── Video preview ──
    var videoUrlData   = document.getElementById('videoUrlData');
    var videoWrapper   = document.getElementById('videoPreviewWrapper');
    var videoPlaceholder = document.getElementById('videoPlaceholder');

    if (videoUrlData && videoWrapper && videoPlaceholder) {
        var videoUrl = videoUrlData.value.trim();

        videoPlaceholder.addEventListener('click', function () {
            var embedUrl = toEmbedUrl(videoUrl);
            if (embedUrl) {
                var iframe = document.createElement('iframe');
                iframe.src = embedUrl;
                iframe.setAttribute('allowfullscreen', '');
                iframe.setAttribute('allow', 'autoplay; encrypted-media');
                videoWrapper.innerHTML = '';
                videoWrapper.appendChild(iframe);
            } else {
                // Try as direct video
                var video = document.createElement('video');
                video.src = videoUrl;
                video.controls = true;
                video.autoplay = true;
                videoWrapper.innerHTML = '';
                videoWrapper.appendChild(video);
            }
        });
    }

    // Also update preview when video URL input changes (edit mode)
    var videoUrlInput = document.getElementById('lessonVideoUrl');
    if (videoUrlInput && videoWrapper) {
        videoUrlInput.addEventListener('change', function () {
            var url = videoUrlInput.value.trim();
            if (!url) {
                showVideoPlaceholder('Chưa có video');
                return;
            }
            var embed = toEmbedUrl(url);
            if (embed) {
                var iframe = document.createElement('iframe');
                iframe.src = embed;
                iframe.setAttribute('allowfullscreen', '');
                iframe.setAttribute('allow', 'autoplay; encrypted-media');
                videoWrapper.replaceChildren(iframe);
                return;
            }
            var video = document.createElement('video');
            video.src = url;
            video.controls = true;
            videoWrapper.replaceChildren(video);
        });
    }

    function showVideoPlaceholder(message) {
        var placeholder = document.createElement('div');
        placeholder.className = 'eld-video-placeholder';
        var icon = document.createElement('i');
        icon.className = 'bi bi-play-circle-fill';
        var label = document.createElement('span');
        label.textContent = message;
        placeholder.append(icon, label);
        videoWrapper.replaceChildren(placeholder);
    }

    function toEmbedUrl(url) {
        if (!url) return null;
        // YouTube
        var ytMatch = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/|youtube\.com\/embed\/)([a-zA-Z0-9_-]{11})/);
        if (ytMatch) return 'https://www.youtube.com/embed/' + ytMatch[1];
        // Vimeo
        var vimeoMatch = url.match(/vimeo\.com\/(\d+)/);
        if (vimeoMatch) return 'https://player.vimeo.com/video/' + vimeoMatch[1];
        return null;
    }
});
