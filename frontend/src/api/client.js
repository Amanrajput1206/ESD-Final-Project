import axios from 'axios';

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081';
export const GOOGLE_LOGIN_URL = `${API_BASE_URL}/oauth2/authorization/google`;

const TOKEN_KEY = 'erp_token';

export const tokenStore = {
  get: () => sessionStorage.getItem(TOKEN_KEY),
  set: (token) => sessionStorage.setItem(TOKEN_KEY, token),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

const api = axios.create({ baseURL: `${API_BASE_URL}/api`, timeout: 15000 });

// Attach the JWT to every call.
api.interceptors.request.use((config) => {
  const token = tokenStore.get();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// A 401 means the token is missing, invalid or expired: drop it and go back to login.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && tokenStore.get()) {
      tokenStore.clear();
      window.location.assign('/login?error=session_expired');
    }
    return Promise.reject(error);
  }
);

/**
 * Turns any axios error into { message, fieldErrors } using the backend's ApiError shape.
 * Network errors (backend down) get a readable message too.
 */
export function parseApiError(error) {
  if (!error.response) {
    return { status: 0, message: 'Cannot reach the server. Is the backend running?', fieldErrors: {} };
  }
  const data = error.response.data || {};
  return {
    status: error.response.status,
    message: data.message || `Request failed (${error.response.status})`,
    fieldErrors: data.fieldErrors || {},
  };
}

export const courseApi = {
  list: () => api.get('/courses').then((r) => r.data),
  create: (payload) => api.post('/courses', payload).then((r) => r.data),
};

export const lookupApi = {
  specialisations: () => api.get('/specialisations').then((r) => r.data),
  faculty: () => api.get('/employees/faculty').then((r) => r.data),
};

export const authApi = {
  me: () => api.get('/auth/me').then((r) => r.data),
};

export default api;
