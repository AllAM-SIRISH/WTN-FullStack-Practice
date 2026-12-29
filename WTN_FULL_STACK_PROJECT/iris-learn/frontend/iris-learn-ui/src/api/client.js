import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('iris_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

let refreshing = null;

api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const original = err.config;
    if (err.response?.status === 401 && !original?._retry && !original?.url?.includes('/auth/')) {
      const refreshToken = localStorage.getItem('iris_refresh_token');
      if (refreshToken) {
        original._retry = true;
        try {
          if (!refreshing) {
            refreshing = axios.post(`${API_BASE}/auth/refresh`, { refreshToken });
          }
          const { data } = await refreshing;
          refreshing = null;
          localStorage.setItem('iris_access_token', data.accessToken);
          localStorage.setItem('iris_refresh_token', data.refreshToken);
          localStorage.setItem('iris_user', JSON.stringify(data.user));
          original.headers.Authorization = `Bearer ${data.accessToken}`;
          return api(original);
        } catch {
          refreshing = null;
          localStorage.removeItem('iris_access_token');
          localStorage.removeItem('iris_refresh_token');
          localStorage.removeItem('iris_user');
        }
      }
    }
    return Promise.reject(err);
  }
);

export const extractError = (err, fallback = 'Something went wrong. Please try again.') => {
  if (err?.response?.data?.message) return err.response.data.message;
  if (err?.response?.data?.details) return Object.values(err.response.data.details).join(', ');
  if (err?.message) return err.message;
  return fallback;
};

export { API_BASE };
export default api;
