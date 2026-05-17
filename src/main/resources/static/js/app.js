(() => {
    const sidebar = document.getElementById('sidebar');
    const sidebarToggle = document.getElementById('sidebarToggle');
    const userMenuButton = document.getElementById('userMenuButton');
    const userMenu = document.getElementById('userMenu');
    const confirmModal = document.getElementById('confirmModal');

    sidebarToggle?.addEventListener('click', () => sidebar?.classList.toggle('is-open'));
    userMenuButton?.addEventListener('click', () => userMenu?.classList.toggle('hidden'));

    document.querySelectorAll('.nav-item').forEach((item) => {
        if (item.getAttribute('href') === window.location.pathname) {
            item.setAttribute('aria-current', 'page');
        }
    });

    window.HireHub = {
        toast(message, type = 'info') {
            const root = document.getElementById('toastRoot');
            if (!root) return;
            const toast = document.createElement('div');
            const colors = {
                info: 'border-indigo-200 bg-indigo-50 text-indigo-800',
                success: 'border-emerald-200 bg-emerald-50 text-emerald-800',
                error: 'border-red-200 bg-red-50 text-red-800'
            };
            toast.className = `rounded-xl border px-4 py-3 text-sm font-medium shadow-lg ${colors[type] || colors.info}`;
            toast.textContent = message;
            root.appendChild(toast);
            window.setTimeout(() => toast.remove(), 4000);
        },
        confirm({ title = 'Confirm action', message = 'Are you sure?' } = {}) {
            return new Promise((resolve) => {
                if (!confirmModal) {
                    resolve(window.confirm(message));
                    return;
                }
                document.getElementById('confirmTitle').textContent = title;
                document.getElementById('confirmMessage').textContent = message;
                confirmModal.classList.remove('hidden');
                confirmModal.classList.add('flex');
                const ok = confirmModal.querySelector('[data-confirm-ok]');
                const cancel = confirmModal.querySelector('[data-confirm-cancel]');
                const done = (value) => {
                    confirmModal.classList.add('hidden');
                    confirmModal.classList.remove('flex');
                    ok.onclick = null;
                    cancel.onclick = null;
                    resolve(value);
                };
                ok.onclick = () => done(true);
                cancel.onclick = () => done(false);
            });
        }
    };
})();
