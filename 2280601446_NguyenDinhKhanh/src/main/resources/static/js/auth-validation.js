/**
 * Auth Form Validation - Client-side validation
 * Handles both Login and Register forms
 */
(function () {
    'use strict';

    // ==================== Toggle Password Visibility ====================
    document.querySelectorAll('.auth-toggle-password').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var targetId = this.getAttribute('data-target');
            var input = document.getElementById(targetId);
            if (!input) return;
            if (input.type === 'password') {
                input.type = 'text';
                this.textContent = '🙈';
            } else {
                input.type = 'password';
                this.textContent = '👁️';
            }
        });
    });

    // ==================== Helpers ====================
    function showError(fieldId, message) {
        var errorEl = document.getElementById(fieldId + '-error');
        var inputEl = document.getElementById(fieldId);
        if (errorEl) errorEl.textContent = message;
        if (inputEl) {
            inputEl.classList.remove('field-valid');
            inputEl.classList.add('field-invalid');
        }
    }

    function showValid(fieldId) {
        var errorEl = document.getElementById(fieldId + '-error');
        var inputEl = document.getElementById(fieldId);
        if (errorEl) errorEl.textContent = '';
        if (inputEl) {
            inputEl.classList.remove('field-invalid');
            inputEl.classList.add('field-valid');
        }
    }

    function clearValidation(fieldId) {
        var errorEl = document.getElementById(fieldId + '-error');
        var inputEl = document.getElementById(fieldId);
        if (errorEl) errorEl.textContent = '';
        if (inputEl) {
            inputEl.classList.remove('field-invalid', 'field-valid');
        }
    }

    // ==================== Login Validation ====================
    var loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', function (e) {
            var valid = true;
            var username = document.getElementById('username');
            var password = document.getElementById('password');

            if (!username.value.trim()) {
                showError('username', 'Vui lòng nhập tên đăng nhập');
                valid = false;
            } else {
                showValid('username');
            }

            if (!password.value) {
                showError('password', 'Vui lòng nhập mật khẩu');
                valid = false;
            } else {
                showValid('password');
            }

            if (!valid) {
                e.preventDefault();
            } else {
                // Show loading state
                var btn = document.getElementById('loginBtn');
                if (btn) {
                    btn.querySelector('.auth-submit-text').style.display = 'none';
                    btn.querySelector('.auth-submit-loading').style.display = 'inline';
                    btn.disabled = true;
                }
            }
        });

        // Real-time: clear errors on input
        ['username', 'password'].forEach(function (id) {
            var el = document.getElementById(id);
            if (el) {
                el.addEventListener('input', function () {
                    clearValidation(id);
                });
            }
        });
    }

    // ==================== Register Validation ====================
    var registerForm = document.getElementById('registerForm');
    if (registerForm) {

        // Password strength checker
        var pwInput = document.getElementById('password');
        if (pwInput) {
            pwInput.addEventListener('input', function () {
                checkPasswordStrength(this.value);
                // Also re-check confirm password
                var confirmPw = document.getElementById('confirmPassword');
                if (confirmPw && confirmPw.value) {
                    validateConfirmPassword();
                }
            });
        }

        function checkPasswordStrength(pw) {
            var strengthDiv = document.getElementById('password-strength');
            var fillEl = document.getElementById('password-strength-fill');
            var textEl = document.getElementById('password-strength-text');
            if (!strengthDiv || !fillEl || !textEl) return;

            if (!pw) {
                strengthDiv.style.display = 'none';
                return;
            }

            strengthDiv.style.display = 'flex';

            var score = 0;
            if (pw.length >= 6) score++;
            if (pw.length >= 8) score++;
            if (/[A-Z]/.test(pw)) score++;
            if (/[0-9]/.test(pw)) score++;
            if (/[^A-Za-z0-9]/.test(pw)) score++;

            // Remove old classes
            strengthDiv.className = 'password-strength';

            if (score <= 1) {
                strengthDiv.classList.add('strength-weak');
                textEl.textContent = 'Yếu';
            } else if (score === 2) {
                strengthDiv.classList.add('strength-fair');
                textEl.textContent = 'Trung bình';
            } else if (score === 3) {
                strengthDiv.classList.add('strength-good');
                textEl.textContent = 'Tốt';
            } else {
                strengthDiv.classList.add('strength-strong');
                textEl.textContent = 'Mạnh';
            }
        }

        function validateConfirmPassword() {
            var pw = document.getElementById('password');
            var cpw = document.getElementById('confirmPassword');
            if (!pw || !cpw) return true;

            if (cpw.value && cpw.value !== pw.value) {
                showError('confirmPassword', 'Mật khẩu xác nhận không khớp');
                return false;
            } else if (cpw.value) {
                showValid('confirmPassword');
            }
            return true;
        }

        // Real-time confirm password check
        var confirmPw = document.getElementById('confirmPassword');
        if (confirmPw) {
            confirmPw.addEventListener('input', function () {
                if (this.value) {
                    validateConfirmPassword();
                } else {
                    clearValidation('confirmPassword');
                }
            });
        }

        // Real-time validation on input
        var fieldValidators = {
            'fullName': function (val) {
                if (!val.trim()) return 'Vui lòng nhập họ và tên';
                if (val.trim().length > 100) return 'Họ tên không quá 100 ký tự';
                return '';
            },
            'email': function (val) {
                if (!val.trim()) return 'Vui lòng nhập email';
                if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) return 'Email không hợp lệ';
                return '';
            },
            'username': function (val) {
                if (!val.trim()) return 'Vui lòng nhập tên đăng nhập';
                if (val.trim().length > 50) return 'Tên đăng nhập không quá 50 ký tự';
                return '';
            },
            'phone': function (val) {
                if (val && !/^[0-9]{10}$/.test(val)) return 'Số điện thoại phải gồm 10 chữ số';
                return '';
            },
            'password': function (val) {
                if (!val) return 'Vui lòng nhập mật khẩu';
                if (val.length < 6) return 'Mật khẩu phải có ít nhất 6 ký tự';
                return '';
            }
        };

        Object.keys(fieldValidators).forEach(function (fieldId) {
            var el = document.getElementById(fieldId);
            if (el) {
                el.addEventListener('blur', function () {
                    var error = fieldValidators[fieldId](this.value);
                    if (error) {
                        showError(fieldId, error);
                    } else {
                        showValid(fieldId);
                    }
                });
                el.addEventListener('input', function () {
                    // Only clear errors on input (don't validate yet)
                    var currentError = document.getElementById(fieldId + '-error');
                    if (currentError && currentError.textContent) {
                        var error = fieldValidators[fieldId](this.value);
                        if (!error) {
                            showValid(fieldId);
                        }
                    }
                });
            }
        });

        // Form submit validation
        registerForm.addEventListener('submit', function (e) {
            var valid = true;

            // Validate all fields
            Object.keys(fieldValidators).forEach(function (fieldId) {
                var el = document.getElementById(fieldId);
                if (el) {
                    var error = fieldValidators[fieldId](el.value);
                    if (error) {
                        showError(fieldId, error);
                        valid = false;
                    } else {
                        showValid(fieldId);
                    }
                }
            });

            // Confirm password
            var cpw = document.getElementById('confirmPassword');
            if (cpw) {
                if (!cpw.value) {
                    showError('confirmPassword', 'Vui lòng xác nhận mật khẩu');
                    valid = false;
                } else if (!validateConfirmPassword()) {
                    valid = false;
                }
            }

            // Terms checkbox
            var terms = document.getElementById('agreeTerms');
            if (terms && !terms.checked) {
                showError('agreeTerms', 'Bạn cần đồng ý với điều khoản dịch vụ');
                valid = false;
            }

            if (!valid) {
                e.preventDefault();
                // Scroll to first error
                var firstError = registerForm.querySelector('.field-invalid');
                if (firstError) {
                    firstError.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    firstError.focus();
                }
            } else {
                var btn = document.getElementById('registerBtn');
                if (btn) {
                    btn.querySelector('.auth-submit-text').style.display = 'none';
                    btn.querySelector('.auth-submit-loading').style.display = 'inline';
                    btn.disabled = true;
                }
            }
        });

        // Terms checkbox - clear error when checked
        var termsCheckbox = document.getElementById('agreeTerms');
        if (termsCheckbox) {
            termsCheckbox.addEventListener('change', function () {
                if (this.checked) {
                    var errorEl = document.getElementById('agreeTerms-error');
                    if (errorEl) errorEl.textContent = '';
                }
            });
        }
    }

})();
