/**
 * JavaScript chính cho ứng dụng Cửa hàng sách
 * Xử lý chuyển đổi navbar, xác thực biểu mẫu và các tương tác chung
 */

document.addEventListener('DOMContentLoaded', function () {
    initNavbarToggle();
    // initUserMenu(); // No longer needed - using inline layout
    initFormValidation();
    initAnalytics();
});

/**
 * Khởi tạo chức năng chuyển đổi navbar cho menu di động
 */
function initNavbarToggle() {
    const navbarToggler = document.querySelector('.navbar-toggler');
    const navbarMenu = document.querySelector('.navbar-menu');

    if (navbarToggler && navbarMenu) {
        navbarToggler.addEventListener('click', function () {
            navbarMenu.classList.toggle('active');
            // Theo dõi tương tác navbar
            if (window.analyticsData) {
                window.analyticsData.lastClickElement = 'navbar-toggler';
            }
        });

        // Đóng menu khi bấm vào liên kết
        const navLinks = navbarMenu.querySelectorAll('a');
        navLinks.forEach(link => {
            link.addEventListener('click', function () {
                navbarMenu.classList.remove('active');
            });
        });

        // Đóng menu khi bấm bên ngoài
        document.addEventListener('click', function (event) {
            if (!navbarToggler.contains(event.target) && !navbarMenu.contains(event.target)) {
                navbarMenu.classList.remove('active');
            }
        });
    }
}

/**
 * Khởi tạo menu người dùng (hiển thị tên người dùng và đăng xuất)
 */
function initUserMenu() {
    const userMenuToggle = document.querySelector('#user-menu-toggle');
    const userMenuDropdown = document.querySelector('#user-menu-dropdown');

    console.log('Initializing user menu...', {
        toggleButton: userMenuToggle,
        dropdown: userMenuDropdown
    });

    if (userMenuToggle && userMenuDropdown) {
        userMenuToggle.addEventListener('click', function (e) {
            e.preventDefault();
            e.stopPropagation();

            const isActive = userMenuDropdown.classList.toggle('active');
            console.log('User menu toggled:', isActive ? 'opened' : 'closed');

            // Update aria-expanded for accessibility
            userMenuToggle.setAttribute('aria-expanded', isActive);
        });

        // Đóng dropdown khi bấm vào item
        const dropdownItems = userMenuDropdown.querySelectorAll('.dropdown-item');
        dropdownItems.forEach(item => {
            item.addEventListener('click', function (e) {
                // Don't prevent default for form submission
                userMenuDropdown.classList.remove('active');
                userMenuToggle.setAttribute('aria-expanded', 'false');
            });
        });

        // Đóng dropdown khi bấm bên ngoài
        document.addEventListener('click', function (event) {
            if (!userMenuToggle.contains(event.target) && !userMenuDropdown.contains(event.target)) {
                userMenuDropdown.classList.remove('active');
                userMenuToggle.setAttribute('aria-expanded', 'false');
            }
        });

        console.log('User menu initialized successfully');
    } else {
        console.warn('User menu elements not found');
    }
}
/**
 * Khởi tạo kiểu xác thực biểu mẫu
 */
function initFormValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function (e) {
            // Theo dõi gửi biểu mẫu
            if (window.analyticsData) {
                window.analyticsData.formSubmitted = true;
                window.analyticsData.lastClickElement = 'form-submit-' + (form.getAttribute('id') || 'general');
            }

            // Thêm phản hồi trực quan
            const inputs = form.querySelectorAll('input, select, textarea');
            inputs.forEach(input => {
                if (input.hasAttribute('required') && !input.value.trim()) {
                    input.classList.add('is-invalid');
                } else {
                    input.classList.remove('is-invalid');
                }
            });
        });
    });
}

/**
 * Khởi tạo theo dõi phân tích
 */
function initAnalytics() {
    if (!window.analyticsData) {
        window.analyticsData = {
            pageLoad: new Date().getTime(),
            variant: 'new-design-v1',
            userId: generateUserId()
        };
    }

    // Theo dõi dỡ trang
    window.addEventListener('beforeunload', function () {
        if (window.analyticsData) {
            const timeOnPage = new Date().getTime() - window.analyticsData.pageLoad;
            // Ghi hoặc gửi dữ liệu phân tích
            logAnalytics({
                timeOnPage: timeOnPage,
                pageType: window.analyticsData.pageType,
                formSubmitted: window.analyticsData.formSubmitted || false,
                variant: window.analyticsData.variant,
                userId: window.analyticsData.userId
            });
        }
    });

    // Theo dõi nhấp chuột toàn cục
    document.addEventListener('click', function (e) {
        if (window.analyticsData && e.target.tagName === 'A') {
            window.analyticsData.lastClickElement = e.target.href;
        }
    });
}

/**
 * Tạo ID người dùng duy nhất cho phân tích
 */
function generateUserId() {
    const stored = localStorage.getItem('analyticsUserId');
    if (stored) {
        return stored;
    }

    const newId = 'user_' + Math.random().toString(36).substr(2, 9);
    localStorage.setItem('analyticsUserId', newId);
    return newId;
}

/**
 * Ghi dữ liệu phân tích (có thể mở rộng để gửi đến máy chủ)
 */
function logAnalytics(data) {
    // Hiện tại, chỉ ghi vào bảng điều khiển trong quá trình phát triển
    if (console && console.log) {
        console.log('Phân tích:', data);
    }

    // TODO: Gửi đến máy chủ phân tích
    // fetch('/api/analytics', {
    //     method: 'POST',
    //     headers: { 'Content-Type': 'application/json' },
    //     body: JSON.stringify(data)
    // });
}

/**
 * Cải thiện cập nhật số lượng giỏ hàng với UX tốt hơn
 */
function initCartQuantityUpdate() {
    const quantityInputs = document.querySelectorAll('.quantity');
    quantityInputs.forEach(input => {
        input.addEventListener('change', function () {
            const quantity = this.value;
            const bookId = this.getAttribute('data-id');

            if (quantity && bookId) {
                // Hiển thị trạng thái tải
                this.disabled = true;
                const originalValue = this.defaultValue;

                // Đưa ra yêu cầu
                fetch(`/cart/updateCart/${bookId}/${quantity}`, {
                    method: 'GET'
                })
                    .then(response => {
                        if (response.ok) {
                            // Tùy chọn tải lại hoặc cập nhật tóm tắt giỏ hàng
                            location.reload();
                        } else {
                            this.value = originalValue;
                            this.disabled = false;
                            alert('Không thể cập nhật giỏ hàng. Vui lòng thử lại.');
                        }
                    })
                    .catch(error => {
                        console.error('Lỗi:', error);
                        this.value = originalValue;
                        this.disabled = false;
                        alert('Đã xảy ra lỗi. Vui lòng thử lại.');
                    });
            }
        });
    });
}

/**
 * Thêm hành vi cuộn mượt mà
 */
function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            const href = this.getAttribute('href');
            if (href !== '#') {
                e.preventDefault();
                const target = document.querySelector(href);
                if (target) {
                    target.scrollIntoView({ behavior: 'smooth' });
                }
            }
        });
    });
}

/**
 * Khởi tạo tất cả các tính năng khi DOM sẵn sàng
 */
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
        initCartQuantityUpdate();
        initSmoothScroll();
    });
} else {
    initCartQuantityUpdate();
    initSmoothScroll();
}
