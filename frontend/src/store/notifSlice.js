import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  unreadByRoom: {},   // { [roomId]: count }
  toast: null,        // { id, message, type } - transient banner (e.g. AI fallback notice)
};

const notifSlice = createSlice({
  name: 'notif',
  initialState,
  reducers: {
    incrementUnread: (state, action) => {
      const roomId = action.payload;
      state.unreadByRoom[roomId] = (state.unreadByRoom[roomId] || 0) + 1;
    },
    clearUnread: (state, action) => {
      const roomId = action.payload;
      state.unreadByRoom[roomId] = 0;
    },
    showToast: (state, action) => {
      state.toast = { id: Date.now(), ...action.payload };
    },
    clearToast: (state) => {
      state.toast = null;
    },
  },
});

export const { incrementUnread, clearUnread, showToast, clearToast } = notifSlice.actions;
export default notifSlice.reducer;
