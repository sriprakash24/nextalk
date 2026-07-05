import apiClient from './apiClient';

// POST /api/auth/login -> { token, user: { id, username, email, role } }
export const login = async (email, password) => {
  const { data } = await apiClient.post('/api/auth/login', { email, password });
  return data;
};

// POST /api/auth/register -> { token, user } or { message } depending on backend
export const register = async (username, email, password) => {
  const { data } = await apiClient.post('/api/auth/register', {
    username,
    email,
    password,
  });
  return data;
};

export default { login, register };
