// API Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// API Client
class ApiClient {
    constructor() {
        this.baseUrl = API_BASE_URL;
    }

    getAuthHeader() {
        const token = sessionStorage.getItem('accessToken');
        return token ? { 'Authorization': `Bearer ${token}` } : {};
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...this.getAuthHeader(),
            ...options.headers
        };

        try {
            const response = await fetch(url, {
                ...options,
                headers
            });

            if (response.status === 401) {
                // Token expired or invalid
                AuthManager.clearAuth();
                window.location.href = '/login.html';
                throw new Error('Unauthorized - please login again');
            }

            if (!response.ok) {
                const error = await response.json().catch(() => ({
                    message: response.statusText
                }));
                throw new Error(error.message || 'Request failed');
            }

            // Handle 204 No Content
            if (response.status === 204) {
                return null;
            }

            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    async get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    }

    async post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    async put(endpoint, data) {
        return this.request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    async delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    }
}

// Authentication API
class AuthAPI {
    constructor(client) {
        this.client = client;
    }

    async register(fullName, email, password) {
        return this.client.post('/auth/register', {
            fullName,
            email,
            password
        });
    }

    async login(email, password) {
        return this.client.post('/auth/login', {
            email,
            password
        });
    }

    async logout() {
        const refreshToken = sessionStorage.getItem('refreshToken');
        return this.client.post('/auth/logout', {
            refreshToken: refreshToken || null
        });
    }

    async getCryptoParams() {
        return this.client.get('/auth/crypto-params');
    }

    async refreshToken() {
        const refreshToken = sessionStorage.getItem('refreshToken');
        if (!refreshToken) {
            throw new Error('No refresh token available');
        }
        return this.client.post('/auth/refresh', { refreshToken });
    }
}

// Vault API
class VaultAPI {
    constructor(client) {
        this.client = client;
    }

    async listEntries(params = {}) {
        const queryParams = new URLSearchParams();
        if (params.search) queryParams.append('search', params.search);
        if (params.category) queryParams.append('category', params.category);
        if (params.page !== undefined) queryParams.append('page', params.page);
        if (params.size !== undefined) queryParams.append('size', params.size);
        if (params.sort) queryParams.append('sort', params.sort);

        const query = queryParams.toString();
        return this.client.get(`/vault/entries${query ? '?' + query : ''}`);
    }

    async getEntry(id) {
        return this.client.get(`/vault/entries/${id}`);
    }

    async createEntry(entryData) {
        return this.client.post('/vault/entries', entryData);
    }

    async updateEntry(id, entryData) {
        return this.client.put(`/vault/entries/${id}`, entryData);
    }

    async deleteEntry(id) {
        return this.client.delete(`/vault/entries/${id}`);
    }
}

// User API
class UserAPI {
    constructor(client) {
        this.client = client;
    }

    async getProfile() {
        return this.client.get('/user/profile');
    }
}

// Initialize API instances
const apiClient = new ApiClient();
const authAPI = new AuthAPI(apiClient);
const vaultAPI = new VaultAPI(apiClient);
const userAPI = new UserAPI(apiClient);
