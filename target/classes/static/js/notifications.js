(() => {
    const button = document.getElementById('notificationButton');
    const dropdown = document.getElementById('notificationDropdown');
    const badge = document.getElementById('notificationBadge');
    const list = document.getElementById('notificationList');
    const markAll = document.getElementById('markAllReadButton');
    if (!button || !dropdown || !badge || !list) return;

    button.addEventListener('click', () => {
        dropdown.classList.toggle('hidden');
        loadNotifications();
    });

    markAll?.addEventListener('click', async () => {
        await post('/notifications/read-all');
        updateBadge(0);
        loadNotifications();
    });

    async function pollUnread() {
        try {
            const response = await fetch('/notifications/unread-count');
            if (!response.ok) return;
            const data = await response.json();
            updateBadge(data.count || 0);
        } catch (_) {
            updateBadge(0);
        }
    }

    async function loadNotifications() {
        try {
            const response = await fetch('/notifications?size=10');
            if (!response.ok) {
                list.innerHTML = '<p class="px-3 py-4 text-sm text-slate-500">No notifications yet.</p>';
                return;
            }
            const data = await response.json();
            const items = data.content || data.data?.content || [];
            list.innerHTML = items.length ? items.map(renderItem).join('') : '<p class="px-3 py-4 text-sm text-slate-500">No notifications yet.</p>';
        } catch (_) {
            list.innerHTML = '<p class="px-3 py-4 text-sm text-slate-500">Notifications unavailable.</p>';
        }
    }

    function renderItem(item) {
        const readClass = item.read ? 'bg-white' : 'bg-indigo-50';
        return `<button class="w-full rounded-lg ${readClass} px-3 py-3 text-left hover:bg-slate-50" data-id="${item.id}">
            <span class="block text-sm font-semibold text-slate-900">${escapeHtml(item.title || 'Notification')}</span>
            <span class="mt-1 block text-xs text-slate-500">${escapeHtml(item.message || '')}</span>
        </button>`;
    }

    function updateBadge(count) {
        badge.textContent = String(count);
        badge.classList.toggle('hidden', count <= 0);
    }

    function post(url) {
        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;
        const headers = {};
        if (token && header) headers[header] = token;
        return fetch(url, { method: 'POST', headers });
    }

    function escapeHtml(value) {
        return String(value).replace(/[&<>"']/g, (char) => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;'
        }[char]));
    }

    pollUnread();
    window.setInterval(pollUnread, 30000);
})();
