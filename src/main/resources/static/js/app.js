/**
 * Центр Безпеки - Main JavaScript Application
 */

// =============================================================================
// Constants
// =============================================================================
const API_BASE = '/api';

// =============================================================================
// Authentication Functions
// =============================================================================

/**
 * Get the stored JWT token
 */
function getToken() {
    return localStorage.getItem('token');
}

/**
 * Get the current user from localStorage
 */
function getCurrentUser() {
    const userStr = localStorage.getItem('user');
    if (userStr) {
        try {
            return JSON.parse(userStr);
        } catch (e) {
            return null;
        }
    }
    return null;
}

/**
 * Check if user is authenticated
 */
function isAuthenticated() {
    return !!getToken();
}

/**
 * Check if user is admin
 */
function isAdmin() {
    const user = getCurrentUser();
    return user && user.role === 'ADMIN';
}

/**
 * Check if user is approved volunteer
 */
function isApproved() {
    const user = getCurrentUser();
    return user && user.volunteerStatus === 'APPROVED';
}

/**
 * Logout the current user
 */
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login';
}

/**
 * Require authentication - redirect to login if not authenticated
 */
function requireAuth() {
    if (!isAuthenticated()) {
        window.location.href = '/login';
        return false;
    }
    return true;
}

/**
 * Require admin role - redirect if not admin
 */
function requireAdmin() {
    if (!isAdmin()) {
        window.location.href = '/dashboard';
        return false;
    }
    return true;
}

// =============================================================================
// API Functions
// =============================================================================

/**
 * Make an authenticated API request
 * @param {string} endpoint - API endpoint (e.g., '/api/modules')
 * @param {Object} options - Fetch options
 * @returns {Promise<any>} - Response data
 */
async function apiRequest(endpoint, options = {}) {
    const token = getToken();

    const config = {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
        }
    };

    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }

    const response = await fetch(endpoint, config);

    // Handle 401 Unauthorized - token expired or invalid
    if (response.status === 401) {
        logout();
        throw new Error('Session expired. Please login again.');
    }

    // Handle 403 Forbidden
    if (response.status === 403) {
        const error = new Error('Access denied');
        error.status = 403;
        throw error;
    }

    // Try to parse JSON response
    let data;
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {
        const error = new Error(data.message || 'Request failed');
        error.status = response.status;
        error.data = data;
        throw error;
    }

    return data;
}

// =============================================================================
// Utility Functions
// =============================================================================

/**
 * Format a date string for display
 * @param {string} dateStr - ISO date string
 * @returns {string} - Formatted date
 */
function formatDate(dateStr) {
    if (!dateStr) return '-';

    try {
        const date = new Date(dateStr);
        return date.toLocaleDateString('uk-UA', {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch (e) {
        return dateStr;
    }
}

/**
 * Format a short date
 * @param {string} dateStr - ISO date string
 * @returns {string} - Short formatted date
 */
function formatShortDate(dateStr) {
    if (!dateStr) return '-';

    try {
        const date = new Date(dateStr);
        return date.toLocaleDateString('uk-UA', {
            day: 'numeric',
            month: 'short',
            year: 'numeric'
        });
    } catch (e) {
        return dateStr;
    }
}

/**
 * Escape HTML to prevent XSS
 * @param {string} str - String to escape
 * @returns {string} - Escaped string
 */
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

/**
 * Show a toast notification
 * @param {string} message - Message to display
 * @param {string} type - Type: 'success', 'error', or 'info'
 */
function showToast(message, type = 'info') {
    // Create container if it doesn't exist
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    // Create toast element
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;

    const icon = type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ';
    toast.innerHTML = `
        <span class="toast-icon">${icon}</span>
        <span class="toast-message">${escapeHtml(message)}</span>
    `;

    container.appendChild(toast);

    // Remove after 4 seconds
    setTimeout(() => {
        toast.style.animation = 'slideIn 0.3s ease reverse';
        setTimeout(() => {
            toast.remove();
            // Remove container if empty
            if (container.children.length === 0) {
                container.remove();
            }
        }, 300);
    }, 4000);
}

/**
 * Toggle mobile menu
 */
function toggleMobileMenu() {
    const nav = document.getElementById('mainNav');
    if (nav) {
        nav.classList.toggle('active');
    }
}

// =============================================================================
// Navigation Setup
// =============================================================================

/**
 * Initialize navigation based on authentication state
 */
function initNavigation() {
    const navPublic = document.getElementById('navPublic');
    const navAuth = document.getElementById('navAuth');
    const navUserName = document.getElementById('navUserName');

    if (isAuthenticated()) {
        // Show authenticated navigation
        if (navPublic) navPublic.style.display = 'none';
        if (navAuth) navAuth.style.display = 'flex';

        const user = getCurrentUser();
        if (user && navUserName) {
            navUserName.textContent = user.fullName || user.email;
        }

        // Show/hide approved-only links
        const approvedLinks = document.querySelectorAll('.nav-approved');
        approvedLinks.forEach(link => {
            link.style.display = isApproved() ? '' : 'none';
        });

        // Show/hide admin link
        const adminLinks = document.querySelectorAll('.nav-admin');
        adminLinks.forEach(link => {
            link.style.display = isAdmin() ? '' : 'none';
        });
    } else {
        // Show public navigation
        if (navPublic) navPublic.style.display = 'flex';
        if (navAuth) navAuth.style.display = 'none';
    }
}

// =============================================================================
// Initialize on DOM Ready
// =============================================================================

document.addEventListener('DOMContentLoaded', function() {
    initNavigation();

    // Close mobile menu when clicking on a link
    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(link => {
        link.addEventListener('click', () => {
            const nav = document.getElementById('mainNav');
            if (nav && nav.classList.contains('active')) {
                nav.classList.remove('active');
            }
        });
    });

    // Close mobile menu when clicking outside
    document.addEventListener('click', function(event) {
        const nav = document.getElementById('mainNav');
        const mobileBtn = document.getElementById('mobileMenuBtn');

        if (nav && nav.classList.contains('active')) {
            if (!nav.contains(event.target) && !mobileBtn.contains(event.target)) {
                nav.classList.remove('active');
            }
        }
    });
});

// =============================================================================
// Token Expiration Check
// =============================================================================

/**
 * Check if token is expired (basic check without decoding JWT)
 * This is a simple periodic check that refreshes user data
 */
async function checkAuth() {
    if (!isAuthenticated()) return;

    try {
        const user = await apiRequest('/api/auth/me');
        localStorage.setItem('user', JSON.stringify(user));

        // Check if user was blocked
        if (user.volunteerStatus === 'BLOCKED') {
            showToast('Ваш обліковий запис заблоковано', 'error');
            setTimeout(() => {
                logout();
            }, 2000);
        }
    } catch (error) {
        // Token invalid or expired - handled by apiRequest
        console.error('Auth check failed:', error);
    }
}

// Check auth status every 5 minutes on protected pages
if (isAuthenticated()) {
    setInterval(checkAuth, 5 * 60 * 1000);
}
