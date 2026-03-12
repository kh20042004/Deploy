/**
 * Chatbox Widget - Gemini AI Assistant
 */
(function () {
    'use strict';

    var chatHistory = [];
    var isOpen = false;

    // Create chatbox DOM
    function createChatbox() {
        // Toggle button
        var toggleBtn = document.createElement('button');
        toggleBtn.className = 'chat-toggle-btn';
        toggleBtn.id = 'chatToggleBtn';
        toggleBtn.innerHTML = '<span class="chat-icon-open">💬</span><span class="chat-icon-close">✕</span>';
        document.body.appendChild(toggleBtn);

        // Chat window
        var chatWindow = document.createElement('div');
        chatWindow.className = 'chat-window';
        chatWindow.id = 'chatWindow';
        chatWindow.innerHTML =
            '<div class="chat-header">' +
                '<div class="chat-header-avatar">🤖</div>' +
                '<div class="chat-header-info">' +
                    '<h4>Trợ lý Cửa hàng sách</h4>' +
                    '<span><span class="chat-header-dot"></span>Đang hoạt động</span>' +
                '</div>' +
            '</div>' +
            '<div class="chat-messages" id="chatMessages"></div>' +
            '<div class="chat-input-area">' +
                '<input type="text" id="chatInput" placeholder="Nhập tin nhắn..." autocomplete="off">' +
                '<button class="chat-send-btn" id="chatSendBtn">➤</button>' +
            '</div>';
        document.body.appendChild(chatWindow);

        // Welcome message
        addBotMessage('Xin chào! 👋 Tôi là trợ lý AI của Cửa hàng sách. Bạn cần tôi giúp gì?');

        // Events
        toggleBtn.addEventListener('click', toggleChat);
        document.getElementById('chatSendBtn').addEventListener('click', sendMessage);
        document.getElementById('chatInput').addEventListener('keypress', function (e) {
            if (e.key === 'Enter') sendMessage();
        });
    }

    function toggleChat() {
        isOpen = !isOpen;
        var btn = document.getElementById('chatToggleBtn');
        var win = document.getElementById('chatWindow');
        btn.classList.toggle('active', isOpen);
        win.classList.toggle('open', isOpen);
        if (isOpen) {
            document.getElementById('chatInput').focus();
        }
    }

    function addBotMessage(text) {
        var container = document.getElementById('chatMessages');
        var msg = document.createElement('div');
        msg.className = 'chat-msg bot';
        msg.innerHTML =
            '<div class="chat-msg-avatar">🤖</div>' +
            '<div class="chat-msg-bubble">' + formatText(text) + '</div>';
        container.appendChild(msg);
        scrollToBottom();
    }

    function addUserMessage(text) {
        var container = document.getElementById('chatMessages');
        var msg = document.createElement('div');
        msg.className = 'chat-msg user';
        msg.innerHTML =
            '<div class="chat-msg-avatar">👤</div>' +
            '<div class="chat-msg-bubble">' + escapeHtml(text) + '</div>';
        container.appendChild(msg);
        scrollToBottom();
    }

    function showTyping() {
        var container = document.getElementById('chatMessages');
        var typing = document.createElement('div');
        typing.className = 'chat-typing';
        typing.id = 'chatTyping';
        typing.innerHTML = '<span></span><span></span><span></span>';
        container.appendChild(typing);
        scrollToBottom();
    }

    function hideTyping() {
        var el = document.getElementById('chatTyping');
        if (el) el.remove();
    }

    function sendMessage() {
        var input = document.getElementById('chatInput');
        var sendBtn = document.getElementById('chatSendBtn');
        var text = input.value.trim();
        if (!text) return;

        addUserMessage(text);
        input.value = '';
        input.disabled = true;
        sendBtn.disabled = true;
        showTyping();

        // Prepare history (last 10 messages for context)
        var historyToSend = chatHistory.slice(-10);

        // CSRF token for Spring Security
        var csrfToken = document.querySelector('meta[name="_csrf"]');
        var csrfHeader = document.querySelector('meta[name="_csrf_header"]');
        var headers = { 'Content-Type': 'application/json' };
        if (csrfToken && csrfHeader) {
            headers[csrfHeader.getAttribute('content')] = csrfToken.getAttribute('content');
        }

        fetch('/api/chat', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({ message: text, history: historyToSend })
        })
        .then(function (res) { return res.json(); })
        .then(function (data) {
            hideTyping();
            if (data.reply) {
                addBotMessage(data.reply);
                chatHistory.push({ role: 'user', text: text });
                chatHistory.push({ role: 'model', text: data.reply });
            } else {
                addBotMessage(data.error || 'Xin lỗi, có lỗi xảy ra.');
            }
        })
        .catch(function () {
            hideTyping();
            addBotMessage('Xin lỗi, không thể kết nối. Vui lòng thử lại! 😅');
        })
        .finally(function () {
            input.disabled = false;
            sendBtn.disabled = false;
            input.focus();
        });
    }

    function formatText(text) {
        // Convert markdown-like formatting to HTML
        var html = escapeHtml(text);
        // Bold: **text**
        html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
        // Newlines
        html = html.replace(/\n/g, '<br>');
        return html;
    }

    function escapeHtml(text) {
        var div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function scrollToBottom() {
        var container = document.getElementById('chatMessages');
        if (container) {
            container.scrollTop = container.scrollHeight;
        }
    }

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', createChatbox);
    } else {
        createChatbox();
    }
})();
