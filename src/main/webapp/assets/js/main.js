/* LMS Project - Main JavaScript */
document.addEventListener('DOMContentLoaded', () => {
    // Xử lý bật/tắt hiển thị mật khẩu
    const toggleBtns = document.querySelectorAll('#togglePassword, .btn-toggle-password');
    toggleBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            const input = btn.closest('.input-group')?.querySelector('input[type="password"], input[type="text"]');
            const icon = btn.querySelector('i');
            if (input) {
                if (input.type === 'password') {
                    input.type = 'text';
                    if (icon) {
                        icon.classList.remove('bi-eye');
                        icon.classList.add('bi-eye-slash');
                    }
                } else {
                    input.type = 'password';
                    if (icon) {
                        icon.classList.remove('bi-eye-slash');
                        icon.classList.add('bi-eye');
                    }
                }
            }
        });
    });
});
