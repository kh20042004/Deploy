/**
 * Cart functionality - Vanilla JavaScript version
 * Handles cart quantity updates via AJAX
 */

// Wrap in IIFE to avoid global scope pollution
(function () {
    'use strict';

    // Wait for DOM to be ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initCart);
    } else {
        initCart();
    }

    function initCart() {
        console.log('Initializing cart functionality...');

        // Get all quantity input fields
        const quantityInputs = document.querySelectorAll('.quantity');

        if (quantityInputs.length === 0) {
            console.log('No quantity inputs found on this page');
            return;
        }

        // Add change event listener to each quantity input
        quantityInputs.forEach(function (input) {
            input.addEventListener('change', function () {
                const quantity = this.value;
                const bookId = this.getAttribute('data-id');

                if (!quantity || !bookId) {
                    console.error('Missing quantity or book ID');
                    return;
                }

                updateCartQuantity(bookId, quantity, this);
            });
        });

        console.log('Cart functionality initialized with ' + quantityInputs.length + ' quantity inputs');
    }

    function updateCartQuantity(bookId, quantity, inputElement) {
        // Disable input while updating
        inputElement.disabled = true;
        const originalValue = inputElement.defaultValue;

        console.log('Updating cart:', { bookId: bookId, quantity: quantity });

        // Make AJAX request
        fetch('/cart/updateCart/' + bookId + '/' + quantity, {
            method: 'GET',
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            }
        })
            .then(function (response) {
                if (response.ok) {
                    console.log('Cart updated successfully');
                    // Reload page to show updated cart
                    location.reload();
                } else {
                    throw new Error('Server returned ' + response.status);
                }
            })
            .catch(function (error) {
                console.error('Error updating cart:', error);
                // Restore original value on error
                inputElement.value = originalValue;
                inputElement.disabled = false;
                alert('Không thể cập nhật giỏ hàng. Vui lòng thử lại.');
            });
    }
})();
