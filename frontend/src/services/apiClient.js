import axios from 'axios';
import { getToken, clearAuth } from '../utils/tokenHelper';

// All REST calls go through the API Gateway (Module 3b), port 8080
export const API_BASE_URL = 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
});

// Attach the JWT to every outgoing request, if we have one
apiClient.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Global 401 handling: token expired/invalid -> clear auth and bounce to login.
// Requests that are best-effort / non-critical (e.g. markSeen) can pass
// `{ skipAuthRedirect: true }` in their axios config to opt out — a single flaky
// background call shouldn't force-log-out the whole session.
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.skipAuthRedirect) {
      clearAuth();
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default apiClient;
