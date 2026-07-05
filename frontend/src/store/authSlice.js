import { createSlice } from '@reduxjs/toolkit';
import { getToken, getUser, setToken, setUser, clearAuth } from '../utils/tokenHelper';

const initialState = {
  user: getUser(),          // { id, username, email, role }
  token: getToken(),
  isLoggedIn: !!getToken(),
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    // Called after a successful login/register response
    setCredentials: (state, action) => {
      const { user, token } = action.payload;
      state.user = user;
      state.token = token;
      state.isLoggedIn = true;
      setToken(token);
      setUser(user);
    },
    // Called on logout or 401
    logout: (state) => {
      state.user = null;
      state.token = null;
      state.isLoggedIn = false;
      clearAuth();
    },
    updateUser: (state, action) => {
      state.user = { ...state.user, ...action.payload };
      setUser(state.user);
    },
  },
});

export const { setCredentials, logout, updateUser } = authSlice.actions;
export default authSlice.reducer;
