// Authentication Manager
class AuthManager {
    static saveAuth(authResponse) {
        if (authResponse.accessToken) {
            sessionStorage.setItem('accessToken', authResponse.accessToken);
        }
        if (authResponse.refreshToken) {
            sessionStorage.setItem('refreshToken', authResponse.refreshToken);
        }
        if (authResponse.user) {
            sessionStorage.setItem('user', JSON.stringify(authResponse.user));
        }
    }

    static getAccessToken() {
        return sessionStorage.getItem('accessToken');
    }

    static getRefreshToken() {
        return sessionStorage.getItem('refreshToken');
    }

    static getUser() {
        const userJson = sessionStorage.getItem('user');
        return userJson ? JSON.parse(userJson) : null;
    }

    static isAuthenticated() {
        return !!this.getAccessToken();
    }

    static clearAuth() {
        sessionStorage.removeItem('accessToken');
        sessionStorage.removeItem('refreshToken');
        sessionStorage.removeItem('user');
        sessionStorage.removeItem('masterKey');
    }

    static async logout() {
        try {
            await authAPI.logout();
        } catch (error) {
            console.error('Logout error:', error);
        } finally {
            this.clearAuth();
            window.location.href = '/login.html';
        }
    }

    static requireAuth() {
        if (!this.isAuthenticated()) {
            window.location.href = '/login.html';
            return false;
        }
        return true;
    }

    static preventAuthAccess() {
        if (this.isAuthenticated()) {
            window.location.href = '/dashboard.html';
            return false;
        }
        return true;
    }
}

// Initialize auth check on protected pages
function initAuthCheck() {
    const protectedPages = ['dashboard.html', 'vault.html', 'profile.html'];
    const currentPage = window.location.pathname.split('/').pop();
    
    if (protectedPages.includes(currentPage)) {
        if (!AuthManager.requireAuth()) {
            return;
        }
        loadUserInfo();
    }
}

// Load user information into UI
async function loadUserInfo() {
    const user = AuthManager.getUser();
    if (!user) return;

    // Update user info in sidebar if elements exist
    const userNameEl = document.getElementById('userName');
    const userEmailEl = document.getElementById('userEmail');
    const userAvatarEl = document.getElementById('userAvatar');

    if (userNameEl) userNameEl.textContent = user.fullName;
    if (userEmailEl) userEmailEl.textContent = user.email;
    if (userAvatarEl) {
        const initials = user.fullName
            .split(' ')
            .map(n => n[0])
            .join('')
            .toUpperCase()
            .substring(0, 2);
        userAvatarEl.textContent = initials;
    }
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', initAuthCheck);
