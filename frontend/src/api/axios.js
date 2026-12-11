import axios from 'axios';

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:9090/api';

export const saveSession = ({ accessToken, refreshToken, user }) => {
  localStorage.setItem('accessToken', accessToken);
  localStorage.setItem('refreshToken', refreshToken);
  localStorage.setItem('user', JSON.stringify(user));
};
export const clearSession = () => ['accessToken', 'refreshToken', 'user'].forEach((k) => localStorage.removeItem(k));
export const loadUser = () => { try { return JSON.parse(localStorage.getItem('user')); } catch { return null; } };

const api = axios.create({ baseURL: API_URL });

api.interceptors.request.use((cfg) => {
  const token = localStorage.getItem('accessToken');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

let refreshing = null;
api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const original = err.config;
    const refreshToken = localStorage.getItem('refreshToken');
    if (err.response?.status === 401 && !original._retry && refreshToken && !original.url.includes('/auth/')) {
      original._retry = true;
      try {
        refreshing = refreshing || axios.post(`${API_URL}/auth/refresh`, { refreshToken }).finally(() => { refreshing = null; });
        const { data } = await refreshing;
        saveSession({ accessToken: data.data.accessToken, refreshToken: data.data.refreshToken, user: data.data.user });
        original.headers.Authorization = `Bearer ${data.data.accessToken}`;
        return api(original);
      } catch (e) {
        clearSession();
        window.location.href = '/login';
      }
    }
    return Promise.reject(err);
  }
);

export const errMsg = (e) => e?.response?.data?.message || e?.message || 'Something went wrong';
export default api;
