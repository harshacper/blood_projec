/**
 * AI Blood Bank — app.js
 * Sidebar toggle, auto-dismiss alerts, utilities
 */

document.addEventListener('DOMContentLoaded', function () {

    // ===== Sidebar Toggle (Mobile) =====
    const sidebar = document.getElementById('sidebar');
    const navbarToggle = document.getElementById('navbarToggle');
    const sidebarToggle = document.getElementById('sidebarToggle');

    function toggleSidebar() {
        if (sidebar) sidebar.classList.toggle('mobile-open');
    }

    if (navbarToggle) navbarToggle.addEventListener('click', toggleSidebar);
    if (sidebarToggle) sidebarToggle.addEventListener('click', toggleSidebar);

    // Close sidebar on outside click (mobile)
    document.addEventListener('click', function (e) {
        if (sidebar && sidebar.classList.contains('mobile-open') &&
            !sidebar.contains(e.target) &&
            navbarToggle && !navbarToggle.contains(e.target)) {
            sidebar.classList.remove('mobile-open');
        }
    });

    // ===== Auto-dismiss Alerts =====
    const alerts = document.querySelectorAll('.alert.alert-dismissible');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getInstance(alert);
            if (bsAlert) bsAlert.close();
            else alert.remove();
        }, 5000);
    });

    // ===== Highlight current nav link =====
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(function (link) {
        if (link.getAttribute('href') && currentPath.startsWith(link.getAttribute('href')) &&
            link.getAttribute('href') !== '/') {
            link.classList.add('active');
        }
    });

    // ===== Date input max today =====
    const dateToday = new Date().toISOString().split('T')[0];
    document.querySelectorAll('input[type="date"]').forEach(function (input) {
        if (input.id === 'lastDonationDate' || input.id === 'donationDate') {
            input.setAttribute('max', dateToday);
        }
        if (input.id === 'dob') {
            const eighteenYearsAgo = new Date();
            eighteenYearsAgo.setFullYear(eighteenYearsAgo.getFullYear() - 16);
            input.setAttribute('max', eighteenYearsAgo.toISOString().split('T')[0]);
        }
    });

    // ===== Confirm delete forms =====
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            const msg = form.getAttribute('data-confirm') || 'Are you sure?';
            if (!confirm(msg)) e.preventDefault();
        });
    });

    // ===== Number input validation =====
    document.querySelectorAll('input[type="number"]').forEach(function (input) {
        input.addEventListener('input', function () {
            const min = parseInt(input.min) || 0;
            const max = parseInt(input.max) || Infinity;
            if (input.value < min) input.value = min;
            if (input.value > max) input.value = max;
        });
    });

    // ===== Flash message fade-in =====
    const flashMessages = document.querySelectorAll('.flash-messages .alert');
    flashMessages.forEach(function (el) {
        el.style.animation = 'slideInDown 0.3s ease';
    });

    console.log('🩸 AI Blood Bank System Initialized');
});

// ===== Utility: Format Date =====
function formatDate(dateString) {
    if (!dateString) return 'N/A';
    const d = new Date(dateString);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

// ===== Utility: Blood Group Color =====
function getBloodGroupColor(group) {
    const colors = {
        'A+': '#e74c3c', 'A-': '#c0392b',
        'B+': '#8e44ad', 'B-': '#6c3483',
        'AB+': '#2980b9', 'AB-': '#1a5276',
        'O+': '#27ae60', 'O-': '#1e8449'
    };
    return colors[group] || '#c0392b';
}
